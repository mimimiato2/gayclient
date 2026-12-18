package com.proximageracao.luxury.config;

import com.google.gson.*;
import com.proximageracao.luxury.module.Modules;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

/** Config com profiles. save() so marca "sujo" e atualiza os caches; o disco e escrito por flush() (a cada 5 s e ao fechar o jogo). */
public class Config {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("luxury");
    public static final Path FILE = DIR.resolve("profiles.json");

    public static class Profile {
        public Map<String, Boolean> enabled = new LinkedHashMap<>();
        public Map<String, Float> hudX = new HashMap<>(), hudY = new HashMap<>();
        public Map<String, Float> values = new HashMap<>();
        public int backgroundIndex = 1, backgroundShade = 56;
        public String totem = "PHANTOM"; public boolean totem3D = false;
        public String swordModel = "ORIGINAL";
    }

    public static Map<String, Profile> profiles = new LinkedHashMap<>();
    public static String current = "PvP";
    static boolean dirty;
    static Profile cached;

    public static Profile get() {
        Profile p = cached;
        if (p == null || !profiles.containsKey(current) || profiles.get(current) != p) { p = profiles.computeIfAbsent(current, k -> new Profile()); cached = p; }
        return p;
    }

    public static void load() {
        try {
            Files.createDirectories(DIR);
            if (Files.exists(FILE)) {
                JsonObject o = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
                current = o.get("current").getAsString();
                profiles = GSON.fromJson(o.get("profiles"), new com.google.gson.reflect.TypeToken<LinkedHashMap<String, Profile>>(){}.getType());
            }
        } catch (Exception e) { e.printStackTrace(); }
        cached = null; get();
    }

    /** Marca para salvar e recalcula caches dos modulos (barato; so roda em acao do usuario). */
    public static void save() { dirty = true; Modules.refresh(); }

    public static void flush() {
        if (!dirty) return; dirty = false;
        try {
            JsonObject o = new JsonObject();
            o.addProperty("current", current);
            o.add("profiles", GSON.toJsonTree(profiles));
            Files.writeString(FILE, GSON.toJson(o));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void nextProfile() {
        List<String> k = new ArrayList<>(profiles.keySet());
        current = k.get((k.indexOf(current) + 1) % k.size());
        cached = null; save();
    }
}
