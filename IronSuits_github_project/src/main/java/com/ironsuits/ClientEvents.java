package com.ironsuits;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public class ClientEvents {

    public static final KeyMapping REPULSOR = new KeyMapping("key.ironmod.repulsor",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.ironmod");
    public static final KeyMapping SPECIAL = new KeyMapping("key.ironmod.special",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.ironmod");

    @Mod.EventBusSubscriber(modid = IronMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent e) {
            e.register(REPULSOR);
            e.register(SPECIAL);
        }
    }

    @Mod.EventBusSubscriber(modid = IronMod.MODID, value = Dist.CLIENT)
    public static class ForgeBus {
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent e) {
            if (e.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer p = mc.player;
            if (p == null || mc.isPaused()) return;

            while (REPULSOR.consumeClick()) Network.CH.sendToServer(new Network.AbilityPacket(0));
            while (SPECIAL.consumeClick()) Network.CH.sendToServer(new Network.AbilityPacket(1));

            Suit s = Suit.worn(p);
            if (s == null || p.getAbilities().flying || p.isInWater()) return;

            Vec3 m = p.getDeltaMovement();
            boolean thrust = false;

            if (mc.options.keyJump.isDown()) {
                // взлёт / набор высоты
                double up = Math.min(m.y + 0.12 * s.flightSpeed, 0.55 * s.flightSpeed);
                p.setDeltaMovement(m.x, up, m.z);
                thrust = true;
            } else if (!p.onGround() && mc.options.keyShift.isDown()) {
                // зависание
                p.setDeltaMovement(m.x * 0.8, 0, m.z * 0.8);
                thrust = true;
            }

            // ускорение вперёд: Ctrl + W в воздухе
            if (!p.onGround() && mc.options.keySprint.isDown() && mc.options.keyUp.isDown()) {
                Vec3 look = p.getLookAngle().scale(0.35 * s.flightSpeed);
                p.setDeltaMovement(p.getDeltaMovement().scale(0.6).add(look));
                thrust = true;
            }

            if (thrust) {
                p.fallDistance = 0;
                for (int i = 0; i < 2; i++) {
                    p.level().addParticle(ParticleTypes.FLAME,
                            p.getX() + (p.getRandom().nextDouble() - 0.5) * 0.4, p.getY() + 0.1,
                            p.getZ() + (p.getRandom().nextDouble() - 0.5) * 0.4, 0, -0.15, 0);
                }
                p.level().addParticle(ParticleTypes.SMOKE, p.getX(), p.getY(), p.getZ(), 0, -0.05, 0);
            }
        }
    }
}
