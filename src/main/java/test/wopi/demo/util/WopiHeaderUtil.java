package test.wopi.demo.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class WopiHeaderUtil {

    /**
     * 从 HttpServletRequest 中提取所有常见的 WOPI Header，封装成 WopiHeaders 对象
     */
    public static WopiHeaders extractWopiHeaders(HttpServletRequest request) {
        return new WopiHeaders(request);
    }

    /**
     * 构建包含 Lock 和 ItemVersion 的标准 WOPI 响应头
     */
    public static HttpHeaders buildResponseHeaders(String lock, String itemVersion) {
        HttpHeaders headers = new HttpHeaders();
        if (lock != null) {
            headers.add(WopiHeaders.HEADER_X_WOPI_LOCK, lock);
        }
        if (itemVersion != null) {
            headers.add(WopiHeaders.HEADER_X_WOPI_ITEM_VERSION, itemVersion);
        }
        return headers;
    }

    /**
     * 便捷创建带 WOPI Header 的响应体
     */
    public static ResponseEntity<Void> buildEmptyResponseWithHeaders(String lock, String version, HttpStatus status) {
        return new ResponseEntity<>(null, buildResponseHeaders(lock, version), status);
    }

    /**
     * 返回带 Lock 的冲突响应（比如锁不匹配）
     */
    public static ResponseEntity<Void> buildLockConflictResponse(String existingLock) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(WopiHeaders.HEADER_X_WOPI_LOCK, existingLock);
        return new ResponseEntity<>(null, headers, HttpStatus.CONFLICT);
    }

    /**
     * Extracts the access token from the provided authorization header.
     *
     * @param authHeader the authorization header, expected to start with "Bearer "
     * @return the extracted access token, or null if the header is not valid or does not contain a token
     */
    public static String extractAccessToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring("Bearer ".length());
        }
        return null;
    }
}