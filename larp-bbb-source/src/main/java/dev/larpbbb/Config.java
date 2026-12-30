package dev.larpbbb;

import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public static class Look {
        public String name = "Off";
        public boolean wings, aura, halo, sparks;
        public int colour = 0xFFD54A;
        public Look() {}
        Look(String n, boolean w, boolean a, boolean h, boolean s, int c) {
            name = n; wings = w; aura = a; halo = h; sparks = s; colour = c;
        }
        Look copy(String n) { return new Look(n, wings, aura, halo, sparks, colour); }
    }

    public Look look = new Look();
    public List<Look> saved = new ArrayList<>();
    public boolean fps = true, ping = true, coords = true, cps = true, keys = true, firstPerson = false;
    public int corner = 0;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("larpbbb.json");

    static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = new GsonBuilder().create().fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Larp BBB config not loaded: " + e);
        }
        return new Config();
    }

    void save() {
        try {
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(this));
        } catch (IOException e) {
            System.err.println("Larp BBB config not saved: " + e);
        }
    }
}
