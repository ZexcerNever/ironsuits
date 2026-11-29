package com.ironsuits;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;

public final class Abilities {
    private static final DustParticleOptions BLUE = new DustParticleOptions(new Vector3f(0.35f, 0.9f, 1f), 1.3f);

    public static void use(ServerPlayer p, int id) {
        Suit s = Suit.worn(p);
        if (s == null) return;

        if (id == 0) { // репульсор
            Item cd = p.getItemBySlot(EquipmentSlot.HEAD).getItem();
            if (p.getCooldowns().isOnCooldown(cd)) return;
            p.getCooldowns().addCooldown(cd, s.repCd);
            beam(p, s.repRange, s.repDmg, false, 0f, false, SoundEvents.FIRECHARGE_USE);
        } else if (id == 1) { // спец
            Item cd = p.getItemBySlot(EquipmentSlot.CHEST).getItem();
            if (p.getCooldowns().isOnCooldown(cd)) return;
            p.getCooldowns().addCooldown(cd, s.specCd);
            switch (s) {
                case MARK3 -> beam(p, 80, 24f, true, 2.0f, true, SoundEvents.WARDEN_SONIC_BOOM); // уни-луч
                case MARK85 -> shockwave(p);
                case WARMACHINE -> missiles(p);
            }
        }
    }

    private static void beam(ServerPlayer p, double range, float dmg, boolean pierce,
                             float explosion, boolean fire, SoundEvent sound) {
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
            lv.sendParticles(BLUE, pos.x, pos.y, pos.z, 2, 0.03, 0.03, 0.03, 0);
            if (((int) (d * 2)) % 4 == 0)
                lv.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 1, 0.1, 0.1, 0.1, 0.02);
            for (LivingEntity e : lv.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(0.7),
                    x -> x != p && x.isAlive())) {
                if (hit.add(e)) {
                    e.hurt(lv.damageSources().playerAttack(p), dmg);
                    if (fire) e.setSecondsOnFire(5);
                    end = pos;
                    if (!pierce) stop = true;
                }
            }
        }

        lv.sendParticles(ParticleTypes.FLASH, end.x, end.y, end.z, 1, 0, 0, 0, 0);
        if (explosion > 0) lv.explode(p, end.x, end.y, end.z, explosion, Level.ExplosionInteraction.MOB);
        lv.playSound(null, p.getX(), p.getY(), p.getZ(), sound, SoundSource.PLAYERS, 1.2f, 1.4f);
    }

    private static void shockwave(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        lv.sendParticles(ParticleTypes.EXPLOSION_EMITTER, p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
        lv.sendParticles(ParticleTypes.SONIC_BOOM, p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
        lv.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.5f, 0.8f);
        for (LivingEntity e : lv.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(9),
                x -> x != p && x.isAlive())) {
            Vec3 d = e.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            e.hurt(lv.damageSources().playerAttack(p), 14f);
            e.push(d.x * 2.2, 0.7, d.z * 2.2);
            e.hurtMarked = true;
        }
    }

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
}
