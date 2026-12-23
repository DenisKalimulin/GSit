package dev.geco.gsit.service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/** Per-rider cooldown measured with an injectable monotonic clock. */
final class PlayerSitCooldown {

    private final ConcurrentHashMap<UUID, Long> dismountTimes = new ConcurrentHashMap<>();
    private final LongSupplier nanoTime;

    PlayerSitCooldown(LongSupplier nanoTime) {
        this.nanoTime = nanoTime;
    }

    void markDismount(UUID rider, int seconds) {
        if(seconds <= 0) {
            clear(rider);
            return;
        }
        dismountTimes.put(rider, nanoTime.getAsLong());
    }

    boolean isActive(UUID rider, int seconds) {
        if(seconds <= 0) {
            clear(rider);
            return false;
        }
        long duration = TimeUnit.SECONDS.toNanos(seconds);
        return dismountTimes.computeIfPresent(rider,
            (id, started) -> nanoTime.getAsLong() - started >= duration ? null : started) != null;
    }

    void clear(UUID rider) { dismountTimes.remove(rider); }

    void clearAll() { dismountTimes.clear(); }
}
