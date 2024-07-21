package net.pontiscraft.Core.ranks;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.data.MainProfile;
import net.pontiscraft.Core.data.PlayerProfile;
import net.pontiscraft.Core.staff.punishments.Punishment;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class ChatListener implements Listener, ChatRenderer {

    private final PontisAPI api;
    public ChatListener(PontisAPI api) {
        this.api = api;
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        event.renderer(this);

        MainProfile profile = api.getProfileManager().getProfile(event.getPlayer());
        
        if (profile.getPlayerProfile().getLuckpermsUser() == null || (!profile.getPlayerProfile().isAllowedToChat() && profile.getPlayerProfile().getPunishment() == null)) {
            event.getPlayer().sendMessage(Component.text("An error occurred while attempting to load your chat-profile. Please try again and report to an administrator if it doesn't solve itself!").color(ColorManager.LIGHT_RED));
            event.setCancelled(true);
            return;
        }

        Punishment punishment = profile.getPlayerProfile().getPunishment();
        if (punishment != null && punishment.getActive()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(
                    Component.text("You are currently muted!")
                            .append(Component.text("\nReason: " + punishment.getReason()))
                            .append(Component.text("\nDuration: " + punishment.calculateDuration()))
                            .color(ColorManager.LIGHT_RED)
            );
        }
    }

    @Override
    public @NotNull Component render(@NotNull Player sender, @NotNull Component sourceDisplayName, @NotNull Component message, @NotNull Audience receiver) {
        PlayerProfile profile = api.getProfileManager().getProfile(sender).getPlayerProfile();

        Component messageFormat = Component.empty();
        if (!Objects.equals(profile.getStringPrefix(), ""))
            messageFormat = messageFormat.append(profile.getComponentPrefix()).append(Component.space());

        return messageFormat
                .append(profile.getDisplayNameComponent())
                .append(Component.text(": ").color(ColorManager.WHITE))
                .append(message);
    }
}
