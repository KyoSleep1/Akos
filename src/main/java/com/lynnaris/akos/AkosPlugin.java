package com.lynnaris.akos;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.logger.HytaleLogger;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.registry.InMemoryMinigameRegistry;

import javax.annotation.Nonnull;
import java.util.logging.Level;

public class AkosPlugin extends JavaPlugin {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static AkosPlugin instance;
    private GameManager gameManager;

    public AkosPlugin(@Nonnull JavaPluginInit init) {
        super(init);
        instance = this;
    }

    public static AkosPlugin getInstance() {
        return instance;
    }

    @Override
    protected void setup() {
        LOGGER.at(Level.INFO).log("[AKOS] Setting up...");
        gameManager = new GameManager(new InMemoryMinigameRegistry());
        LOGGER.at(Level.INFO).log("[AKOS] Setup complete!");
    }

    @Override
    protected void start() {
        LOGGER.at(Level.INFO).log("[AKOS] Started!");
    }

    @Override
    protected void shutdown() {
        LOGGER.at(Level.INFO).log("[AKOS] Shutting down...");
        gameManager = null;
        instance = null;
    }

    public GameManager getGameManager() {
        return gameManager;
    }
}
