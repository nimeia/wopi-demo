package test.wopi.demo.api;

import jakarta.annotation.Resource;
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

import java.io.IOException;
import java.io.InputStream;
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
                .contentLength(meta.getSize())
                .contentType(MediaType.parseMediaType(meta.getMimeType()))
                .body(new InputStreamResource(inputStream));
    }

    // 3. PutFile (POST) — 保存文档
    @PostMapping("/{fileId}/contents")
    public ResponseEntity<Void> putFileContents(@PathVariable String fileId,
                                                @RequestBody byte[] content) {
        // ...
        return null;

    }

    // 5. Unlock (POST)
    @PostMapping("/{fileId}/unlock")
    public ResponseEntity<Void> unlock(@PathVariable String fileId,
                                       @RequestHeader("X-WOPI-Lock") String lockId) {
        // ...
        return null;

    }

    // 6. GetLock (POST)
    @PostMapping("/{fileId}")
    public ResponseEntity<?> getLock(@PathVariable String fileId,
                                            @RequestParam("access_token") String accessToken,
                                            @RequestHeader("X-WOPI-Override") String override,
                                            @RequestHeader(value = "X-WOPI-Lock", required = false) String lockId) {
        switch (override.toUpperCase()) {
            case "LOCK":
                return handleLock(fileId, accessToken, lockId);
            case "GET_LOCK":
                return handleGetLock(fileId, accessToken);
            case "REFRESH_LOCK":
                return refreshLock(fileId,accessToken,lockId);
            default:
                return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                        .body("Unsupported WOPI operation: " + override);
        }
    }

    private ResponseEntity<?> handleGetLock(String fileId, String accessToken) {
        if (!lockService.isTokenValid(fileId, accessToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid access_token");
        }

        String currentLock = lockService.getCurrentLock(fileId);

        if (currentLock != null) {
            return ResponseEntity.ok()
                    .header("X-WOPI-Lock", currentLock)
                    .build();
        } else {
            return ResponseEntity.ok().build(); // 文件未加锁
        }
    }

    private ResponseEntity<?> handleLock(String fileId, String accessToken, String lockId) {
        if (lockId == null || lockId.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing X-WOPI-Lock header");
        }

        if (!lockService.isTokenValid(fileId, accessToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid access_token");
        }

        String currentLock = lockService.getCurrentLock(fileId);

        if (currentLock == null) {
            // 文件未上锁 => 设置锁
            lockService.setLock(fileId, lockId);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("SupportsUpdate", true));
        }

        if (currentLock.equals(lockId)) {
            // 是同一个锁 => RefreshLock（刷新锁定时间）
            lockService.refreshLock(fileId);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("SupportsUpdate", true));
        }

        // 锁冲突
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .header("X-WOPI-Lock", currentLock)
                .header("X-WOPI-LockFailureReason", "Lock mismatch: file is locked by another client.")
                .body("Lock mismatch");
    }

    // 7. UnlockAndRelock (POST)
    @PostMapping("/{fileId}/unlockandrelock")
    public ResponseEntity<Void> unlockAndRelock(@PathVariable String fileId,
                                                @RequestHeader("X-WOPI-OldLock") String oldLockId,
                                                @RequestHeader("X-WOPI-Lock") String newLockId) {
        // ...
        return null;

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

