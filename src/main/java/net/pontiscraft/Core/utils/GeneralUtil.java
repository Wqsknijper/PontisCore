package net.pontiscraft.Core.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.data.PlayerProfile;
import org.bukkit.entity.Player;

public class GeneralUtil {

    public static void sendPrivateMessage(Player sender, Player receiver, String message) {
        sender.sendMessage(privateMessageComponent(receiver, message, false));
        receiver.sendMessage(privateMessageComponent(sender, message, true));

        PlayerProfile senderProfile = PontisAPI.getPontisAPI().getProfileManager().getProfile(sender).getPlayerProfile();
        PlayerProfile receiverProfile = PontisAPI.getPontisAPI().getProfileManager().getProfile(receiver).getPlayerProfile();

        senderProfile.setLastMessaged(receiver);
        receiverProfile.setLastMessaged(sender);
    }

    public static Component privateMessageComponent(Player player, String message, boolean receiver) {
        Component comp = Component.empty().append(Component.text("[MSG]").color(ColorManager.ORANGE).decorate(TextDecoration.BOLD).append(Component.space()));

        PlayerProfile playerProfile = PontisAPI.getPontisAPI().getProfileManager().getProfile(player).getPlayerProfile();

        if (receiver)
            comp = comp.append(Component.text(player.getName()).color(playerProfile.getDisplayNameRankColor()))
                            .append(Component.space())
                            .append(Component.text("->").color(ColorManager.WHITE))
                            .append(Component.space())
                            .append(Component.text("you").color(ColorManager.GRAY));

        else
            comp = comp.append(Component.text("You").color(ColorManager.GRAY))
                    .append(Component.space())
                    .append(Component.text("->").color(ColorManager.WHITE))
                    .append(Component.space())
                    .append(Component.text(player.getName()).color(playerProfile.getDisplayNameRankColor()));

        return comp
                .append(Component.text(":").color(ColorManager.WHITE))
                .append(Component.space())
                .append(Component.text(message).color(ColorManager.GRAY));
    }

}
