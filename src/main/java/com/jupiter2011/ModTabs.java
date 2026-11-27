package com.jupiter2011;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, JupiterMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("Jupiter 2011"))
                    .icon(() -> new ItemStack(ModItems.CAPSULE.get()))
                    .displayItems((params, out) ->
                            ModItems.ITEMS.getEntries().forEach(i -> out.accept(i.get())))
                    .build());
}
