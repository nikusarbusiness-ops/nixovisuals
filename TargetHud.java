package dev.pvpvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;

public final class TargetHud {
    private TargetHud() {}

    private static LivingEntity shown;
    private static float displayed;

    private static LivingEntity pick(MinecraftClient mc, VisualsConfig c) {
        long now = System.currentTimeMillis();
        LivingEntity t = HitEffects.lastTarget;
        if (t != null && now - HitEffects.lastTargetTime < c.targetHudSeconds * 1000L
                && t.isAlive() && !t.isRemoved() && mc.player.distanceTo(t) < 64) return t;
        if (c.targetHudCrosshair && mc.targetedEntity instanceof LivingEntity le) return le;
        return null;
    }

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        VisualsConfig c = VisualsConfig.INSTANCE;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!c.masterEnabled || !c.targetHudEnabled || mc.player == null || mc.options.hudHidden) return;

        LivingEntity t = pick(mc, c);
        if (t == null) { shown = null; return; }
        if (t != shown) { shown = t; displayed = t.getHealth(); }

        float max = Math.max(1f, t.getMaxHealth());
        float hp = Math.max(0f, t.getHealth());
        displayed += (hp - displayed) * 0.15f;
        float pct = Math.max(0f, Math.min(1f, displayed / max));

        int w = 124, h = 38;
        int x = ctx.getScaledWindowWidth() / 2 + c.targetHudOffsetX;
        int y = ctx.getScaledWindowHeight() / 2 + c.targetHudOffsetY;
        int bgA = Math.max(0, Math.min(255, c.targetHudBgAlpha * 255 / 100));

        int barRgb = c.targetHudBarColor;
        if (c.targetHudDynamicColor) {
            int r = (int) (255 * (1f - pct)), g = (int) (255 * pct);
            barRgb = (Math.min(255, r * 2) << 16) | (Math.min(255, g * 2) << 8) | 0x30;
        }

        ctx.fill(x, y, x + w, y + h, (bgA << 24) | (c.targetHudBgColor & 0xFFFFFF));
        ctx.fill(x, y, x + 2, y + h, 0xFF000000 | (c.targetHudBarColor & 0xFFFFFF)); // Akzentstreifen

        String name = t.getName().getString();
        if (name.length() > 16) name = name.substring(0, 16);
        ctx.drawText(mc.textRenderer, name, x + 7, y + 5, 0xFFFFFFFF, true);

        if (c.targetHudDistance) {
            String d = String.format("%.1fm", mc.player.distanceTo(t));
            ctx.drawText(mc.textRenderer, d, x + w - 6 - mc.textRenderer.getWidth(d), y + 5, 0xFFB0B0B0, true);
        }

        int bx = x + 7, by = y + 18, bw = w - 14;
        ctx.fill(bx, by, bx + bw, by + 6, 0xAA000000);
        ctx.fill(bx, by, bx + Math.round(bw * pct), by + 6, 0xFF000000 | barRgb);

        String txt = String.format("%.1f / %.1f", hp, max);
        float abs = t.getAbsorptionAmount();
        if (abs > 0) txt += String.format("  +%.1f", abs);
        ctx.drawText(mc.textRenderer, txt, x + 7, y + 27, 0xFFE0E0E0, false);
    }
}
