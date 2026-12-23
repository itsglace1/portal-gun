package com.glace.portalgun.network;

import com.glace.portalgun.PortalGun;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SetModePayload(int mode) implements CustomPacketPayload {

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static final CustomPacketPayload.Type<SetModePayload> TYPE = new CustomPacketPayload.Type<>(PortalGun.id("set_mode"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SetModePayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, SetModePayload::mode, SetModePayload::new);


}
