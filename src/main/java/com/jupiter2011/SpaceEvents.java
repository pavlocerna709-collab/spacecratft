package com.jupiter2011;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = JupiterMod.MODID)
public class SpaceEvents {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.level().isClientSide) return;
        Player p = e.player;
        if (p.tickCount % 20 != 0 || p.isCreative() || p.isSpectator()) return;

        Planet planet = Planet.of(p.level().dimension());
        if (planet == null) return;

        // Кислород: маска на голове + трубка и баллон в инвентаре
        boolean safe = p.level() instanceof ServerLevel sl && planet.isOrbit
                && StationData.get(sl).inside(p.blockPosition());
        if (planet.needsOxygen && !safe) {
            boolean mask = p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.OXYGEN_MASK.get());
            boolean tube = false;
            ItemStack tank = ItemStack.EMPTY;
            for (ItemStack s : p.getInventory().items) {
                if (s.is(ModItems.OXYGEN_TUBE.get())) tube = true;
                if (tank.isEmpty() && s.getItem() instanceof OxygenTankItem
                        && s.getDamageValue() < s.getMaxDamage() - 1) tank = s;
            }
            if (mask && tube && !tank.isEmpty()) {
                tank.setDamageValue(tank.getDamageValue() + 1);
            } else {
                p.hurt(p.damageSources().drown(), 2.0f);
                p.displayClientMessage(Component.literal(
                        "Нет кислорода! Нужны: маска, трубка и заправленный баллон"), true);
            }
        }

        // Жара: нагрудник-теплозащита нужного уровня или работающий регулятор рядом
        if (planet.heatTier > 0) {
            ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
            int tier = chest.getItem() instanceof HeatShieldItem h ? h.tier : 0;
            if (tier < planet.heatTier && !nearRegulator(p)) {
                p.hurt(p.damageSources().onFire(), 2.0f);
                p.displayClientMessage(Component.literal(
                        "Слишком жарко! Нужна теплозащита " + planet.heatTier + " уровня"), true);
            }
        }

        // Низкая гравитация
        if (planet.jumpAmp > 0) {
            p.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, planet.jumpAmp, false, false, false));
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent e) {
        Planet planet = Planet.of(e.getEntity().level().dimension());
        if (planet != null && planet.jumpAmp > 0) e.setDistance(e.getDistance() * 0.3f);
    }

    /** Орда ключей на орбите Юпитера: подкрепление каждые 5 секунд. */
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.level.isClientSide) return;
        if (!e.level.dimension().equals(Planet.JUPITER.key)) return;
        ServerLevel lvl = (ServerLevel) e.level;
        if (lvl.getGameTime() % 100 != 0 || lvl.players().isEmpty()) return;
        int keys = lvl.getEntities(EntityTypeTest.forClass(KeyEntity.class), k -> true).size();
        int cap = 30 + 20 * lvl.players().size();
        if (keys < cap) SpaceUtil.spawnKeys(lvl, 6);
    }

    private static boolean nearRegulator(Player p) {
        var level = p.level();
        BlockPos c = p.blockPosition();
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-8, -4, -8), c.offset(8, 4, 8))) {
            if (level.getBlockState(b).is(ModBlocks.TEMP_REGULATOR.get()) && Power.powered(level, b.immutable())) {
                return true;
            }
        }
        return false;
    }
}
