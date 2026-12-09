package com.autofriendship;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class AutoFriendshipCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("autofriendship")
                .executes(ctx -> status(ctx.getSource()))
                .then(Commands.literal("status").executes(ctx -> status(ctx.getSource())))
                .then(Commands.literal("on").executes(ctx -> setSelf(ctx.getSource(), true)))
                .then(Commands.literal("off").executes(ctx -> setSelf(ctx.getSource(), false)))
                .then(Commands.literal("reload").requires(s -> s.hasPermission(2))
                        .executes(ctx -> {
                            AutoFriendshipMod.config = AutoFriendshipConfig.load();
                            ctx.getSource().sendSuccess(() -> Component.literal("[AutoFriendship] Config recargada."), true);
                            return 1;
                        }))
                .then(Commands.literal("server").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("on").executes(ctx -> setServer(ctx.getSource(), true)))
                        .then(Commands.literal("off").executes(ctx -> setServer(ctx.getSource(), false)))));
    }

    private static int status(CommandSourceStack src) {
        AutoFriendshipConfig c = AutoFriendshipMod.config;
        boolean self = true;
        if (src.getEntity() != null) {
            self = !c.disabledPlayers.contains(src.getEntity().getUUID().toString());
        }
        String msg = "[AutoFriendship] Servidor: " + (c.enabled ? "ACTIVO" : "DESACTIVADO")
                + " | Tú: " + (self ? "activo" : "desactivado")
                + " | +" + c.friendshipPerInterval + " de amistad cada " + c.intervalSeconds + " s por Pokémon"
                + " | Party: " + c.applyToParty + ", PC: " + c.applyToPC;
        src.sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    private static int setSelf(CommandSourceStack src, boolean on) throws CommandSyntaxException {
        String id = src.getPlayerOrException().getUUID().toString();
        if (on) AutoFriendshipMod.config.disabledPlayers.remove(id);
        else if (!AutoFriendshipMod.config.disabledPlayers.contains(id)) AutoFriendshipMod.config.disabledPlayers.add(id);
        AutoFriendshipMod.config.save();
        src.sendSuccess(() -> Component.literal("[AutoFriendship] Para ti: " + (on ? "ACTIVADO" : "DESACTIVADO")), false);
        return 1;
    }

    private static int setServer(CommandSourceStack src, boolean on) {
        AutoFriendshipMod.config.enabled = on;
        AutoFriendshipMod.config.save();
        src.sendSuccess(() -> Component.literal("[AutoFriendship] Sistema global: " + (on ? "ACTIVADO" : "DESACTIVADO")), true);
        return 1;
    }
}
