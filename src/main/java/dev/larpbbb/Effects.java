package dev.larpbbb;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Local-only particles around your own player. Nothing is sent to the server. */
final class Effects {
    static void spawn(MinecraftClient mc, Config c, int tick) {
        var p = mc.player;
        var w = mc.world;
        if (p == null || w == null || p.isInvisible() || p.isSpectator()) return;
        if (!c.firstPerson && mc.options.getPerspective().isFirstPerson()) return;
        Config.Look look = c.look;
        var dust = new DustParticleEffect(look.colour, 0.7f);
        double yaw = Math.toRadians(p.bodyYaw);
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);
        double rx = -fz, rz = fx;
        double x = p.getX(), y = p.getY(), z = p.getZ();

        if (look.wings) {
            double flap = Math.sin(tick * 0.15) * 0.25;
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 0; i < 12; i++) {
                    double t = i / 11.0;
                    double out = side * (0.2 + t * 1.2);
                    double back = 0.3 + t * (0.3 + flap);
                    double px = x + rx * out - fx * back, pz = z + rz * out - fz * back;
                    double top = y + 1.3 + Math.sin(t * Math.PI * 0.7) * 0.7;
                    double bottom = y + 0.8 + t * 0.7 - Math.abs(Math.sin(t * Math.PI * 3)) * 0.25;
                    w.addParticleClient(dust, px, top, pz, 0, 0, 0);
                    w.addParticleClient(dust, px, bottom, pz, 0, 0, 0);
                }
            }
        }
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8 + tick * 0.05;
            if (look.aura) w.addParticleClient(dust, x + Math.cos(a) * 0.9, y + 0.1, z + Math.sin(a) * 0.9, 0, 0, 0);
            if (look.halo) w.addParticleClient(dust, x + Math.cos(a) * 0.35, y + p.getHeight() + 0.3, z + Math.sin(a) * 0.35, 0, 0, 0);
        }
        if (look.sparks) {
            var r = p.getRandom();
            w.addParticleClient(ParticleTypes.END_ROD, x + r.nextDouble() * 2 - 1, y + r.nextDouble() * 2,
                    z + r.nextDouble() * 2 - 1, 0, 0.01, 0);
        }
    }
}
