package dev.pvpvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class ParticleUtil {
    private ParticleUtil() {}

    /** scale10 = Größe * 10 (nur für Staub relevant). */
    public static void spawn(VisualsConfig.ParticleChoice choice, int rgb, int scale10,
                             double x, double y, double z, double vx, double vy, double vz) {
        ClientWorld w = MinecraftClient.getInstance().world;
        if (w == null) return;
        ParticleEffect effect;
        if (choice == VisualsConfig.ParticleChoice.DUST) {
            effect = new DustParticleEffect(rgb & 0xFFFFFF, Math.max(0.1f, scale10 / 10f));
        } else {
            ParticleType<?> type = Registries.PARTICLE_TYPE.get(Identifier.ofVanilla(choice.id));
            if (type instanceof SimpleParticleType simple) effect = simple; else return;
        }
        w.addParticleClient(effect, x, y, z, vx, vy, vz);
    }
}
