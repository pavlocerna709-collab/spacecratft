package com.jupiter2011;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.registries.DeferredRegister;

public class ModChunkGens {
    public static final DeferredRegister<Codec<? extends ChunkGenerator>> GENS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, JupiterMod.MODID);

    static {
        GENS.register("moon", () -> MoonGenerator.CODEC);
    }
}
