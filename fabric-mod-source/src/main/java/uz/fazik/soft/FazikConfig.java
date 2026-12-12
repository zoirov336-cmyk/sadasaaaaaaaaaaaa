package uz.fazik.soft;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FazikConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve("fazik_soft");
    public static final Path JSON_PATH = CONFIG_DIR.resolve("fazik_soft_config.json");
    public static final Path CFG_PATH = CONFIG_DIR.resolve("fazik_soft.cfg");

    public static String serverIp = "plaay.fazik.uz";
    public static String channelHandle = "@fazik_server";
    public static boolean darkMode = true;
    public static boolean uzbekModuleNames = true;
    public static int accentColor = 0xFF8B5CF6;

    public static final List<ModuleEntry> MODULES = new ArrayList<>();
    private static final Map<String, ModuleEntry> BY_NAME = new LinkedHashMap<>();
    public static final List<NotifEntry> NOTIFICATIONS = new ArrayList<>();

    public static class ModuleEntry {
        public final String id;
        public final String nameEn;
        public final String nameUz;
        public final String category;
        public boolean enabled;
        public boolean favorite;
        public int keyCode; // GLFW keycode or -1

        public ModuleEntry(String id, String nameEn, String nameUz, String category, boolean enabled, boolean favorite, int keyCode) {
            this.id = id;
            this.nameEn = nameEn;
            this.nameUz = nameUz;
            this.category = category;
            this.enabled = enabled;
            this.favorite = favorite;
            this.keyCode = keyCode;
        }

        public String displayName() {
            return uzbekModuleNames ? nameUz : nameEn;
        }

        public String keyLabel() {
            if (keyCode <= 0) return "Yo'q";
            String name = GLFW.glfwGetKeyName(keyCode, 0);
            if (name != null && !name.isEmpty()) return name.toUpperCase();
            if (keyCode == GLFW.GLFW_KEY_SPACE) return "Space";
            if (keyCode == GLFW.GLFW_KEY_LEFT_ALT || keyCode == GLFW.GLFW_KEY_RIGHT_ALT) return "Alt";
            return "K" + keyCode;
        }
    }

    public static class NotifEntry {
        public final String title;
        public final String message;
        public final long createdAt;

        public NotifEntry(String title, String message) {
            this.title = title;
            this.message = message;
            this.createdAt = System.currentTimeMillis();
        }
    }

    private static void add(String id, String en, String uz, String cat, boolean on, boolean fav, int key) {
        ModuleEntry entry = new ModuleEntry(id, en, uz, cat, on, fav, key);
        MODULES.add(entry);
        BY_NAME.put(id, entry);
        BY_NAME.put(en, entry);
    }

    static {
        add("sprint_helper", "SprintHelper", "Yugurish Yordamchisi", "combat", true, true, GLFW.GLFW_KEY_R);
        add("mace_timer", "MaceTimer", "Mace Taymeri", "combat", false, false, -1);
        add("totem_counter", "TotemCounter", "Totem Hisoblagich", "combat", true, true, -1);
        add("shield_status", "ShieldStatus", "Qalqon Holati", "combat", true, false, -1);
        add("crosshair_plus", "CrosshairPlus", "Maxsus Nishon", "combat", false, false, -1);
        add("hit_color", "HitColor", "Zarba Rangi", "combat", false, false, -1);
        add("cps_counter", "CPSCounter", "CPS Hisoblagich", "combat", true, false, -1);
        add("reach_display", "ReachDisplay", "Zarba Masofasi", "combat", false, false, -1);
        add("combo_tracker", "ComboTracker", "Kombo Hisoblagich", "combat", false, false, -1);
        add("item_physics", "ItemPhysics", "Buyum Fizikasi", "combat", true, false, -1);
        add("no_hurt_cam", "NoHurtCam", "Kamera Silkinmasligi", "combat", true, true, -1);
        add("crit_particles", "CritParticles", "Krit Zarrachalari", "combat", false, false, -1);

        add("toggle_sprint", "ToggleSprint", "Doimiy Yugurish", "movement", true, true, GLFW.GLFW_KEY_V);
        add("toggle_sneak", "ToggleSneak", "Doimiy Egilish", "movement", false, false, -1);
        add("elytra_hud", "ElytraHUD", "Elitra Paneli", "movement", false, false, -1);
        add("speedometer", "Speedometer", "Tezlik O'lchagich", "movement", true, false, -1);
        add("keystrokes", "Keystrokes", "Tugmalar Paneli", "movement", false, false, -1);
        add("parkour_tip", "ParkourHelper", "Parkur Yordamchisi", "movement", false, false, -1);

        add("armor_hud", "ArmorHUD", "Zirh Ko'rsatkichi", "player", true, true, -1);
        add("durability_alert", "DurabilityAlert", "Sinish Ogohlantirishi", "player", true, false, -1);
        add("inv_search", "InvSearch", "Inventar Qidiruvi", "player", false, false, GLFW.GLFW_KEY_F);
        add("quick_sort", "QuickSort", "Tez Saralash", "player", false, false, GLFW.GLFW_KEY_X);
        add("auto_eat_alert", "HungerAlert", "Ochlik Eslatmasi", "player", false, false, -1);
        add("slot_lock", "SlotLock", "Slot Qulflash", "player", true, false, GLFW.GLFW_KEY_L);
        add("offhand_hud", "OffhandHUD", "Chap Qo'l Paneli", "player", true, false, -1);
        add("xp_tracker", "XPTracker", "Tajriba Hisoblagich", "player", false, false, -1);
        add("tooltip_plus", "ToolTipPlus", "Buyum Ma'lumoti+", "player", true, false, -1);

        add("potion_hud", "PotionHUD", "Effektlar Paneli", "visuals", true, true, -1);
        add("cooldown_hud", "CooldownHUD", "Kutish Vaqti", "visuals", true, false, -1);
        add("keybind_hud", "KeybindHUD", "Tugmalar Ro'yxati", "visuals", true, false, -1);
        add("nearby_hud", "NearbyHUD", "Yaqin Atrofdagilar", "visuals", true, false, -1);
        add("target_hud", "TargetHUD", "Nishon Paneli", "visuals", true, true, -1);
        add("biome_coords", "BiomeCoords", "Biom va Koordinata", "visuals", true, false, -1);
        add("full_bright", "FullBright", "Yorug'lik (Gamma)", "visuals", true, true, GLFW.GLFW_KEY_G);
        add("low_fire", "LowFire", "Past Olov", "visuals", true, false, -1);
        add("zoom_optic", "ZoomOptic", "Yaqinlashtirish", "visuals", true, false, GLFW.GLFW_KEY_C);
        add("free_look", "FreeLook", "Erkin Kamera", "visuals", false, false, -1);
        add("waypoints", "Waypoints", "Belgilar", "visuals", false, false, GLFW.GLFW_KEY_M);
        add("notifications", "Notifications", "Bildirishnomalar", "visuals", true, false, -1);

        add("fps_boost", "FPSBoost", "FPS Oshirgich", "misc", true, true, -1);
        add("auto_gg", "AutoGG", "Avto GG", "misc", false, false, -1);
        add("streamer_mode", "StreamerMode", "Strimer Rejimi", "misc", false, false, -1);
        add("music_hud", "MusicHUD", "Musiqa Ko'rsatkichi", "misc", true, false, -1);
        add("fazik_watermark", "FazikWatermark", "FAZIK Yorlig'i", "misc", true, true, -1);
        add("auto_reconnect", "AutoReconnect", "Qayta Ulanish", "misc", true, false, -1);
    }

    public static boolean isEnabled(String idOrName) {
        ModuleEntry m = BY_NAME.get(idOrName);
        return m != null && m.enabled;
    }

    public static void toggle(ModuleEntry m) {
        m.enabled = !m.enabled;
        pushNotification(m.displayName(), m.enabled ? "Yoqildi" : "O'chirildi");
        save();
    }

    public static void pushNotification(String title, String message) {
        if (!isEnabled("notifications")) return;
        NOTIFICATIONS.add(new NotifEntry(title, message));
        if (NOTIFICATIONS.size() > 4) NOTIFICATIONS.remove(0);
    }

    public static int keyFromString(String s) {
        if (s == null || s.isEmpty() || s.equalsIgnoreCase("NONE") || s.equalsIgnoreCase("Yo'q")) return -1;
        if (s.length() == 1) {
            char c = Character.toUpperCase(s.charAt(0));
            if (c >= 'A' && c <= 'Z') return GLFW.GLFW_KEY_A + (c - 'A');
            if (c >= '0' && c <= '9') return GLFW.GLFW_KEY_0 + (c - '0');
        }
        if (s.equalsIgnoreCase("Alt")) return GLFW.GLFW_KEY_LEFT_ALT;
        if (s.equalsIgnoreCase("Space")) return GLFW.GLFW_KEY_SPACE;
        return -1;
    }

    public static void load() {
        try {
            Files.createDirectories(CONFIG_DIR);
            if (Files.exists(JSON_PATH)) {
                String raw = Files.readString(JSON_PATH, StandardCharsets.UTF_8);
                JsonObject obj = GSON.fromJson(raw, JsonObject.class);
                if (obj != null) {
                    if (obj.has("server")) serverIp = obj.get("server").getAsString();
                    if (obj.has("modules")) {
                        JsonArray arr = obj.getAsJsonArray("modules");
                        for (JsonElement el : arr) {
                            JsonObject m = el.getAsJsonObject();
                            String key = m.has("id") ? m.get("id").getAsString() : (m.has("name") ? m.get("name").getAsString() : "");
                            ModuleEntry target = BY_NAME.get(key);
                            if (target != null) {
                                if (m.has("enabled")) target.enabled = m.get("enabled").getAsBoolean();
                                if (m.has("favorite")) target.favorite = m.get("favorite").getAsBoolean();
                                if (m.has("keybind") && !m.get("keybind").isJsonNull()) {
                                    target.keyCode = keyFromString(m.get("keybind").getAsString());
                                }
                            }
                        }
                    }
                }
            } else {
                save();
            }
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_DIR);
            JsonObject root = new JsonObject();
            root.addProperty("client", "FAZIK_SOFT");
            root.addProperty("server", serverIp);
            root.addProperty("staffModuleIncluded", false);
            JsonArray arr = new JsonArray();
            StringBuilder cfg = new StringBuilder();
            cfg.append("# FAZIK_SOFT (.cfg) — Bansiz Rasmiy Klient\n");
            cfg.append("server_ip=").append(serverIp).append("\n");
            cfg.append("staffs_visible=false\n");
            for (ModuleEntry m : MODULES) {
                JsonObject mo = new JsonObject();
                mo.addProperty("id", m.id);
                mo.addProperty("name", m.nameEn);
                mo.addProperty("enabled", m.enabled);
                mo.addProperty("favorite", m.favorite);
                mo.addProperty("keybind", m.keyCode > 0 ? m.keyLabel() : null);
                arr.add(mo);
                cfg.append(m.id).append(".enabled=").append(m.enabled).append("\n");
            }
            root.add("modules", arr);
            Files.writeString(JSON_PATH, GSON.toJson(root), StandardCharsets.UTF_8);
            Files.writeString(CFG_PATH, cfg.toString(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }
}
