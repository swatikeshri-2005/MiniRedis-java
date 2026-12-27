
package com.miniredis;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class InMemoryStore {

    private final ConcurrentMap<String, String> storage =
            new ConcurrentHashMap<>();

    private final ConcurrentMap<String, Long> expiration =
            new ConcurrentHashMap<>();

    public synchronized void set(String key, String value) {
        storage.put(key, value);
        expiration.remove(key);
    }

    public synchronized String get(String key) {
        removeIfExpired(key);
        return storage.get(key);
    }

    public synchronized boolean delete(String key) {
        expiration.remove(key);
        return storage.remove(key) != null;
    }

    public synchronized boolean exists(String key) {
        removeIfExpired(key);
        return storage.containsKey(key);
    }

    public synchronized boolean expire(String key, long seconds) {
        removeIfExpired(key);

        if (!storage.containsKey(key)) {
            return false;
        }

        if (seconds <= 0) {
            storage.remove(key);
            expiration.remove(key);
            return true;
        }

        long expiryTime;

        try {
            expiryTime = Math.addExact(
                    System.currentTimeMillis(),
                    Math.multiplyExact(seconds, 1000L)
            );
        } catch (ArithmeticException e) {
            expiryTime = Long.MAX_VALUE;
        }

        expiration.put(key, expiryTime);
        return true;
    }

    public synchronized long ttl(String key) {
        removeIfExpired(key);

        if (!storage.containsKey(key)) {
            return -2;
        }

        Long expiryTime = expiration.get(key);

        if (expiryTime == null) {
            return -1;
        }

        long remaining =
                expiryTime - System.currentTimeMillis();

        if (remaining <= 0) {
            storage.remove(key);
            expiration.remove(key);
            return -2;
        }

        return remaining / 1000 +
                (remaining % 1000 == 0 ? 0 : 1);
    }

    private void removeIfExpired(String key) {
        Long expiryTime = expiration.get(key);

        if (expiryTime != null &&
                System.currentTimeMillis() >= expiryTime) {

            storage.remove(key);
            expiration.remove(key);
        }
    }

    public synchronized int size() {
        for (String key : storage.keySet()) {
            removeIfExpired(key);
        }

        return storage.size();
    }

    public synchronized void clear() {
        flushDB();
    }

    public synchronized void flushDB() {
        storage.clear();
        expiration.clear();
    }
}
