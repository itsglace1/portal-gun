package com.glace.portalgun.client.render;

import com.glace.portalgun.PortalGun;
import com.glace.portalgun.entity.PortalEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class PortalRenderer extends EntityRenderer<PortalEntity, PortalRenderState> {
    private static final Identifier PORTAL_IDLE = PortalGun.id("textures/entity/portal.png");
    private static final Identifier PORTAL_OPEN = PortalGun.id("textures/entity/portal_open.png");
    private static final Identifier PORTAL_CLOSE = PortalGun.id("textures/entity/portal_close.png");

    private static final int OPEN_FRAMES = 1;
    private static final int IDLE_FRAMES = 1;
    private static final int CLOSE_FRAMES = 1;

    private static final int TICKS_PER_FRAME = 2;


    public PortalRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public PortalRenderState createRenderState() {
        return new PortalRenderState();
    }

    @Override
    public void extractRenderState(PortalEntity entity, PortalRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.facing = entity.getFacing();
        state.quarterTurns = entity.getQuarterTurns();
        int frame;
        int frames;
        int openTicks = OPEN_FRAMES * TICKS_PER_FRAME;
        int closeStart = entity.getCloseAt() - CLOSE_FRAMES * TICKS_PER_FRAME;
        if(state.ageInTicks < openTicks) {
            frame = (int) (state.ageInTicks / TICKS_PER_FRAME);
            frames = OPEN_FRAMES;
            state.texture = PORTAL_OPEN;
        } else if(state.ageInTicks >= closeStart) {
            frame = (int) ((state.ageInTicks - closeStart) / TICKS_PER_FRAME);
            frames = CLOSE_FRAMES;
            state.texture = PORTAL_CLOSE;
        } else {
            frame = (int) ((state.ageInTicks - openTicks) / TICKS_PER_FRAME) % IDLE_FRAMES;
            frames = IDLE_FRAMES;
            state.texture = PORTAL_IDLE;
        }
        frame = Math.min(frame, frames - 1);
        state.v0 = frame / (float) frames;
        state.v1 = (frame + 1) / (float) frames;
        float since = state.ageInTicks - entity.getLastPass();
        if(since >= 0 && since < 6) {
            state.pulse = 1 + 0.1f * Mth.sin(Mth.PI * since / 6f);
        } else {
            state.pulse = 1;
        }
    }

    @Override
    public void submit(PortalRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {

        super.submit(state, poseStack, submitNodeCollector, camera);
        poseStack.pushPose();
        poseStack.mulPose(state.facing.getRotation());
        poseStack.mulPose(Axis.YP.rotationDegrees(90f * state.quarterTurns));
        poseStack.scale(state.pulse, 1, state.pulse);
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(state.texture), (pose, vertexConsumer) -> {
            vertexConsumer.addVertex(pose, -1f, 0f, -1.5f).setColor(0xFFFFFFFF).setUv(0, state.v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose, 0, 1, 0);
            vertexConsumer.addVertex(pose, -1f, 0f, 1.5f).setColor(0xFFFFFFFF).setUv(0, state.v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose, 0, 1, 0);
            vertexConsumer.addVertex(pose, 1f, 0f, 1.5f).setColor(0xFFFFFFFF).setUv(1, state.v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose, 0, 1, 0);
            vertexConsumer.addVertex(pose, 1f, 0f, -1.5f).setColor(0xFFFFFFFF).setUv(1, state.v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose, 0, 1, 0);

        });
        poseStack.popPose();
    }
}
