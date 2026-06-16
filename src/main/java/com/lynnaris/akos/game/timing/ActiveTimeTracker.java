package com.lynnaris.akos.game.timing;

import com.lynnaris.akos.game.exception.GameLifecycleException;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public final class ActiveTimeTracker {

    private Duration accumulatedActiveTime;
    private long tickCount;
    private Instant lastTickAt;
    private Instant runningSince;

    public ActiveTimeTracker() {
        this(Duration.ZERO, 0L, null, null);
    }

    private ActiveTimeTracker(
        Duration accumulatedActiveTime,
        long tickCount,
        Instant lastTickAt,
        Instant runningSince
    ) {
        this.accumulatedActiveTime = Objects.requireNonNull(accumulatedActiveTime, "accumulatedActiveTime");
        this.tickCount = tickCount;
        this.lastTickAt = lastTickAt;
        this.runningSince = runningSince;
    }

    public static ActiveTimeTracker restore(SessionTimingSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        return new ActiveTimeTracker(
            snapshot.accumulatedActiveTime(),
            snapshot.tickCount(),
            snapshot.lastTickAt(),
            null
        );
    }

    public synchronized void resume() {
        if (runningSince == null) {
            runningSince = Instant.now();
        }
    }

    public synchronized void pause() {
        if (runningSince == null) {
            return;
        }

        accumulatedActiveTime = accumulatedActiveTime.plus(Duration.between(runningSince, Instant.now()));
        runningSince = null;
    }

    public synchronized void recordTick() {
        if (runningSince == null) {
            throw new GameLifecycleException("Cannot record active gameplay time while the session is not running.");
        }

        tickCount++;
        lastTickAt = Instant.now();
    }

    public synchronized Duration getAccumulatedActiveTime() {
        return snapshot().accumulatedActiveTime();
    }

    public synchronized long getTickCount() {
        return tickCount;
    }

    public synchronized Instant getLastTickAt() {
        return lastTickAt;
    }

    public synchronized SessionTimingSnapshot snapshot() {
        Duration currentActiveTime = accumulatedActiveTime;

        if (runningSince != null) {
            currentActiveTime = currentActiveTime.plus(Duration.between(runningSince, Instant.now()));
        }

        return new SessionTimingSnapshot(currentActiveTime, tickCount, lastTickAt);
    }
}
