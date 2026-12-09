package com.autofriendship;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Configuración guardada en config/autofriendship.json */
public class AutoFriendshipConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("autofriendship.json");

    /** Interruptor global (solo ops: /autofriendship server on|off). */
    public boolean enabled = true;
    /** Cada cuántos segundos se reparte amistad. */
    public int intervalSeconds = 60;
    /** Puntos de amistad que recibe CADA Pokémon en cada intervalo. */
    public int friendshipPerInterval = 5;
    /** Amistad máxima: los Pokémon que ya la alcanzaron se saltean (255 es el máximo de Cobblemon). */
    public int maxFriendship = 255;
    /** Aplicar a los Pokémon del equipo (party). */
    public boolean applyToParty = true;
    /** Aplicar a los Pokémon guardados en el PC. */
    public boolean applyToPC = false;
    /** UUID de jugadores que lo desactivaron para sí mismos (/autofriendship off). */
    public List<String> disabledPlayers = new ArrayList<>();

    public static AutoFriendshipConfig load() {
        AutoFriendshipConfig cfg = null;
        try {
            if (Files.exists(FILE)) {
                cfg = GSON.fromJson(Files.readString(FILE), AutoFriendshipConfig.class);
            }
        } catch (Exception e) {
            AutoFriendshipMod.LOGGER.error("[AutoFriendship] No se pudo leer la config, uso valores por defecto", e);
        }
        if (cfg == null) cfg = new AutoFriendshipConfig();
        if (cfg.disabledPlayers == null) cfg.disabledPlayers = new ArrayList<>();
        if (cfg.intervalSeconds < 1) cfg.intervalSeconds = 1;
        if (cfg.friendshipPerInterval < 0) cfg.friendshipPerInterval = 0;
        if (cfg.maxFriendship < 1) cfg.maxFriendship = 255;
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            AutoFriendshipMod.LOGGER.error("[AutoFriendship] No se pudo guardar la config", e);
        }
    }
}
