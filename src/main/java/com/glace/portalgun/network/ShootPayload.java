package com.glace.portalgun.network;

import com.glace.portalgun.PortalGun;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ShootPayload() implements CustomPacketPayload {
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static final CustomPacketPayload.Type<ShootPayload> TYPE = new CustomPacketPayload.Type<>(PortalGun.id("shoot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShootPayload> STREAM_CODEC = StreamCodec.unit(new ShootPayload());
}
