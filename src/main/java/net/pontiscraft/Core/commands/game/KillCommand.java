package net.pontiscraft.Core.commands.game;

import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.data.GameProfile;
import net.pontiscraft.Core.game.GameManager;
import net.pontiscraft.Core.server.ServerSettings;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class KillCommand implements CommandExecutor {

    private final PontisAPI api;
    public KillCommand(PontisCore plugin) {
        api = plugin.getPontisAPI();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player) {
            GameManager gm = api.getGameManager();
            if (api.getServerManager().getServerSettings().serverType() == ServerSettings.ServerType.GAME && gm.getGameSettings().isAllowKillCommand()) {
                GameProfile senderProfile = api.getProfileManager().getProfile((Player) commandSender).getGameProfile();
                if (senderProfile.isInGame() && !senderProfile.isInCombat()) {
                    gm.teleportToLobby((Player) commandSender);
                    commandSender.sendMessage(Component.text("Sending you to spawn...").color(ColorManager.SECONDARY_PONTIS));
                    return true;
                }
            }
        }

        commandSender.sendMessage(Component.text("You may not use this command right now.").color(ColorManager.NOT_ALLOWED));
        return true;
    }
}
