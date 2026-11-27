package com.jupiter2011;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** ПКМ баллоном: заправляет его, исходя из количества травы, листвы и спелой пшеницы рядом. */
public class OxygenCollectorBlock extends Block {
    public OxygenCollectorBlock(Properties props) { super(props); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof OxygenTankItem)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            int plants = countPlants(level, pos);
            int heal = Math.min(plants * 5, held.getDamageValue());
            held.setDamageValue(held.getDamageValue() - heal);
            player.getCooldowns().addCooldown(held.getItem(), 20);
            player.displayClientMessage(Component.literal(
                    "Растений рядом: " + plants + " — добавлено кислорода: " + heal), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static int countPlants(Level level, BlockPos center) {
        int n = 0;
        for (BlockPos b : BlockPos.betweenClosed(center.offset(-6, -3, -6), center.offset(6, 6, 6))) {
            BlockState s = level.getBlockState(b);
            if (s.is(BlockTags.LEAVES) || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.GRASS)
                    || s.is(Blocks.TALL_GRASS)
                    || (s.getBlock() instanceof CropBlock crop && crop.isMaxAge(s))) {
                n++;
            }
        }
        return Math.min(n, 200);
    }
}
