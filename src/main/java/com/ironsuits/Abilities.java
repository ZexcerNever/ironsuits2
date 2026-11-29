package com.ironsuits;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public final class Abilities {

    public static void use(ServerPlayer p, int id) {
        Suit s = Suit.worn(p);
        if (s == null) return;

        if (id == 0) {
            Item cd = p.getItemBySlot(EquipmentSlot.HEAD).getItem();
            if (p.getCooldowns().isOnCooldown(cd)) return;
            p.getCooldowns().addCooldown(cd, s.repCd);
            primary(p, s);
        } else if (id == 1) {
            Item cd = p.getItemBySlot(EquipmentSlot.CHEST).getItem();
            if (p.getCooldowns().isOnCooldown(cd)) return;
            p.getCooldowns().addCooldown(cd, s.specCd);
            special(p, s);
        }
    }

    // ---------- R: основное оружие ----------
    private static void primary(ServerPlayer p, Suit s) {
        switch (s) {
            case MARK3 -> beam(p, s, s.repRange, s.repDmg, false, 0f, false, SoundEvents.FIRECHARGE_USE, null);
            case MARK85 -> beam(p, s, s.repRange, s.repDmg, true, 0f, false, SoundEvents.FIRECHARGE_USE, null);
            case WARMACHINE -> beam(p, s, s.repRange, s.repDmg, false, 1.3f, false, SoundEvents.BLAZE_SHOOT, null);
            case STEALTH -> beam(p, s, s.repRange, s.repDmg, true, 0f, false, null, null);
            case ARCTIC -> beam(p, s, s.repRange, s.repDmg, false, 0f, false, SoundEvents.AMETHYST_BLOCK_CHIME, e -> {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                e.setTicksFrozen(200);
            });
            case INFERNO -> beam(p, s, s.repRange, s.repDmg, false, 0f, true, SoundEvents.BLAZE_SHOOT, null);
        }
    }

    // ---------- G: спец-способность ----------
    private static void special(ServerPlayer p, Suit s) {
        ServerLevel lv = p.serverLevel();
        switch (s) {
            case MARK3 -> beam(p, s, 80, 24f, true, 2.0f, true, SoundEvents.WARDEN_SONIC_BOOM, null);
            case MARK85 -> {
                lv.sendParticles(ParticleTypes.EXPLOSION_EMITTER, p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
                nova(p, 9, 14f, 2.2, null, ParticleTypes.CLOUD, SoundEvents.GENERIC_EXPLODE);
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 2));
            }
            case WARMACHINE -> missiles(p);
            case STEALTH -> cloak(p);
            case ARCTIC -> nova(p, 10, 8f, 0.8, e -> {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
                e.setTicksFrozen(400);
            }, ParticleTypes.SNOWFLAKE, SoundEvents.GLASS_BREAK);
            case INFERNO -> {
                lv.sendParticles(ParticleTypes.LAVA, p.getX(), p.getY() + 1, p.getZ(), 40, 2, 0.5, 2, 0.1);
                nova(p, 8, 10f, 1.2, e -> e.setSecondsOnFire(8), ParticleTypes.FLAME, SoundEvents.BLAZE_SHOOT);
            }
        }
    }

    // ---------- луч ----------
    private static void beam(ServerPlayer p, Suit s, double range, float dmg, boolean pierce,
                             float explosion, boolean fire, SoundEvent sound, Consumer<LivingEntity> onHit) {
        ServerLevel lv = p.serverLevel();
        Vec3 eye = p.getEyePosition();
        Vec3 dir = p.getLookAngle();
        BlockHitResult r = lv.clip(new ClipContext(eye, eye.add(dir.scale(range)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        double max = r.getType() == HitResult.Type.MISS ? range : r.getLocation().distanceTo(eye);

        Set<LivingEntity> hit = new HashSet<>();
        Vec3 end = eye.add(dir.scale(max));
        boolean stop = false;

        for (double d = 0.8; d <= max && !stop; d += 0.5) {
            Vec3 pos = eye.add(dir.scale(d));
            lv.sendParticles(s.dust(), pos.x, pos.y, pos.z, 2, 0.03, 0.03, 0.03, 0);
            if (((int) (d * 2)) % 4 == 0)
                lv.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 1, 0.1, 0.1, 0.1, 0.02);
            for (LivingEntity e : lv.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(0.7),
                    x -> x != p && x.isAlive())) {
                if (hit.add(e)) {
                    e.hurt(lv.damageSources().playerAttack(p), dmg);
                    if (fire) e.setSecondsOnFire(5);
                    if (onHit != null) onHit.accept(e);
                    end = pos;
                    if (!pierce) stop = true;
                }
            }
        }

        lv.sendParticles(ParticleTypes.FLASH, end.x, end.y, end.z, 1, 0, 0, 0, 0);
        if (explosion > 0) lv.explode(p, end.x, end.y, end.z, explosion, Level.ExplosionInteraction.MOB);
        if (sound != null)
            lv.playSound(null, p.getX(), p.getY(), p.getZ(), sound, SoundSource.PLAYERS, 1.2f, 1.4f);
    }

    // ---------- круговая волна ----------
    private static void nova(ServerPlayer p, double radius, float dmg, double kb,
                             Consumer<LivingEntity> onHit, ParticleOptions part, SoundEvent snd) {
        ServerLevel lv = p.serverLevel();
        for (int i = 0; i < 60; i++) {
            double a = i * Math.PI * 2 / 60;
            for (int k = 1; k <= 3; k++) {
                double r = radius * k / 3.0;
                lv.sendParticles(part, p.getX() + Math.cos(a) * r, p.getY() + 0.4, p.getZ() + Math.sin(a) * r,
                        1, 0.05, 0.05, 0.05, 0.02);
            }
        }
        lv.playSound(null, p.getX(), p.getY(), p.getZ(), snd, SoundSource.PLAYERS, 1.5f, 0.8f);
        for (LivingEntity e : lv.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(radius),
                x -> x != p && x.isAlive())) {
            Vec3 d = e.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            e.hurt(lv.damageSources().playerAttack(p), dmg);
            e.push(d.x * kb, 0.5, d.z * kb);
            e.hurtMarked = true;
            if (onHit != null) onHit.accept(e);
        }
    }

    // ---------- ракеты ----------
    private static void missiles(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 look = p.getLookAngle();
        for (int i = 0; i < 5; i++) {
            Vec3 d = look.add((p.getRandom().nextDouble() - 0.5) * 0.18,
                              (p.getRandom().nextDouble() - 0.5) * 0.18,
                              (p.getRandom().nextDouble() - 0.5) * 0.18).normalize();
            LargeFireball f = new LargeFireball(lv, p, d.x, d.y, d.z, 2);
            f.setPos(p.getX() + d.x * 1.5, p.getEyeY() - 0.3, p.getZ() + d.z * 1.5);
            f.setDeltaMovement(d.scale(1.2));
            lv.addFreshEntity(f);
        }
        lv.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 2f, 0.7f);
    }

    // ---------- невидимость ----------
    private static void cloak(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 200, 0, true, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 2, true, false, true));
        for (Mob m : lv.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(32), x -> x.getTarget() == p)) {
            m.setTarget(null);
        }
        lv.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 30, 0.5, 0.8, 0.5, 0.02);
        lv.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1f, 0.6f);
    }
}
