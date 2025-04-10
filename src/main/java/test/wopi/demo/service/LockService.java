package test.wopi.demo.service;

public interface LockService {

    /**
     * 校验 access_token 是否有效
     */
    boolean isTokenValid(String fileId, String accessToken);

    /**
     * 获取当前文件的锁，如果没有则返回 null
     */
    String getCurrentLock(String fileId);

    /**
     * 设置文件锁
     */
    void setLock(String fileId, String lockId);

    /**
     * 刷新已有锁的时间戳
     */
    void refreshLock(String fileId);

    /**
     * 释放锁
     */
    void clearLock(String fileId);
}
