package uz.fazik.soft;

import net.minecraft.client.gui.DrawContext;

public class FazikUiDraw {
    public static void drawRoundedRect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        ctx.fill(x + r, y, x + w - r, y + h, color);
        ctx.fill(x, y + r, x + r, y + h - r, color);
        ctx.fill(x + w - r, y + r, x + w, y + h - r, color);
        if (r >= 2) {
            ctx.fill(x + 1, y + 1, x + r, y + r, color);
            ctx.fill(x + w - r, y + 1, x + w - 1, y + r, color);
            ctx.fill(x + 1, y + h - r, x + r, y + h - 1, color);
            ctx.fill(x + w - r, y + h - r, x + w - 1, y + h - 1, color);
        }
    }

    public static void drawRoundedCard(DrawContext ctx, int x, int y, int w, int h, int r, int bg, int border) {
        drawRoundedRect(ctx, x, y, w, h, r, border);
        drawRoundedRect(ctx, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), bg);
    }
}
