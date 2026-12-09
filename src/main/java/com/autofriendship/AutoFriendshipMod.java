package com.autofriendship;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class AutoFriendshipMod implements ModInitializer {
    public static final String MOD_ID = "autofriendship";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static AutoFriendshipConfig config;
    private int tickCounter = 0;

    @Override
    public void onInitialize() {
        config = AutoFriendshipConfig.load();
        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> AutoFriendshipCommand.register(dispatcher));
        LOGGER.info("[AutoFriendship] Cargado: +{} de amistad cada {} s", config.friendshipPerInterval, config.intervalSeconds);
    }

    private void onServerTick(MinecraftServer server) {
        if (!config.enabled) return;
        tickCounter++;
        if (tickCounter < config.intervalSeconds * 20) return;
        tickCounter = 0;

        for (ServerPlayer player : new ArrayList<>(server.getPlayerList().getPlayers())) {
            if (config.disabledPlayers.contains(player.getUUID().toString())) continue;
            try {
                grantFriendship(player);
            } catch (Throwable t) {
                // Nunca tumbar el servidor por un error de este mod
                LOGGER.error("[AutoFriendship] Error dando amistad a {}", player.getGameProfile().getName(), t);
            }
        }
    }

    /** Solo recorre el party y el PC del propio jugador: nunca entidades salvajes ni de otros jugadores. */
    private void grantFriendship(ServerPlayer player) {
        if (config.friendshipPerInterval <= 0) return;
        List<Pokemon> targets = new ArrayList<>();
        if (config.applyToParty) {
            for (Pokemon p : Cobblemon.INSTANCE.getStorage().getParty(player)) targets.add(p);
        }
        if (config.applyToPC) {
            for (Pokemon p : Cobblemon.INSTANCE.getStorage().getPC(player)) targets.add(p);
        }
        for (Pokemon pokemon : targets) {
            if (pokemon.getFriendship() >= config.maxFriendship) continue;
            // Cobblemon aplica sus propias reglas (límite máximo, Campana Alivio, etc.)
            pokemon.incrementFriendship(config.friendshipPerInterval, true);
        }
    }
}
