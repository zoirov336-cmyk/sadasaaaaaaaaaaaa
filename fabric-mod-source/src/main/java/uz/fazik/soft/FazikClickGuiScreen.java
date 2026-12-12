package uz.fazik.soft;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class FazikClickGuiScreen extends Screen {
    private String activeTab = "all";
    private String searchQuery = "";
    private boolean searchFocused = false;
    private FazikConfig.ModuleEntry listeningModule = null;
    private int scrollOffset = 0;

    private static final String[][] SIDEBAR_CATS = {
        {"all", "Barchasi"},
        {"combat", "Jang"},
        {"movement", "Harakat"},
        {"player", "O'yinchi"},
        {"visuals", "Vizual"},
        {"misc", "Qo'shimcha"}
    };

    private static final String[][] SIDEBAR_TOOLS = {
        {"themes", "Mavzular"},
        {"favorites", "Sevimlilar"},
        {"settings", "Sozlamalar"}
    };

    private static final int[] ACCENTS = {
        0xFF8B5CF6, 0xFF6366F1, 0xFF10B981, 0xFF0EA5E9, 0xFFF59E0B, 0xFFF43F5E
    };

    public FazikClickGuiScreen() {
        super(Text.literal("FAZIK_SOFT — Boshqaruv Paneli"));
    }

    private int winW() { return Math.min(540, this.width - 24); }
    private int winH() { return Math.min(340, this.height - 24); }
    private int winX() { return (this.width - winW()) / 2; }
    private int winY() { return (this.height - winH()) / 2; }

    private List<FazikConfig.ModuleEntry> getFiltered() {
        List<FazikConfig.ModuleEntry> list = new ArrayList<>();
        String q = searchQuery.toLowerCase().trim();
        for (FazikConfig.ModuleEntry m : FazikConfig.MODULES) {
            if (activeTab.equals("favorites") && !m.favorite) continue;
            if (!activeTab.equals("all") && !activeTab.equals("favorites") && !activeTab.equals("themes") && !activeTab.equals("settings")) {
                if (!m.category.equals(activeTab)) continue;
            }
            if (!q.isEmpty()) {
                if (!m.nameEn.toLowerCase().contains(q) && !m.nameUz.toLowerCase().contains(q)) continue;
            }
            list.add(m);
        }
        return list;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x8806070A);

        int wx = winX(), wy = winY(), ww = winW(), wh = winH();
        int sideW = 118;
        int accent = FazikConfig.accentColor;
        boolean dark = FazikConfig.darkMode;

        int winBg = dark ? 0xF2121017 : 0xF5F8FAFC;
        int sideBg = dark ? 0xF50E0C12 : 0xF5FFFFFF;
        int border = dark ? 0x1AFFFFFF : 0x220F172A;
        int cardBg = dark ? 0xFF181520 : 0xFFFFFFFF;
        int cardActiveBg = dark ? 0xFF211D2C : 0xFFF1F5F9;
        int textMain = dark ? 0xFFF4F4F5 : 0xFF0F172A;
        int textMuted = dark ? 0xFFA1A1AA : 0xFF64748B;

        // Main window
        FazikUiDraw.drawRoundedCard(context, wx, wy, ww, wh, 8, winBg, border);
        // Sidebar panel
        FazikUiDraw.drawRoundedRect(context, wx + 1, wy + 1, sideW, wh - 2, 7, sideBg);
        context.fill(wx + sideW, wy + 1, wx + sideW + 1, wy + wh - 1, border);

        // Brand Logo F + FAZIK_SOFT
        FazikUiDraw.drawRoundedRect(context, wx + 10, wy + 10, 16, 16, 4, accent);
        context.drawTextWithShadow(this.textRenderer, "F", wx + 15, wy + 14, 0xFFFFFFFF);
        context.drawText(this.textRenderer, "FAZIK_SOFT", wx + 31, wy + 14, textMain, false);

        // Categories
        context.drawText(this.textRenderer, "Bo'limlar", wx + 12, wy + 34, textMuted, false);
        int sy = wy + 47;
        for (String[] cat : SIDEBAR_CATS) {
            boolean active = activeTab.equals(cat[0]);
            if (active) FazikUiDraw.drawRoundedRect(context, wx + 8, sy, sideW - 14, 17, 4, dark ? 0x18FFFFFF : 0x12000000);
            context.drawText(this.textRenderer, cat[1], wx + 14, sy + 5, active ? textMain : textMuted, false);
            if (cat[0].equals("all")) {
                String cnt = String.valueOf(FazikConfig.MODULES.size());
                int cw = this.textRenderer.getWidth(cnt) + 8;
                FazikUiDraw.drawRoundedRect(context, wx + sideW - cw - 10, sy + 3, cw, 11, 3, accent);
                context.drawText(this.textRenderer, cnt, wx + sideW - cw - 6, sy + 5, 0xFFFFFFFF, false);
            }
            sy += 19;
        }

        // Settings section
        sy += 8;
        context.drawText(this.textRenderer, "Sozlamalar", wx + 12, sy, textMuted, false);
        sy += 13;
        for (String[] tool : SIDEBAR_TOOLS) {
            boolean active = activeTab.equals(tool[0]);
            if (active) FazikUiDraw.drawRoundedRect(context, wx + 8, sy, sideW - 14, 17, 4, dark ? 0x18FFFFFF : 0x12000000);
            context.drawText(this.textRenderer, tool[1], wx + 14, sy + 5, active ? textMain : textMuted, false);
            sy += 19;
        }

        // Bottom User badge
        String user = MinecraftClient.getInstance().getSession().getUsername();
        String initial = (user == null || user.isEmpty()) ? "F" : user.substring(0, 1).toUpperCase();
        FazikUiDraw.drawRoundedRect(context, wx + 10, wy + wh - 28, 18, 18, 9, dark ? 0x22FFFFFF : 0x22000000);
        context.drawText(this.textRenderer, initial, wx + 16, wy + wh - 23, textMain, false);
        context.drawText(this.textRenderer, user == null ? "FazikPlayer" : user, wx + 33, wy + wh - 27, textMain, false);
        context.drawText(this.textRenderer, "FAZIK · Bansiz", wx + 33, wy + wh - 17, textMuted, false);

        // Top Bar inside right area
        int rx = wx + sideW + 1;
        int rw = ww - sideW - 2;
        context.fill(rx, wy + 34, rx + rw, wy + 35, border);

        String title = "Barchasi";
        for (String[] c : SIDEBAR_CATS) if (c[0].equals(activeTab)) title = c[1];
        for (String[] t : SIDEBAR_TOOLS) if (t[0].equals(activeTab)) title = t[1];
        context.drawText(this.textRenderer, title, rx + 12, wy + 13, textMain, false);

        // Search box
        int sbX = rx + 92;
        int sbW = Math.min(150, rw - 170);
        FazikUiDraw.drawRoundedCard(context, sbX, wy + 8, sbW, 18, 5, dark ? 0xFF191622 : 0xFFE2E8F0, searchFocused ? accent : border);
        String sLabel = searchQuery.isEmpty() && !searchFocused ? "Qidiruv..." : searchQuery + (searchFocused ? "_" : "");
        context.drawText(this.textRenderer, sLabel, sbX + 7, wy + 13, searchQuery.isEmpty() ? textMuted : textMain, false);

        // Top-right Dark/Light button + Star button
        FazikUiDraw.drawRoundedCard(context, wx + ww - 54, wy + 8, 22, 18, 5, dark ? 0xFF191622 : 0xFFE2E8F0, border);
        context.drawText(this.textRenderer, "*", wx + ww - 45, wy + 14, activeTab.equals("favorites") ? accent : textMuted, false);
        FazikUiDraw.drawRoundedCard(context, wx + ww - 28, wy + 8, 20, 18, 5, dark ? 0xFF191622 : 0xFFE2E8F0, border);
        context.drawText(this.textRenderer, dark ? "D" : "L", wx + ww - 21, wy + 13, textMain, false);

        // Body Content
        int bodyX = rx + 10;
        int bodyY = wy + 44;
        int bodyW = rw - 20;
        int bodyH = wh - 54;

        if (activeTab.equals("themes")) {
            context.drawText(this.textRenderer, "Rang va mavzu sozlamalari", bodyX, bodyY, textMain, false);
            int cx = bodyX;
            for (int c : ACCENTS) {
                FazikUiDraw.drawRoundedCard(context, cx, bodyY + 18, 28, 22, 5, c, accent == c ? 0xFFFFFFFF : border);
                cx += 34;
            }
            FazikUiDraw.drawRoundedCard(context, bodyX, bodyY + 52, 150, 22, 5, cardActiveBg, border);
            context.drawText(this.textRenderer, "Rejim: " + (dark ? "Tungi (Dark)" : "Yorug' (Light)"), bodyX + 8, bodyY + 59, textMain, false);
        } else if (activeTab.equals("settings")) {
            context.drawText(this.textRenderer, "FAZIK_SOFT Sozlamalari", bodyX, bodyY, textMain, false);
            FazikUiDraw.drawRoundedCard(context, bodyX, bodyY + 18, 220, 22, 5, cardActiveBg, border);
            context.drawText(this.textRenderer, "Modullar tili: " + (FazikConfig.uzbekModuleNames ? "O'zbekcha" : "Inglizcha"), bodyX + 8, bodyY + 25, textMain, false);
            context.drawText(this.textRenderer, "Server: " + FazikConfig.serverIp + " (1.20+ Bansiz)", bodyX, bodyY + 52, textMuted, false);
            context.drawText(this.textRenderer, "Kanal: " + FazikConfig.channelHandle + " | Staffs: O'chirilgan", bodyX, bodyY + 66, textMuted, false);
        } else {
            // 3-Column Module Grid matching Image 1 & 2
            List<FazikConfig.ModuleEntry> mods = getFiltered();
            int cols = bodyW >= 340 ? 3 : 2;
            int gap = 6;
            int cardW = (bodyW - gap * (cols - 1)) / cols;
            int cardH = 22;
            int maxRows = bodyH / (cardH + gap);
            int totalRows = (int) Math.ceil(mods.size() / (double) cols);
            int maxScroll = Math.max(0, totalRows - maxRows);
            if (scrollOffset > maxScroll) scrollOffset = maxScroll;

            context.enableScissor(rx, bodyY, wx + ww - 2, wy + wh - 6);
            for (int i = 0; i < mods.size(); i++) {
                int row = (i / cols) - scrollOffset;
                if (row < 0 || row > maxRows) continue;
                int col = i % cols;
                int cx = bodyX + col * (cardW + gap);
                int cy = bodyY + row * (cardH + gap);
                FazikConfig.ModuleEntry m = mods.get(i);

                FazikUiDraw.drawRoundedCard(context, cx, cy, cardW, cardH, 5, m.enabled ? cardActiveBg : cardBg, m.enabled ? accent : border);
                String name = m.displayName();
                int maxTextW = cardW - 66;
                while (this.textRenderer.getWidth(name) > maxTextW && name.length() > 3) {
                    name = name.substring(0, name.length() - 1);
                }
                context.drawText(this.textRenderer, name, cx + 6, cy + 7, m.enabled ? textMain : textMuted, false);

                // Keybind chip
                String kStr = listeningModule == m ? "..." : m.keyLabel();
                int kw = Math.max(18, this.textRenderer.getWidth(kStr) + 6);
                int kx = cx + cardW - 34 - kw;
                FazikUiDraw.drawRoundedRect(context, kx, cy + 5, kw, 12, 3, listeningModule == m ? accent : (dark ? 0x16FFFFFF : 0x14000000));
                context.drawText(this.textRenderer, kStr, kx + 3, cy + 7, listeningModule == m ? 0xFFFFFFFF : textMuted, false);

                // Favorite star
                context.drawText(this.textRenderer, "*", cx + cardW - 30, cy + 8, m.favorite ? accent : textMuted, false);

                // Pill toggle switch
                int tx = cx + cardW - 21;
                int ty = cy + 6;
                FazikUiDraw.drawRoundedRect(context, tx, ty, 16, 10, 5, m.enabled ? accent : (dark ? 0x28FFFFFF : 0xFFCBD5E1));
                FazikUiDraw.drawRoundedRect(context, m.enabled ? tx + 8 : tx + 2, ty + 2, 6, 6, 3, 0xFFFFFFFF);
            }
            context.disableScissor();
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int wx = winX(), wy = winY(), ww = winW(), wh = winH();
        int sideW = 118;
        int rx = wx + sideW + 1;
        int rw = ww - sideW - 2;

        // Sidebar clicks
        int sy = wy + 47;
        for (String[] cat : SIDEBAR_CATS) {
            if (mouseX >= wx + 8 && mouseX <= wx + sideW - 6 && mouseY >= sy && mouseY <= sy + 17) {
                activeTab = cat[0];
                scrollOffset = 0;
                searchFocused = false;
                return true;
            }
            sy += 19;
        }
        sy += 21;
        for (String[] tool : SIDEBAR_TOOLS) {
            if (mouseX >= wx + 8 && mouseX <= wx + sideW - 6 && mouseY >= sy && mouseY <= sy + 17) {
                activeTab = tool[0];
                scrollOffset = 0;
                searchFocused = false;
                return true;
            }
            sy += 19;
        }

        // Top search bar
        int sbX = rx + 92;
        int sbW = Math.min(150, rw - 170);
        searchFocused = (mouseX >= sbX && mouseX <= sbX + sbW && mouseY >= wy + 8 && mouseY <= wy + 26);

        // Top-right Favorites & DarkMode buttons
        if (mouseX >= wx + ww - 54 && mouseX <= wx + ww - 32 && mouseY >= wy + 8 && mouseY <= wy + 26) {
            activeTab = activeTab.equals("favorites") ? "all" : "favorites";
            return true;
        }
        if (mouseX >= wx + ww - 28 && mouseX <= wx + ww - 8 && mouseY >= wy + 8 && mouseY <= wy + 26) {
            FazikConfig.darkMode = !FazikConfig.darkMode;
            FazikConfig.save();
            return true;
        }

        int bodyX = rx + 10;
        int bodyY = wy + 44;
        int bodyW = rw - 20;

        if (activeTab.equals("themes")) {
            int cx = bodyX;
            for (int c : ACCENTS) {
                if (mouseX >= cx && mouseX <= cx + 28 && mouseY >= bodyY + 18 && mouseY <= bodyY + 40) {
                    FazikConfig.accentColor = c;
                    FazikConfig.save();
                    return true;
                }
                cx += 34;
            }
            if (mouseX >= bodyX && mouseX <= bodyX + 150 && mouseY >= bodyY + 52 && mouseY <= bodyY + 74) {
                FazikConfig.darkMode = !FazikConfig.darkMode;
                FazikConfig.save();
                return true;
            }
        } else if (activeTab.equals("settings")) {
            if (mouseX >= bodyX && mouseX <= bodyX + 220 && mouseY >= bodyY + 18 && mouseY <= bodyY + 40) {
                FazikConfig.uzbekModuleNames = !FazikConfig.uzbekModuleNames;
                FazikConfig.save();
                return true;
            }
        } else {
            List<FazikConfig.ModuleEntry> mods = getFiltered();
            int cols = bodyW >= 340 ? 3 : 2;
            int gap = 6;
            int cardW = (bodyW - gap * (cols - 1)) / cols;
            int cardH = 22;

            for (int i = 0; i < mods.size(); i++) {
                int row = (i / cols) - scrollOffset;
                if (row < 0) continue;
                int col = i % cols;
                int cx = bodyX + col * (cardW + gap);
                int cy = bodyY + row * (cardH + gap);
                if (mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH) {
                    FazikConfig.ModuleEntry m = mods.get(i);
                    String kStr = m.keyLabel();
                    int kw = Math.max(18, this.textRenderer.getWidth(kStr) + 6);
                    int kx = cx + cardW - 34 - kw;
                    int starX = cx + cardW - 32;
                    if (mouseX >= kx && mouseX <= kx + kw) {
                        listeningModule = (listeningModule == m) ? null : m;
                    } else if ((mouseX >= starX && mouseX < cx + cardW - 22) || button == 1) {
                        m.favorite = !m.favorite;
                        FazikConfig.save();
                    } else {
                        FazikConfig.toggle(m);
                    }
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount < 0) scrollOffset++;
        else if (verticalAmount > 0 && scrollOffset > 0) scrollOffset--;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listeningModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                listeningModule.keyCode = -1;
            } else {
                listeningModule.keyCode = keyCode;
            }
            FazikConfig.save();
            listeningModule = null;
            return true;
        }
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                return true;
            }
        }
        if (keyCode == GLFW.GLFW_KEY_TAB) {
            searchFocused = !searchFocused;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && chr >= 32) {
            searchQuery += chr;
            scrollOffset = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
