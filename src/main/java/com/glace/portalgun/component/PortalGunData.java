package com.glace.portalgun.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Collections;
import java.util.List;

public record PortalGunData(int mode, List<SavedLocation> locations, int selectedSlot, ResourceKey<Level> manualDimension, BlockPos manualPos) {
    public static final Codec<PortalGunData> CODEC = RecordCodecBuilder.create(portalGunDataInstance -> portalGunDataInstance.group(
            Codec.INT.fieldOf("mode").forGetter(PortalGunData::mode),
            SavedLocation.CODEC.listOf().fieldOf("locations").forGetter(PortalGunData::locations),
            Codec.INT.fieldOf("selectedSlot").forGetter(PortalGunData::selectedSlot),
            ResourceKey.codec(Registries.DIMENSION).fieldOf("manualDimension").forGetter(PortalGunData::manualDimension),
            BlockPos.CODEC.fieldOf("manualPos").forGetter(PortalGunData::manualPos)
    ).apply(portalGunDataInstance, PortalGunData::new));

    public static final StreamCodec<ByteBuf, PortalGunData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PortalGunData::mode,
            SavedLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), PortalGunData::locations,
            ByteBufCodecs.VAR_INT, PortalGunData::selectedSlot,
            ResourceKey.streamCodec(Registries.DIMENSION), PortalGunData::manualDimension,
            BlockPos.STREAM_CODEC, PortalGunData::manualPos,
            PortalGunData::new
    );

    public static final PortalGunData DEFAULT = new PortalGunData(1, Collections.nCopies(8, SavedLocation.EMPTY), 0, Level.OVERWORLD, BlockPos.ZERO);


    public PortalGunData withMode(int mode) {
        return new PortalGunData(mode, this.locations(), selectedSlot, manualDimension, manualPos);
    }
}
