package com.glace.portalgun.client;

import com.glace.portalgun.PortalGun;
import com.glace.portalgun.component.ModDataComponents;
import com.glace.portalgun.component.PortalGunData;
import com.glace.portalgun.item.ModItems;
import com.glace.portalgun.network.SetModePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

public class LeverHold {
    private static final Identifier BASE = PortalGun.id("textures/gui/lever_base.png");
    private static final Identifier HANDLE = PortalGun.id("textures/gui/lever_handle.png");

    public static boolean active = false;
    public static float value = 0;
    private static int lastStep;
    public static int pendingMode = -1;
    private static int pendingClearTicks = 0;

    public static void start(Player player) {
        active = true;
        pendingMode = -1;
        int mode = player.getMainHandItem().getOrDefault(ModDataComponents.GUN_DATA, PortalGunData.DEFAULT).mode();
        value = mode * 0.5f;
        lastStep = Math.round(value * 8);
    }

    public static void onMouseMove(double x, double y) {
        float nearest = Math.round(value * 2) / 2f;
        float distance = Math.abs(value - nearest);
        float scale = distance * 2 + 0.1f;
        value = Math.clamp(value + (float) (y / 80 * scale), 0f, 1f);
        int step = Math.round(value * 8);
        if(step != lastStep) {
            lastStep = step;
            if(step % 4 == 0) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.LEVER_CLICK, 0.8f + value * 0.3f, 0.6f));
            } else {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 0.8f + value * 0.3f, 0.25f));
            }
        }
    }

    public static int mode() {
        return Math.round(value * 2);
    }

    public static void tick(Minecraft mc) {
        if(pendingMode >= 0 && mc.player != null && mc.player.getItemInHand(InteractionHand.MAIN_HAND).getOrDefault(ModDataComponents.GUN_DATA, PortalGunData.DEFAULT).mode() == pendingMode) {
            pendingClearTicks++;
            if(pendingClearTicks == 1) {
                pendingMode = -1;
                pendingClearTicks = 0;
            }

        }
        if(!active) {
            return;
        }

        if(mc.player == null || !mc.player.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.PORTAL_GUN)) {
            active = false;
            return;
        }

        if(!mc.options.keyUse.isDown()) {
            ClientPlayNetworking.send(new SetModePayload(mode()));
            pendingClearTicks = 0;
            pendingMode = mode();
            active = false;
        }
    }

    public static void render(final GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!active) {
            return;
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate((float) graphics.guiWidth() / 2 + 10, (float) graphics.guiHeight() / 2 - 22);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BASE, 0, 0, 0, 0, 13, 45, 13, 45);
        graphics.blit(RenderPipelines.GUI_TEXTURED, HANDLE, -2, Math.round(value * 32), 0, 0, 17, 13, 17, 13);
        graphics.pose().popMatrix();
    }
}
