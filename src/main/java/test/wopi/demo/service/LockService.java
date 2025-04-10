package test.wopi.demo.service;

import java.util.Optional;

public interface LockService {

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
