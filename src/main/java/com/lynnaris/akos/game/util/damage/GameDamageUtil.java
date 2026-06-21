package com.lynnaris.akos.game.util.damage;

import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import java.util.Objects;

public final class GameDamageUtil {

    private GameDamageUtil() {
    }

    public static DamageCause requireDamageCause(String damageCauseId) {
        return Objects.requireNonNull(
            DamageCause.getAssetMap().getAsset(damageCauseId),
            "Missing damage cause '" + damageCauseId + "'."
        );
    }
}
