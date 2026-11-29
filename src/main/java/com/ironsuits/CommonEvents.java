package com.ironsuits;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = IronMod.MODID)
public class CommonEvents {

    @SubscribeEvent
    public static void onFall(LivingFallEvent e) {
        if (Suit.worn(e.getEntity()) != null) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.side != LogicalSide.SERVER) return;
        Player p = e.player;
        if (p.tickCount % 20 != 0) return;
        Suit s = Suit.worn(p);
        if (s == null) return;

        add(p, MobEffects.FIRE_RESISTANCE, 100, 0);
        add(p, MobEffects.WATER_BREATHING, 100, 0);
        add(p, MobEffects.NIGHT_VISION, 300, 0);
        switch (s) {
            case MARK3 -> {
                add(p, MobEffects.DAMAGE_RESISTANCE, 100, 0);
                add(p, MobEffects.MOVEMENT_SPEED, 100, 0);
            }
            case MARK85 -> {
                add(p, MobEffects.DAMAGE_RESISTANCE, 100, 1);
                add(p, MobEffects.DAMAGE_BOOST, 100, 1);
                add(p, MobEffects.REGENERATION, 100, 0);
                add(p, MobEffects.MOVEMENT_SPEED, 100, 1);
            }
            case WARMACHINE -> {
                add(p, MobEffects.DAMAGE_RESISTANCE, 100, 1);
                add(p, MobEffects.DAMAGE_BOOST, 100, 0);
            }
            case STEALTH -> {
                add(p, MobEffects.MOVEMENT_SPEED, 100, 1);
                add(p, MobEffects.JUMP, 100, 1);
            }
            case ARCTIC -> {
                add(p, MobEffects.DAMAGE_RESISTANCE, 100, 1);
                add(p, MobEffects.MOVEMENT_SPEED, 100, 0);
            }
            case INFERNO -> {
                add(p, MobEffects.DAMAGE_BOOST, 100, 1);
                add(p, MobEffects.DAMAGE_RESISTANCE, 100, 0);
            }
        }
    }

    private static void add(Player p, MobEffect eff, int dur, int amp) {
        p.addEffect(new MobEffectInstance(eff, dur, amp, true, false, true));
    }
}
