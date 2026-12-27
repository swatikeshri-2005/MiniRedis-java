
package com.miniredis;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryStoreTest {

    private final InMemoryStore store = new InMemoryStore();

    @Test
    void testSetAndGet() {
        store.set("name", "Swati");
        assertEquals("Swati", store.get("name"));
    }

    @Test
    void testGetMissingKey() {
        assertNull(store.get("missing"));
    }

    @Test
    void testDelete() {
        store.set("name", "Swati");

        assertTrue(store.delete("name"));
        assertFalse(store.exists("name"));
    }

    @Test
    void testExists() {
        store.set("city", "Kolkata");

        assertTrue(store.exists("city"));
        assertFalse(store.exists("unknown"));
    }

    @Test
    void testExpireAndTTL() {
        store.set("name", "Swati");

        assertTrue(store.expire("name", 10));
        assertTrue(store.ttl("name") >= 1);
        assertTrue(store.ttl("name") <= 10);
    }

    @Test
    void testExpireMissingKey() {
        assertFalse(store.expire("missing", 10));
        assertEquals(-2, store.ttl("missing"));
    }

    @Test
    void testExpiredKey() throws InterruptedException {
        store.set("temp", "value");
        store.expire("temp", 1);

        Thread.sleep(1200);

        assertNull(store.get("temp"));
        assertEquals(-2, store.ttl("temp"));
    }

    @Test
    void testSetRemovesPreviousExpiration() {
        store.set("name", "Swati");
        store.expire("name", 10);

        store.set("name", "Updated");

        assertEquals("Updated", store.get("name"));
        assertEquals(-1, store.ttl("name"));
    }

    @Test
    void testFlushDB() {
        store.set("a", "100");
        store.set("b", "200");
        store.expire("a", 60);

        store.flushDB();

        assertEquals(0, store.size());
        assertFalse(store.exists("a"));
        assertFalse(store.exists("b"));
    }
}
