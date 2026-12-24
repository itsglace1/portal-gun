package com.glace.portalgun.client.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

public class PortalRenderState extends EntityRenderState {
    Direction facing;
    int quarterTurns;
    Identifier texture;
    float v0;
    float v1;
    float pulse;
}
