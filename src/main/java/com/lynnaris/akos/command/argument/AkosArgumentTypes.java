package com.lynnaris.akos.command.argument;

import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.team.TeamSizeCategory;
import com.lynnaris.akos.game.world.WorldRestoreTarget;
import com.lynnaris.akos.minigame.MinigameDefinition;
import java.util.Collection;
import java.util.List;

public final class AkosArgumentTypes {

    private AkosArgumentTypes() {
    }

    public static RuntimeStringArgumentType minigameIds() {
        return new RuntimeStringArgumentType(
            "akos:minigame_id",
            "minigame-id",
            () -> GameManager.getRegisteredGames().stream()
                .map(MinigameDefinition::id)
                .toList()
        );
    }

    public static RuntimeStringArgumentType activeWorldRestoreTargetIds() {
        return new RuntimeStringArgumentType(
            "akos:world_restore_target_id",
            "target-id",
            () -> currentSession()
                .map(session -> session.getWorldRestoreTargets().stream()
                    .map(WorldRestoreTarget::getTargetId)
                    .toList())
                .orElseGet(List::of)
        );
    }

    public static RuntimeStringArgumentType activeWorldRestoreContractIds() {
        return new RuntimeStringArgumentType(
            "akos:world_restore_contract_id",
            "contract-id",
            () -> currentSession()
                .map(session -> session.getWorldRestoreTargets().stream()
                    .map(WorldRestoreTarget::getContractId)
                    .distinct()
                    .toList())
                .orElseGet(List::of)
        );
    }

    public static RuntimeStringArgumentType activeWorldIds() {
        return new RuntimeStringArgumentType(
            "akos:world_id",
            "world-id",
            () -> currentSession()
                .map(session -> session.getWorldRestoreTargets().stream()
                    .map(target -> target.getWorldId().toString())
                    .distinct()
                    .toList())
                .orElseGet(List::of)
        );
    }

    public static RuntimeStringArgumentType teamSizeCategories() {
        return new RuntimeStringArgumentType(
            "akos:team_size_category",
            "1p|2p|3p|4p",
            () -> java.util.Arrays.stream(TeamSizeCategory.values())
                .map(TeamSizeCategory::getStorageKey)
                .toList()
        );
    }

    private static java.util.Optional<GameSession> currentSession() {
        return GameManager.getCurrentSession();
    }
}
