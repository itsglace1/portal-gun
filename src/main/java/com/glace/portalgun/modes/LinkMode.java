package com.glace.portalgun.modes;

import com.glace.portalgun.entity.PortalEntity;
import com.glace.portalgun.world.PortalPlacement;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LinkMode {
    private static final Map<UUID, PortalEntity> PENDING = new HashMap<>();
    private static final Map<UUID, PortalEntity> ACTIVE = new HashMap<>();
    private static final int PAIR_LIFETIME = 400;



    public static void shoot(Player player) {
        UUID id = player.getUUID();
        PortalEntity active = ACTIVE.get(id);
        if(active != null && !active.isRemoved()) {
            active.closeEarly();
            ACTIVE.remove(id);
        }
        PortalPlacement.Placement placement;
        PortalEntity first = PENDING.get(id);
        if(first != null && !first.isRemoved()) {
            placement = PortalPlacement.find(player.level(), player, 50);
            if(placement == null) {
                PortalModes.noRoom(player);
                return;
            }
            PortalEntity second = PortalModes.spawnPortal(player.level(), placement, PAIR_LIFETIME);
            PortalModes.link(first, second);
            first.setLifetime(PAIR_LIFETIME);
            PENDING.remove(id);
            ACTIVE.put(id, first);
            return;
        } else {
            placement = PortalPlacement.find(player.level(), player, 5);
            if(placement == null) {
                PortalModes.noRoom(player);
                return;
            }
            first = PortalModes.spawnPortal(player.level(), placement, PAIR_LIFETIME);
            PENDING.put(id, first);
        }

    }


}
