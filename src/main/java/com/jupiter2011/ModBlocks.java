package com.jupiter2011;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, JupiterMod.MODID);

    private static BlockBehaviour.Properties p() {
        return BlockBehaviour.Properties.of().strength(2.0f).noOcclusion();
    }

    public static final RegistryObject<Block> SOLAR_PANEL = BLOCKS.register("solar_panel",
            () -> new ShapedBlock(p(), Block.box(0, 0, 0, 16, 4, 16)));
    public static final RegistryObject<Block> CABLE = BLOCKS.register("cable",
            () -> new ShapedBlock(p(), Block.box(6, 6, 6, 10, 10, 10)));
    public static final RegistryObject<Block> TEMP_REGULATOR = BLOCKS.register("temperature_regulator",
            () -> new Block(p()));
    public static final RegistryObject<Block> OXYGEN_COLLECTOR = BLOCKS.register("oxygen_collector",
            () -> new OxygenCollectorBlock(p()));
}
