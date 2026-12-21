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

public record SavedLocation(String name, ResourceKey<Level> dimension, BlockPos pos) {
    public static final Codec<SavedLocation> CODEC = RecordCodecBuilder.create(savedLocationInstance -> savedLocationInstance.group(
            Codec.STRING.fieldOf("name").forGetter(SavedLocation::name),
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(SavedLocation::dimension),
            BlockPos.CODEC.fieldOf("pos").forGetter(SavedLocation::pos)
    ).apply(savedLocationInstance, SavedLocation::new));

    public static final StreamCodec<ByteBuf, SavedLocation> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, SavedLocation::name,
            ResourceKey.streamCodec(Registries.DIMENSION), SavedLocation::dimension,
            BlockPos.STREAM_CODEC, SavedLocation::pos,
            SavedLocation::new
    );

    public static final SavedLocation EMPTY = new SavedLocation("", Level.OVERWORLD, BlockPos.ZERO);

    public boolean isEmpty() {
        return name.isEmpty();
    }
}
