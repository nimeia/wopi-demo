package test.wopi.demo.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InMemoryLockService implements LockService {

    // fileId -> LockEntry
    private final Map<String, LockEntry> lockMap = new ConcurrentHashMap<>();

    // 简单 access_token 校验逻辑（可替换为真实验证逻辑）
    @Override
    public boolean isTokenValid(String fileId, String accessToken) {
        return accessToken != null && !accessToken.trim().isEmpty();
    }

    @Override
    public String getCurrentLock(String fileId) {
        LockEntry entry = lockMap.get(fileId);
        if (entry == null || entry.isExpired()) {
            lockMap.remove(fileId);
            return null;
        }
        return entry.getLockId();
    }

    @Override
    public void setLock(String fileId, String lockId) {
        lockMap.put(fileId, new LockEntry(lockId));
    }

    @Override
    public void refreshLock(String fileId) {
        LockEntry entry = lockMap.get(fileId);
        if (entry != null) {
            entry.refresh();
        }
    }

    @Override
    public void clearLock(String fileId) {
        lockMap.remove(fileId);
    }

    /**
     * 内部锁对象
     */
    private static class LockEntry {
        private final String lockId;
        private long timestamp;

        private static final long EXPIRATION_TIME_MILLIS = 30 * 60 * 1000; // 30分钟

        public LockEntry(String lockId) {
            this.lockId = lockId;
            this.timestamp = System.currentTimeMillis();
        }

        public String getLockId() {
            return lockId;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() - timestamp > EXPIRATION_TIME_MILLIS;
        }

        public void refresh() {
            this.timestamp = System.currentTimeMillis();
        }
    }
}

