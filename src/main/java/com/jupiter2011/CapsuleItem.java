package com.jupiter2011;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Капсула: Shift+ПКМ — выбрать пункт назначения, ПКМ — лететь. */
public class CapsuleItem extends Item {
    public static final String[] NAMES = {"Земля", "Луна", "Марс", "Венера", "Юпитер", "Орбита Земли", "Орбита Луны", "Орбита Марса", "Орбита Венеры"};

    public CapsuleItem(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);

        CompoundTag tag = stack.getOrCreateTag();
        int d = tag.getInt("dest");
        if (player.isShiftKeyDown()) {
            d = (d + 1) % NAMES.length;
            tag.putInt("dest", d);
            player.displayClientMessage(Component.literal("Пункт назначения: " + NAMES[d]), true);
            return InteractionResultHolder.success(stack);
        }
        SpaceUtil.travel((ServerPlayer) player, d);
        player.getCooldowns().addCooldown(this, 100);
        return InteractionResultHolder.success(stack);
    }
}
