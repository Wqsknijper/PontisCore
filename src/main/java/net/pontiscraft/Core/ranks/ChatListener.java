package net.pontiscraft.Core.ranks;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.data.PlayerProfile;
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
        
        if (api.getSpigotCore().getLuckPermsAPI().getUserManager().getUser(event.getPlayer().getUniqueId()) == null) {
            event.getPlayer().sendMessage(Component.text("An error occurred while attempting to load your chat-profile. Please try again and report to an administrator if it doesn't solve itself!").color(ColorManager.LIGHT_RED));
            event.setCancelled(true);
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
