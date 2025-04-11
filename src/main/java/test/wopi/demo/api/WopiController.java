package test.wopi.demo.api;

import ch.qos.logback.core.util.StringUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import test.wopi.demo.model.CheckFileInfoResponse;
import test.wopi.demo.model.FileMeta;
import test.wopi.demo.model.PutRelativeFileResponse;
import test.wopi.demo.service.FileService;
import test.wopi.demo.service.LockService;
import test.wopi.demo.util.FileNameUtils;
import test.wopi.demo.util.WopiHeaders;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/wopi/files")
public class WopiController {
    @Resource
    FileService fileService;

    @Resource
    private LockService lockService;

    // 1. CheckFileInfo (GET)
    @GetMapping("/{fileId}")
    public ResponseEntity<CheckFileInfoResponse> checkFileInfo(@PathVariable String fileId) {
        return ResponseEntity.ok(fileService.getFileInfo(fileId));
    }

    /**
     * WOPI GetFile 接口实现
     * GET /wopi/files/{fileId}/contents
     */
    @GetMapping("/{fileId}/contents")
    public ResponseEntity<?> getFileContents(@PathVariable String fileId,
                                             @RequestParam("access_token") String accessToken) {
        // 获取文件二进制内容
        FileMeta meta = fileService.getFileMeta(fileId);
        if (meta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found");
        }

        InputStream inputStream = fileService.getFileStream(fileId);
        return ResponseEntity.ok()
                .header(WopiHeaders.HEADER_X_WOPI_ITEM_VERSION, fileService.getFileVersion(fileId))
                .contentLength(meta.getSize())
                .contentType(MediaType.parseMediaType(meta.getMimeType()))
                .body(new InputStreamResource(inputStream));
    }

    // 3. PutFile (POST) — 保存文档
    @PostMapping("/{fileId}/contents")
    public ResponseEntity<Void> putFile(
            @PathVariable("fileId") String fileId,
            @RequestParam("access_token") String accessToken,
            @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_OVERRIDE, required = false) String override,
            @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_LOCK, required = false) String requestedLock,
            HttpServletRequest request
    ) throws IOException {
        // 检查 lock
        String currentLock = lockService.getCurrentLock(fileId);
        //System.out.println("content length "+request.getContentLength());
        if (!StringUtil.isNullOrEmpty(currentLock)) {
            if (requestedLock == null || !requestedLock.equals(currentLock)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .header(WopiHeaders.HEADER_X_WOPI_LOCK, currentLock)
                        .header(WopiHeaders.HEADER_X_WOPI_LOCK_FAILURE_REASON, "Lock mismatch during save")
                        .build();
            }
        }

        // 保存文件内容
        fileService.saveFile(fileId, request.getInputStream());

        if (StringUtil.isNullOrEmpty(currentLock)) {
            if (request.getContentLength() == 0) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .header(WopiHeaders.HEADER_X_WOPI_LOCK, "")
                        .header(WopiHeaders.HEADER_X_WOPI_LOCK_FAILURE_REASON, "File is unlock")
                        .build();
            }
        }

        String newVersion = fileService.getFileVersion(fileId);

        return ResponseEntity.ok()
