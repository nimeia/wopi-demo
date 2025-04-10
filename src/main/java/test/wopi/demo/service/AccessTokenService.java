package test.wopi.demo.service;

/**
 * 自定义接口，用于校验 access_token 是否有效
 */
public interface AccessTokenService {
    boolean isValid(String fileId, String token);
}
