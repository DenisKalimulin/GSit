package dev.geco.gsit.service;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/** Standalone deterministic regression checks (no server or external test library required). */
public final class PlayerSitCooldownTest {
    public static void main(String[] args) {
        AtomicLong clock = new AtomicLong();
        PlayerSitCooldown cooldown = new PlayerSitCooldown(clock::get);
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();

        check(!cooldown.isActive(first, 1), "first mount must be allowed");
        cooldown.markDismount(first, 1);
        check(cooldown.isActive(first, 1), "immediate remount must be blocked");
        check(!cooldown.isActive(second, 1), "another rider must be unaffected");
        clock.set(999_999_999L);
        check(cooldown.isActive(first, 1), "must block before 1 second");
        clock.set(1_000_000_000L);
        check(!cooldown.isActive(first, 1), "must allow after 1 second");

        cooldown.markDismount(first, 3);
        clock.addAndGet(2_000_000_000L);
        check(cooldown.isActive(first, 3), "custom duration must be respected");
        clock.addAndGet(1_000_000_000L);
        check(!cooldown.isActive(first, 3), "custom duration must expire");

        cooldown.markDismount(first, 1);
        check(!cooldown.isActive(first, 0), "0 disables cooldown");
        check(!cooldown.isActive(first, 1), "disabling clears old state");
        cooldown.markDismount(first, 0);
        check(!cooldown.isActive(first, 1), "disabled dismount must not create state");

        cooldown.markDismount(first, 1);
        cooldown.markDismount(second, 1);
        cooldown.clear(first);
        check(!cooldown.isActive(first, 1), "quit cleanup");
        check(cooldown.isActive(second, 1), "other rider unaffected by quit");
        cooldown.clearAll();
        check(!cooldown.isActive(second, 1), "reload clears state");
        System.out.println("PlayerSitCooldown: all checks passed");
    }
    private static void check(boolean condition, String reason) {
        if(!condition) throw new AssertionError(reason);
    }
}
