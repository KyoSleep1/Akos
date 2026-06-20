package com.lynnaris.akos.game.runtime;

import com.hypixel.hytale.logger.HytaleLogger;
import com.lynnaris.akos.Reference;
import com.lynnaris.akos.game.GameManager;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;

public final class GameTickService {

    private static final long TICK_INTERVAL_MILLIS = 50L;
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    private static ScheduledExecutorService executorService;

    private GameTickService() {
    }

    public static void init() {
        if (!RUNNING.compareAndSet(false, true)) {
            return;
        }

        executorService = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "akos-game-tick");
            thread.setDaemon(true);
            return thread;
        });
        executorService.scheduleAtFixedRate(GameTickService::tickSafely, TICK_INTERVAL_MILLIS, TICK_INTERVAL_MILLIS, TimeUnit.MILLISECONDS);
        LOGGER.at(Level.INFO).log(Reference.LOG_PREFIX + " Game tick service started.");
    }

    public static void stop() {
        if (!RUNNING.compareAndSet(true, false)) {
            return;
        }

        if (executorService != null) {
            executorService.shutdownNow();
            executorService = null;
        }

        LOGGER.at(Level.INFO).log(Reference.LOG_PREFIX + " Game tick service stopped.");
    }

    private static void tickSafely() {
        if (!RUNNING.get() || !GameManager.isRunning()) {
            return;
        }

        try {
            GameManager.tick();
        } catch (RuntimeException exception) {
            LOGGER.at(Level.WARNING).log(Reference.LOG_PREFIX + " Game tick failed.", exception);
        }
    }
}
