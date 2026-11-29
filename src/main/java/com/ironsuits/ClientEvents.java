package com.ironsuits;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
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

        @SubscribeEvent
        public static void overlays(RegisterGuiOverlaysEvent e) {
            e.registerAboveAll("suit_hud", (gui, g, pt, sw, sh) -> {
                Minecraft mc = Minecraft.getInstance();
                LocalPlayer p = mc.player;
                if (p == null || mc.options.hideGui) return;
                Suit s = Suit.worn(p);
                if (s == null) return;

                Font f = mc.font;
                int x = 8, y = 8, w = 132, h = 60;
                g.fill(x, y, x + w, y + h, 0x99000000);
                g.fill(x, y, x + 2, y + h, s.hud);

                String title = Component.translatable("suit.ironmod." + s.id).getString() + "  ONLINE";
                g.drawString(f, title, x + 7, y + 4, s.hud, false);

                float readyR = 1f - p.getCooldowns().getCooldownPercent(p.getItemBySlot(EquipmentSlot.HEAD).getItem(), pt);
                float readyG = 1f - p.getCooldowns().getCooldownPercent(p.getItemBySlot(EquipmentSlot.CHEST).getItem(), pt);

                g.drawString(f, "[R] " + Component.translatable("ability.ironmod." + s.id + ".r").getString(),
                        x + 7, y + 16, 0xFFFFFFFF, false);
                bar(g, x + 7, y + 26, w - 14, readyR, s.hud);
                g.drawString(f, "[G] " + Component.translatable("ability.ironmod." + s.id + ".g").getString(),
                        x + 7, y + 32, 0xFFFFFFFF, false);
                bar(g, x + 7, y + 42, w - 14, readyG, s.hud);

                String info = "ALT " + (int) p.getY() + "   SPD " + (int) (p.getDeltaMovement().length() * 20) + " m/s";
                g.drawString(f, info, x + 7, y + 48, 0xFFAAAAAA, false);
            });
        }

        private static void bar(GuiGraphics g, int x, int y, int w, float v, int col) {
            g.fill(x, y, x + w, y + 4, 0xFF222222);
            g.fill(x, y, x + (int) (w * v), y + 4, col);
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
                double up = Math.min(m.y + 0.12 * s.flightSpeed, 0.55 * s.flightSpeed);
                p.setDeltaMovement(m.x, up, m.z);
                thrust = true;
            } else if (!p.onGround() && mc.options.keyShift.isDown()) {
                p.setDeltaMovement(m.x * 0.8, 0, m.z * 0.8);
                thrust = true;
            }

            if (!p.onGround() && mc.options.keySprint.isDown() && mc.options.keyUp.isDown()) {
                Vec3 look = p.getLookAngle().scale(0.35 * s.flightSpeed);
                p.setDeltaMovement(p.getDeltaMovement().scale(0.6).add(look));
                thrust = true;
            }

            if (thrust) {
                p.fallDistance = 0;
                ParticleOptions part = switch (s) {
                    case STEALTH -> ParticleTypes.SOUL_FIRE_FLAME;
                    case ARCTIC -> ParticleTypes.SNOWFLAKE;
                    default -> ParticleTypes.FLAME;
                };
                for (int i = 0; i < 2; i++) {
                    p.level().addParticle(part,
                            p.getX() + (p.getRandom().nextDouble() - 0.5) * 0.4, p.getY() + 0.1,
                            p.getZ() + (p.getRandom().nextDouble() - 0.5) * 0.4, 0, -0.15, 0);
                }
                p.level().addParticle(ParticleTypes.SMOKE, p.getX(), p.getY(), p.getZ(), 0, -0.05, 0);
            }
        }
    }
}
