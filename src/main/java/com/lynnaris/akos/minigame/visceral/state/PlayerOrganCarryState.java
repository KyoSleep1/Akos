package com.lynnaris.akos.minigame.visceral.state;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public final class PlayerOrganCarryState {

    private Set<OrganType> acquiredOrgans = EnumSet.noneOf(OrganType.class);
    private Set<OrganType> placedOrgans = EnumSet.noneOf(OrganType.class);
    private String lastInteractionBodyId;
    private OrganType lastPlacedOrgan;

    public Set<OrganType> getAcquiredOrgans() {
        ensureSets();
        return Collections.unmodifiableSet(acquiredOrgans);
    }

    public Set<OrganType> getPlacedOrgans() {
        ensureSets();
        return Collections.unmodifiableSet(placedOrgans);
    }

    public String getLastInteractionBodyId() {
        return lastInteractionBodyId;
    }

    public OrganType getLastPlacedOrgan() {
        return lastPlacedOrgan;
    }

    public void recordAcquired(OrganType organType, String bodyId) {
        ensureSets();
        acquiredOrgans.add(organType);
        lastInteractionBodyId = bodyId;
    }

    public void recordPlaced(OrganType organType) {
        ensureSets();
        placedOrgans.add(organType);
        lastPlacedOrgan = organType;
    }

    private void ensureSets() {
        if (!(acquiredOrgans instanceof EnumSet)) {
            acquiredOrgans = acquiredOrgans == null || acquiredOrgans.isEmpty()
                ? EnumSet.noneOf(OrganType.class)
                : EnumSet.copyOf(acquiredOrgans);
        }

        if (!(placedOrgans instanceof EnumSet)) {
            placedOrgans = placedOrgans == null || placedOrgans.isEmpty()
                ? EnumSet.noneOf(OrganType.class)
                : EnumSet.copyOf(placedOrgans);
        }
    }
}
