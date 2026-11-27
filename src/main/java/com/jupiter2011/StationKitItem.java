package com.jupiter2011;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Набор космической станции: ПКМ по блоку на орбите — строит станцию с воздухом. */
public class StationKitItem extends Item {
    public StationKitItem(Properties props) { super(props); }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!(ctx.getLevel() instanceof ServerLevel sl)) return InteractionResult.SUCCESS;
        Planet pl = Planet.of(sl.dimension());
        if (pl == null || !pl.isOrbit) {
            if (ctx.getPlayer() != null)
                ctx.getPlayer().displayClientMessage(Component.literal("Станцию можно ставить только на орбите"), true);
            return InteractionResult.FAIL;
        }
        SpaceUtil.buildStation(sl, ctx.getClickedPos());
        StationData.get(sl).add(ctx.getClickedPos());
        if (ctx.getPlayer() != null && !ctx.getPlayer().getAbilities().instabuild) ctx.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
}
