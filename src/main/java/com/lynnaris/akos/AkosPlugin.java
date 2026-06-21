package com.lynnaris.akos;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.logger.HytaleLogger;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.registry.CommandRegistry;
import com.lynnaris.akos.registry.GameSystemRegistry;
import com.lynnaris.akos.registry.MinigameRegistry;
import com.lynnaris.akos.game.runtime.GameTickService;
import com.lynnaris.akos.game.storage.StorageManager;
import com.lynnaris.akos.listener.PlayerSessionListener;

import javax.annotation.Nonnull;
import java.util.logging.Level;

public class AkosPlugin extends JavaPlugin {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static AkosPlugin instance;

    public AkosPlugin(@Nonnull JavaPluginInit init) {
        super(init);
        instance = this;
    }

    @Override
    protected void setup() {
        LOGGER.at(Level.INFO).log(Reference.LOG_PREFIX + " Setting up...");
        StorageManager.init();
        LOGGER.at(Level.INFO).log(Reference.LOG_PREFIX + " Storage provider: " + StorageManager.describeProvider());
        MinigameRegistry.init();
        GameSystemRegistry.init(this);
        GameManager.init();
        CommandRegistry.init(this);
        PlayerSessionListener.init(this);
        LOGGER.at(Level.INFO).log(Reference.LOG_PREFIX + " Setup complete!");
    }

    @Override
    protected void start() {
        LOGGER.at(Level.INFO).log(Reference.LOG_PREFIX + " Started!");
    }

    @Override
    protected void shutdown() {
        LOGGER.at(Level.INFO).log(Reference.LOG_PREFIX + " Shutting down...");
        GameTickService.stop();
        GameManager.shutdown();
        StorageManager.shutdown();
        MinigameRegistry.clear();
        instance = null;
    }

    public static AkosPlugin getInstance() {
        return instance;
    }
}
