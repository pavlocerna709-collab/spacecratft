package com.jupiter2011;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PistolItem extends Item {
    public PistolItem(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        boolean creative = player.getAbilities().instabuild;
        ItemStack ammo = ItemStack.EMPTY;
        for (ItemStack s : player.getInventory().items) {
            if (s.is(ModItems.BULLET.get())) { ammo = s; break; }
        }
        if (ammo.isEmpty() && !creative) return InteractionResultHolder.fail(gun);

        if (!level.isClientSide) {
            Arrow a = new Arrow(level, player);
            a.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, 5.0f, 0.4f);
            a.setBaseDamage(2.0);
            a.pickup = AbstractArrow.Pickup.DISALLOWED;
            level.addFreshEntity(a);
            level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST,
                    SoundSource.PLAYERS, 1.0f, 1.6f);
            if (!creative) {
                ammo.shrink(1);
                gun.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
        }
        player.getCooldowns().addCooldown(this, 8);
        return InteractionResultHolder.sidedSuccess(gun, level.isClientSide);
    }
}
