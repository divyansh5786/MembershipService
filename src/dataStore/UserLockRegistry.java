package dataStore;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

public class UserLockRegistry {
    private final ConcurrentMap<String, ReentrantLock> lockMap = new ConcurrentHashMap<>();

    public <T> void withLock(String userId, Supplier<T> action){
        Lock lock = lockMap.computeIfAbsent(userId, k -> new ReentrantLock());
        lock.lock();
        try {
            action.get();
        }catch (RuntimeException e) {
            System.out.println("Locked operation failed for user "+ userId + " : " + e.getMessage()+ e);
            throw e;
        }
        finally { lock.unlock(); }
    }
    public void withLock(String userId, Runnable action) {
        withLock(userId, () -> { action.run(); return null; });
    }
}