//                .header(WopiHeaders.HEADER_X_WOPI_LOCK,currentLock)
                .header(WopiHeaders.HEADER_X_WOPI_ITEM_VERSION, newVersion)
                .build();
    }


    // 6. GetLock (POST)
    @PostMapping("/{fileId}")
    public ResponseEntity<?> getLock(@PathVariable String fileId,
                                     @RequestParam("access_token") String accessToken,
                                     @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_OVERRIDE) String override,
                                     @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_LOCK, required = false) String lockId,
                                     @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_OLD_LOCK, required = false) String oldLock,
                                     @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_RELATIVE_TARGET, required = false) String relativeTarget,
                                     @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_SUGGESTED_TARGET, required = false) String suggestedTarget,
                                     @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_REQUESTED_NAME, required = false) String requestedName,
                                     @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_VALID_RELATIVE_TARGET, required = false) Boolean validRelativeTarget,
                                     @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_OVERWRITE_RELATIVE_TARGET, required = false) Boolean overwriteRelativeTarget,
                                     HttpServletRequest request
    ) {
        switch (override.toUpperCase()) {
            case "LOCK":
                if (StringUtil.isNullOrEmpty(oldLock)) {
                    return handleLock(fileId, accessToken, lockId);
                } else {
                    return unlockAndRelock(fileId, accessToken, lockId, oldLock);
                }
            case "GET_LOCK":
                return handleGetLock(fileId, accessToken);
            case "REFRESH_LOCK":
                return refreshLock(fileId, accessToken, lockId);
            case "UNLOCK":
                return unlock(fileId, accessToken, lockId);
            case "PUT_RELATIVE":
                return putRelative(relativeTarget, suggestedTarget, requestedName, validRelativeTarget, overwriteRelativeTarget, request);
            case "DELETE":
                return handleDeleteFile(fileId);
            default:
                return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                        .body("Unsupported WOPI operation: " + override);
        }
    }

    private ResponseEntity<?> handleDeleteFile(String fileId) {
        try {
            if (!fileService.exists(fileId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            fileService.deleteFile(fileId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private ResponseEntity<?> putRelative(
            String relativeTarget,
            String suggestedTarget,
            String requestedName,
            Boolean validRelativeTarget,
            Boolean overwriteRelativeTarget, HttpServletRequest request) {
        String targetName = relativeTarget != null ? relativeTarget :
                requestedName != null ? requestedName :
                        suggestedTarget;

        if (targetName == null || targetName.isEmpty()) {
            return ResponseEntity.badRequest().body("No target file name provided.");
        }

        if (!StringUtil.isNullOrEmpty(relativeTarget) && !StringUtil.isNullOrEmpty(suggestedTarget)) {
            return ResponseEntity.badRequest().body("No target file name provided.");
        }

        if(targetName.length()>512){
            return ResponseEntity.badRequest().body("File name too long");
        }

        targetName = FileNameUtils.sanitizeFileName(targetName);
        try {
            String newFileId = fileService.generateFileId(targetName);
            // 检查冲突
            if (fileService.exists(newFileId)) {
                String currentLock = lockService.getCurrentLock(newFileId);
                if (!StringUtil.isNullOrEmpty(currentLock)) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .header(WopiHeaders.HEADER_X_WOPI_LOCK, "")
                            .header(WopiHeaders.HEADER_X_WOPI_LOCK_FAILURE_REASON, "File already exists.")
                            .body(Map.of("msg", "File already exists."));
                }
                if (!Boolean.TRUE.equals(overwriteRelativeTarget) && StringUtil.isNullOrEmpty(suggestedTarget)) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .header(WopiHeaders.HEADER_X_WOPI_LOCK, "")
                            .header(WopiHeaders.HEADER_X_WOPI_LOCK_FAILURE_REASON, "File already exists.")
                            .body(Map.of("msg", "File already exists."));
                } else if (Boolean.TRUE.equals(validRelativeTarget) || !StringUtil.isNullOrEmpty(suggestedTarget)) {
                    // 自动重命名
                    newFileId = fileService.generateUniqueFileId(targetName);
                }
            }

            // 写入文件
            fileService.saveFile(newFileId, request.getInputStream());

            // 构造响应
            Map<String, Object> response = new HashMap<>();
            response.put("Name", targetName);
            response.put("Url", fileService.getFileAccessUrl(newFileId));
            response.put("UserCanWrite", true);
            response.put("HostViewUrl", fileService.getHostViewUrl(newFileId));
            response.put("HostEditUrl", fileService.getHostEditUrl(newFileId));

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File write error.");
        }
    }

    private ResponseEntity<?> unlockAndRelock(String fileId, String accessToken, String newLock, String oldLock) {
        if (newLock == null || newLock.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        String currentLock = lockService.getCurrentLock(fileId);
        if (currentLock.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK, "")
                    .build();
        }

        String expectedOldLock = oldLock != null ? oldLock : newLock;

        if (!currentLock.equals(expectedOldLock)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK, currentLock)
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK_FAILURE_REASON, "Lock mismatch in unlockAndRelock")
                    .build();
        }
        lockService.clearLock(fileId);
        lockService.setLock(fileId, newLock);
        return ResponseEntity.ok().build();
    }

    private ResponseEntity<?> unlock(String fileId, String accessToken, String requestedLock) {
        if (requestedLock == null || requestedLock.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        String currentLock = lockService.getCurrentLock(fileId);
        if (StringUtil.isNullOrEmpty(currentLock)) {
            return ResponseEntity.ok()
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK, "")
                    .build();
        }

        if (!currentLock.equals(requestedLock)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK, currentLock)
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK_FAILURE_REASON, "Lock mismatch")
                    .build();
        }

        lockService.clearLock(fileId);
        return ResponseEntity.ok()
                .header(WopiHeaders.HEADER_X_WOPI_ITEM_VERSION, fileService.getFileVersion(fileId))
                .build();
    }

    private ResponseEntity<?> refreshLock(String fileId, String accessToken, String requestedLock) {
        if (requestedLock == null || requestedLock.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        String currentLock = lockService.getCurrentLock(fileId);

        if (currentLock.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK, "")
                    .build();
        }

        if (!currentLock.equals(requestedLock)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK, currentLock)
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK_FAILURE_REASON, "Lock mismatch")
                    .build();
        }

        lockService.refreshLock(fileId);
        return ResponseEntity.ok().build();
    }

    private ResponseEntity<?> handleGetLock(String fileId, String accessToken) {
        String currentLock = lockService.getCurrentLock(fileId);
        if (currentLock != null) {
            return ResponseEntity.ok()
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK, currentLock)
                    .build();
        } else {
            return ResponseEntity.ok()
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK, "")
                    .build(); // 文件未加锁
        }
    }

    private ResponseEntity<?> handleLock(String fileId, String accessToken, String lockId) {
        if (lockId == null || lockId.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing X-WOPI-Lock header");
        }

        String currentLock = lockService.getCurrentLock(fileId);

        if (currentLock == null) {
            // 文件未上锁 => 设置锁
            lockService.setLock(fileId, lockId);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(WopiHeaders.HEADER_X_WOPI_ITEM_VERSION, fileService.getFileVersion(fileId))
                    .body(Map.of("SupportsUpdate", true));
        }

        if (currentLock.equals(lockId)) {
            // 是同一个锁 => RefreshLock（刷新锁定时间）
            lockService.refreshLock(fileId);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(WopiHeaders.HEADER_X_WOPI_ITEM_VERSION, fileService.getFileVersion(fileId))
                    .body(Map.of("SupportsUpdate", true));
        }

        // 锁冲突
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .header("X-WOPI-Lock", currentLock)
                .header("X-WOPI-LockFailureReason", "Lock mismatch: file is locked by another client.")
                .body("Lock mismatch");
    }


    // 9. RenameFile (POST)
    @PostMapping("/{fileId}/renamefile")
    public ResponseEntity<Void> renameFile(@PathVariable String fileId,
                                           @RequestHeader("X-WOPI-RequestedName") String newFileName) {
        // ...
        return null;

    }


}

