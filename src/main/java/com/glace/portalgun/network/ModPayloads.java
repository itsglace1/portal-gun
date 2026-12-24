package com.glace.portalgun.network;

import com.glace.portalgun.PortalGun;
import com.glace.portalgun.component.ModDataComponents;
import com.glace.portalgun.component.PortalGunData;
import com.glace.portalgun.entity.ModEntities;
import com.glace.portalgun.entity.PortalEntity;
import com.glace.portalgun.item.ModItems;
import com.glace.portalgun.world.PortalPlacement;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ModPayloads {
    private static final Map<UUID, Long> LAST_SHOT = new HashMap<>();

    public static void init() { //https://www.youtube.com/watch?v=ukyC7pu6WmM
        PayloadTypeRegistry.serverboundPlay().register(SetModePayload.TYPE, SetModePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SetModePayload.TYPE, (payload, context) -> {
           Player player = context.player();
            ItemStack itemStack = player.getItemInHand(InteractionHand.MAIN_HAND);
            if(!itemStack.is(ModItems.PORTAL_GUN)) {
                return;
            }
            if(payload.mode() < 0 || payload.mode() > 2) {
                return;
            }
            PortalGunData data = itemStack.getOrDefault(ModDataComponents.GUN_DATA, PortalGunData.DEFAULT);
            itemStack.set(ModDataComponents.GUN_DATA, data.withMode(payload.mode()));
            PortalGun.LOGGER.info("portal man" + payload.mode());
        });

        PayloadTypeRegistry.serverboundPlay().register(ShootPayload.TYPE, ShootPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ShootPayload.TYPE, ((payload, context) -> {
            Player player = context.player();
            ItemStack itemStack = player.getItemInHand(InteractionHand.MAIN_HAND);
            if(!itemStack.is(ModItems.PORTAL_GUN)) {
                return;
            }
            long now = player.level().getGameTime();
            if (now - LAST_SHOT.getOrDefault(player.getUUID(), -100L) < 20) {
                return;
            }
            LAST_SHOT.put(player.getUUID(), now);
            PortalPlacement.Placement placement = PortalPlacement.find(player.level(), player);
            if(placement == null) {
                player.sendOverlayMessage(Component.literal("Not enough room to create a portal!").withColor(TextColor.RED));
                player.level().playSound(null, player.blockPosition() ,SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 1.0f, 1.0f);
                return;
            }
            PortalPlacement.clearPlants(player.level(), PortalPlacement.box(placement.center(), placement.facing(), placement.quarterTurns()));
            PortalEntity portalEntity = new PortalEntity(ModEntities.PORTAL, player.level());
            portalEntity.setPos(placement.center());
            portalEntity.setFacing(placement.facing());
            portalEntity.setQuarterTurns(placement.quarterTurns());
            player.level().addFreshEntity(portalEntity);
        }));
    }
}
