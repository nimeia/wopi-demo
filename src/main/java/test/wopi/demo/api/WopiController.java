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
import test.wopi.demo.util.WopiHeaders;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;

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
                .header(WopiHeaders.HEADER_X_WOPI_ITEM_VERSION,fileService.getFileVersion(fileId))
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
        if (StringUtil.isNullOrEmpty(currentLock)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK, "")
                    .header(WopiHeaders.HEADER_X_WOPI_LOCK_FAILURE_REASON, "File is unlock")
                    .build();
        }else {
            if (requestedLock == null || !requestedLock.equals(currentLock)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .header(WopiHeaders.HEADER_X_WOPI_LOCK, currentLock)
                        .header(WopiHeaders.HEADER_X_WOPI_LOCK_FAILURE_REASON, "Lock mismatch during save")
                        .build();
            }
        }

        // 保存文件内容
        fileService.saveFile(fileId, request.getInputStream());
        String newVersion = fileService.getFileVersion(fileId);

        return ResponseEntity.ok()
                .header(WopiHeaders.HEADER_X_WOPI_LOCK,currentLock)
                .header(WopiHeaders.HEADER_X_WOPI_ITEM_VERSION, newVersion)
                .build();
    }


    // 6. GetLock (POST)
    @PostMapping("/{fileId}")
    public ResponseEntity<?> getLock(@PathVariable String fileId,
                                     @RequestParam("access_token") String accessToken,
                                     @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_OVERRIDE) String override,
                                     @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_LOCK, required = false) String lockId,
                                     @RequestHeader(value = WopiHeaders.HEADER_X_WOPI_OLD_LOCK, required = false) String oldLock
    ) {
        switch (override.toUpperCase()) {
            case "LOCK":
                if(StringUtil.isNullOrEmpty(oldLock)){
                    return handleLock(fileId, accessToken, lockId);
                }else{
                    return unlockAndRelock(fileId, accessToken, lockId,oldLock);
                }
            case "GET_LOCK":
                return handleGetLock(fileId, accessToken);
            case "REFRESH_LOCK":
                return refreshLock(fileId, accessToken, lockId);
            case "UNLOCK":
                return unlock(fileId, accessToken, lockId);
            default:
                return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                        .body("Unsupported WOPI operation: " + override);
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
                .header(WopiHeaders.HEADER_X_WOPI_ITEM_VERSION,fileService.getFileVersion(fileId))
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
                    .header(WopiHeaders.HEADER_X_WOPI_ITEM_VERSION,fileService.getFileVersion(fileId))
                    .body(Map.of("SupportsUpdate", true));
        }

        if (currentLock.equals(lockId)) {
            // 是同一个锁 => RefreshLock（刷新锁定时间）
            lockService.refreshLock(fileId);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(WopiHeaders.HEADER_X_WOPI_ITEM_VERSION,fileService.getFileVersion(fileId))
                    .body(Map.of("SupportsUpdate", true));
        }

        // 锁冲突
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .header("X-WOPI-Lock", currentLock)
                .header("X-WOPI-LockFailureReason", "Lock mismatch: file is locked by another client.")
                .body("Lock mismatch");
    }

    // 8. PutRelativeFile (POST)
    @PostMapping("/{fileId}/contents/putrelativefile")
    public ResponseEntity<PutRelativeFileResponse> putRelativeFile(@PathVariable String fileId,
                                                                   @RequestBody byte[] newFileContent) {
        // 用于保存为新文件，创建副本
        return null;

    }

    // 9. RenameFile (POST)
    @PostMapping("/{fileId}/renamefile")
    public ResponseEntity<Void> renameFile(@PathVariable String fileId,
                                           @RequestHeader("X-WOPI-RequestedName") String newFileName) {
        // ...
        return null;

    }

    // 10. Optional: DeleteFile (非标准，但你可扩展)
    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> deleteFile(@PathVariable String fileId) {
        // ...
        return null;

    }
}

