package com.lynnaris.akos.registry;

import com.lynnaris.akos.game.exception.MinigameRegistryException;
import com.lynnaris.akos.minigame.MinigameDefinition;

import com.lynnaris.akos.minigame.visceral.VisceralKeyMinigame;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public final class MinigameRegistry {

  private static final ReadWriteLock DEFINITIONS_LOCK = new ReentrantReadWriteLock();
  private static final Map<String, MinigameDefinition> definitions = new LinkedHashMap<>();

  public static void init() {
    clear();
    registerAll();
  }

  private static void registerAll() {
    MinigameRegistry.registerAll(List.of(
        new MinigameDefinition(VisceralKeyMinigame.ID, VisceralKeyMinigame::build)
    ));
  }

  public static void clear() {
    DEFINITIONS_LOCK.writeLock().lock();

    try {
      definitions.clear();
    } finally {
      DEFINITIONS_LOCK.writeLock().unlock();
    }
  }

  public static void register(MinigameDefinition definition) {
    DEFINITIONS_LOCK.writeLock().lock();

    try {
      Objects.requireNonNull(definition, "definition");

      if (definitions.containsKey(definition.id())) {
        throw new MinigameRegistryException(
            "A minigame is already registered with id '" + definition.id() + "'."
        );
      }

      definitions.put(definition.id(), definition);

      try {
        definition.create().onRegister();
      } catch (RuntimeException exception) {
        definitions.remove(definition.id());
        throw exception;
      }
    } finally {
      DEFINITIONS_LOCK.writeLock().unlock();
    }
  }

  public static void registerAll(Collection<MinigameDefinition> minigames) {
    Objects.requireNonNull(minigames, "minigames");

    for (MinigameDefinition minigame : minigames) {
      register(minigame);
    }
  }

  public static Optional<MinigameDefinition> find(String gameId) {
    DEFINITIONS_LOCK.readLock().lock();

    try {
      return Optional.ofNullable(definitions.get(gameId));
    } finally {
      DEFINITIONS_LOCK.readLock().unlock();
    }
  }

  public static Collection<MinigameDefinition> getAll() {
    DEFINITIONS_LOCK.readLock().lock();

    try {
      return Collections.unmodifiableList(List.copyOf(definitions.values()));
    } finally {
      DEFINITIONS_LOCK.readLock().unlock();
    }
  }
}
