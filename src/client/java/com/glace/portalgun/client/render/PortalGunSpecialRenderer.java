package com.glace.portalgun.client.render;

import com.glace.portalgun.PortalGun;
import com.glace.portalgun.client.LeverHold;
import com.glace.portalgun.client.model.PortalGunMovablesModel;
import com.glace.portalgun.component.ModDataComponents;
import com.glace.portalgun.component.PortalGunData;
import com.glace.portalgun.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class PortalGunSpecialRenderer implements SpecialModelRenderer<Float> {
    private static final Identifier TEXTURE = PortalGun.id("textures/item/portal_gun_movables.png");
    private final PortalGunMovablesModel model;

    public PortalGunSpecialRenderer(PortalGunMovablesModel portalGunMovablesModel) {
        model = portalGunMovablesModel;
    }

    @Override
    public void submit(@Nullable Float argument, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        poseStack.pushPose();
        poseStack.translate(0.5f, 1.5f, 0.5f);
        poseStack.scale(-1f, -1f, 1f);
        model.lever.zRot = (float) Math.toRadians(-45 - argument * 90);

        model.core.xRot = (Util.getMillis() % 11000L) / 11000f * Mth.TWO_PI;
        model.core.yRot = (Util.getMillis() % 9000L) / 9000f * Mth.TWO_PI;
        model.core.zRot = (Util.getMillis() % 13000L) / 13000f * Mth.TWO_PI;
        model.core.y = 8.0F + 0.15F * Mth.sin(Util.getMillis() / 4000f * Mth.TWO_PI);
        submitNodeCollector.submitModelPart(model.lever, poseStack, RenderTypes.entityCutout(TEXTURE), lightCoords, overlayCoords, null);
        submitNodeCollector.submitModelPart(model.core, poseStack, RenderTypes.entityCutout(TEXTURE), lightCoords, overlayCoords, null);
        poseStack.popPose();


    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {

    }

    @Override
    public @Nullable Float extractArgument(ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        if(LeverHold.active && mc.player != null && stack.is(ModItems.PORTAL_GUN) && mc.player.getMainHandItem().is(ModItems.PORTAL_GUN)) {
            return LeverHold.value;
        } else if(LeverHold.pendingMode >= 0 && mc.player != null && stack.is(ModItems.PORTAL_GUN) && mc.player.getMainHandItem().is(ModItems.PORTAL_GUN)) {
            return LeverHold.pendingMode * 0.5f;
        } else {
            return stack.getOrDefault(ModDataComponents.GUN_DATA, PortalGunData.DEFAULT).mode() * 0.5f;
        }

    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<Float> {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public @Nullable SpecialModelRenderer<Float> bake(BakingContext context) {
            return new PortalGunSpecialRenderer(new PortalGunMovablesModel(context.entityModelSet().bakeLayer(PortalGunMovablesModel.LAYER_LOCATION)));
        }

        @Override
        public MapCodec<? extends SpecialModelRenderer.Unbaked<Float>> type() {
            return MAP_CODEC;
        }


    }
}
