package uz.fazik.soft;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FazikHudOverlay {
    public static void register() {
        HudRenderCallback.EVENT.register(FazikHudOverlay::onRender);
    }

    private static void onRender(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        TextRenderer tr = mc.textRenderer;
        int width = mc.getWindow().getScaledWidth();
        int height = mc.getWindow().getScaledHeight();
        int bg = 0xDE141219;
        int border = 0x22FFFFFF;
        int accent = FazikConfig.accentColor;

        // 1. TOP CENTER: FAZIK_SOFT Watermark + Music HUD (NO STAFFS!)
        if (FazikConfig.isEnabled("fazik_watermark")) {
            int ping = 0;
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            double dx = mc.player.getX() - mc.player.prevX;
            double dz = mc.player.getZ() - mc.player.prevZ;
            double bps = Math.sqrt(dx * dx + dz * dz) * 20.0;
            String info = "FAZIK_SOFT  |  " + mc.getCurrentFps() + " Fps  |  " + ping + " MS";
            if (FazikConfig.isEnabled("speedometer")) {
                info += String.format("  |  %.1f BPS", bps);
            }
            int tw = tr.getWidth(info);
            int boxW = tw + 28;
            int bx = (width - boxW) / 2;
            FazikUiDraw.drawRoundedCard(context, bx, 6, boxW, 18, 4, bg, border);
            FazikUiDraw.drawRoundedRect(context, bx + 5, 9, 12, 12, 3, accent);
            context.drawTextWithShadow(tr, "F", bx + 9, 11, 0xFFFFFFFF);
            context.drawTextWithShadow(tr, info, bx + 21, 11, 0xFFF4F4F5);
        }

        if (FazikConfig.isEnabled("music_hud")) {
            String music = "Musiqa ijro etilmayapti";
            int mw = tr.getWidth(music) + 18;
            int mx = (width - mw) / 2;
            FazikUiDraw.drawRoundedCard(context, mx, 27, mw, 16, 4, bg, border);
            context.drawTextWithShadow(tr, music, mx + 9, 31, 0xFFD4D4D8);
        }

        // 2. TOP LEFT: Active Modules Pill (Staffs yo'q!)
        int leftY = 8;
        int shown = 0;
        for (FazikConfig.ModuleEntry mod : FazikConfig.MODULES) {
            if (!mod.enabled) continue;
            if (shown >= 3) break;
            String name = mod.displayName();
            int nw = tr.getWidth(name) + 16;
            FazikUiDraw.drawRoundedCard(context, 8, leftY, nw, 15, 4, bg, border);
            context.drawTextWithShadow(tr, name, 16, leftY + 4, 0xFFE4E4E7);
            leftY += 18;
            shown++;
        }

        // 3. TOP RIGHT: Stacked HUD Panels (Effektlar, Tugmalar, Yaqin atrofdagilar)
        int rightY = 8;
        if (FazikConfig.isEnabled("potion_hud") && !mc.player.getStatusEffects().isEmpty()) {
            String hdr = "Effektlar";
            int hw = tr.getWidth(hdr) + 16;
            FazikUiDraw.drawRoundedCard(context, width - hw - 8, rightY, hw, 15, 4, bg, border);
            context.drawTextWithShadow(tr, hdr, width - hw, rightY + 4, accent);
            rightY += 17;
            for (StatusEffectInstance eff : mc.player.getStatusEffects()) {
                int secs = eff.getDuration() / 20;
                String name = eff.getEffectType().value().getName().getString();
                String time = String.format("%d:%02d", secs / 60, secs % 60);
                String row = name + "  " + time;
                int rw = Math.max(96, tr.getWidth(row) + 16);
                FazikUiDraw.drawRoundedCard(context, width - rw - 8, rightY, rw, 15, 4, bg, border);
                context.drawTextWithShadow(tr, name, width - rw, rightY + 4, 0xFFF4F4F5);
                context.drawTextWithShadow(tr, time, width - tr.getWidth(time) - 14, rightY + 4, 0xFFA1A1AA);
                rightY += 17;
            }
            rightY += 4;
        }

        if (FazikConfig.isEnabled("keybind_hud")) {
            List<FazikConfig.ModuleEntry> bound = new ArrayList<>();
            for (FazikConfig.ModuleEntry m : FazikConfig.MODULES) {
                if (m.enabled && m.keyCode > 0) bound.add(m);
            }
            if (!bound.isEmpty()) {
                String hdr = "Tugmalar";
                int hw = tr.getWidth(hdr) + 16;
                FazikUiDraw.drawRoundedCard(context, width - hw - 8, rightY, hw, 15, 4, bg, border);
                context.drawTextWithShadow(tr, hdr, width - hw, rightY + 4, accent);
                rightY += 17;
                int count = 0;
                for (FazikConfig.ModuleEntry m : bound) {
                    if (count++ >= 4) break;
                    String k = m.keyLabel();
                    String n = m.displayName();
                    int rw = Math.max(96, tr.getWidth(n + "  " + k) + 18);
                    FazikUiDraw.drawRoundedCard(context, width - rw - 8, rightY, rw, 15, 4, bg, border);
                    context.drawTextWithShadow(tr, n, width - rw, rightY + 4, 0xFFF4F4F5);
                    context.drawTextWithShadow(tr, k, width - tr.getWidth(k) - 14, rightY + 4, 0xFFA1A1AA);
                    rightY += 17;
                }
                rightY += 4;
            }
        }

        if (FazikConfig.isEnabled("nearby_hud") && mc.world != null) {
            List<PlayerEntity> near = new ArrayList<>();
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p != mc.player && p.distanceTo(mc.player) <= 48.0f) near.add(p);
            }
            if (!near.isEmpty()) {
                String hdr = "Yaqin atrofdagilar";
                int hw = tr.getWidth(hdr) + 16;
                FazikUiDraw.drawRoundedCard(context, width - hw - 8, rightY, hw, 15, 4, bg, border);
                context.drawTextWithShadow(tr, hdr, width - hw, rightY + 4, accent);
                rightY += 17;
                int count = 0;
                for (PlayerEntity p : near) {
                    if (count++ >= 3) break;
                    String pname = p.getName().getString();
                    String dist = Math.round(p.distanceTo(mc.player)) + "m";
                    int rw = Math.max(104, tr.getWidth(pname + "  " + dist) + 18);
                    FazikUiDraw.drawRoundedCard(context, width - rw - 8, rightY, rw, 15, 4, bg, border);
                    context.drawTextWithShadow(tr, pname, width - rw, rightY + 4, 0xFFF4F4F5);
                    context.drawTextWithShadow(tr, dist, width - tr.getWidth(dist) - 14, rightY + 4, accent);
                    rightY += 17;
                }
            }
        }

        // 4. BOTTOM LEFT: TotemCounter + BiomeCoords
        int botLeftY = height - 24;
        if (FazikConfig.isEnabled("biome_coords") && mc.world != null) {
            BlockPos pos = mc.player.getBlockPos();
            String biome = mc.world.getBiome(pos).getKey().map(k -> k.getValue().getPath()).orElse("plains");
            String coordStr = FazikConfig.isEnabled("streamer_mode")
                ? biome + "  x ***  y **  z ***"
                : String.format("%s   x %d   y %d   z %d", biome, pos.getX(), pos.getY(), pos.getZ());
            int cw = tr.getWidth(coordStr) + 18;
            FazikUiDraw.drawRoundedCard(context, 8, botLeftY, cw, 17, 4, bg, border);
            context.drawTextWithShadow(tr, coordStr, 17, botLeftY + 5, 0xFFE4E4E7);
            botLeftY -= 20;
        }

        if (FazikConfig.isEnabled("totem_counter")) {
            int totems = mc.player.getInventory().count(Items.TOTEM_OF_UNDYING);
            String tStr = "Totem: " + totems;
            int tw = tr.getWidth(tStr) + 16;
            FazikUiDraw.drawRoundedCard(context, 8, botLeftY, tw, 16, 4, bg, border);
            context.drawTextWithShadow(tr, tStr, 16, botLeftY + 4, 0xFFFACC15);
        }

        // 5. TARGET HUD (when looking at an entity/player)
        if (FazikConfig.isEnabled("target_hud") && mc.crosshairTarget instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity target) {
            String tName = target.getName().getString();
            String hp = String.format("%.0f HP", target.getHealth());
            int boxW = Math.max(115, tr.getWidth(tName + "  " + hp) + 22);
            int tx = (width / 2) + 24;
            int ty = height - 68;
            FazikUiDraw.drawRoundedCard(context, tx, ty, boxW, 28, 5, bg, border);
            context.drawTextWithShadow(tr, tName, tx + 8, ty + 6, 0xFFFFFFFF);
            context.drawTextWithShadow(tr, hp, tx + boxW - tr.getWidth(hp) - 8, ty + 6, 0xFF4ADE80);
            float pct = Math.max(0f, Math.min(1f, target.getHealth() / Math.max(1f, target.getMaxHealth())));
            FazikUiDraw.drawRoundedRect(context, tx + 8, ty + 19, boxW - 16, 3, 1, 0x44FFFFFF);
            FazikUiDraw.drawRoundedRect(context, tx + 8, ty + 19, (int) ((boxW - 16) * pct), 3, 1, accent);
        }

        // 6. BOTTOM RIGHT: Live Notifications
        long now = System.currentTimeMillis();
        Iterator<FazikConfig.NotifEntry> it = FazikConfig.NOTIFICATIONS.iterator();
        while (it.hasNext()) {
            if (now - it.next().createdAt > 3200) it.remove();
        }
        if (FazikConfig.isEnabled("notifications")) {
            int ny = height - 24;
            for (int i = FazikConfig.NOTIFICATIONS.size() - 1; i >= 0; i--) {
                FazikConfig.NotifEntry n = FazikConfig.NOTIFICATIONS.get(i);
                String text = n.title + ": " + n.message;
                int nw = tr.getWidth(text) + 18;
                FazikUiDraw.drawRoundedCard(context, width - nw - 8, ny, nw, 17, 4, bg, border);
                context.drawTextWithShadow(tr, text, width - nw + 1, ny + 5, 0xFFF4F4F5);
                ny -= 20;
            }
        }
    }
}
