package net.pontiscraft.Core.commands.staff.punishments;

import lombok.AllArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.staff.punishments.Punishment;
import net.pontiscraft.Core.utils.ColorManager;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@AllArgsConstructor
public class HistoryCommand implements CommandExecutor {
    private final PontisAPI api;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) return false;

        if (sender instanceof Player player) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
            this.api.getDatabaseManager().getPunishmentDocuments(target.getUniqueId(), (docs) -> {
                if (docs.isEmpty()) {
                    sender.sendMessage(Component.text("Could not find history for player " + target.getName()).color(ColorManager.NOT_ALLOWED));
                    return;
                }

                sender.sendMessage(Component.empty().append(Component.text("Showing history for: ").color(ColorManager.SECONDARY_PONTIS)).append(Component.text(target.getName()).color(ColorManager.WHITE)));
                for (Document doc : docs) {
                    Punishment pu = new Punishment(UUID.fromString(doc.getString("uuid"))).fromDocument(doc);

                    Component punishmentComponent = Component.empty()
                            .append(Component.text(pu.getReason()).color(ColorManager.YELLOW))
                            .append(Component.text(" - ").color(ColorManager.WHITE))
                            .append(Component.text(pu.isActive() ? pu.getTimeLeft() : pu.getInitialDuration()).color(ColorManager.YELLOW))
                            .append(Component.text(" - ").color(ColorManager.WHITE))
                            .append(Component.text(pu.getFollowedTrack().toString()).color(ColorManager.YELLOW))
                            .append(Component.text(" - ").color(ColorManager.WHITE))
                            .append(Component.empty().append(pu.isActive() ? Component.text("Active").color(ColorManager.GREEN) : Component.text("No longer active").color(ColorManager.LIGHT_RED)));

                    punishmentComponent = punishmentComponent.hoverEvent(HoverEvent.showText(Component.empty()
                            .append(Component.text("By: ").color(ColorManager.SECONDARY_PONTIS).append(Component.text(pu.getPunisherName()).color(ColorManager.WHITE)))
                            .append(Component.newline())
                            .append(Component.text("Track: ").color(ColorManager.YELLOW)).append(Component.text(pu.getFollowedTrack().toString().toLowerCase()).color(ColorManager.WHITE))
                            .append(Component.newline())
                            .append(Component.text("Type: ").color(ColorManager.YELLOW)).append(Component.text(pu.getType().toString().toLowerCase()).color(ColorManager.WHITE))
                            .append(Component.newline())
                            .append(Component.text("Start: ").color(ColorManager.YELLOW)).append(Component.text(pu.getStartDate().toString()).color(ColorManager.WHITE))
                            .append(Component.newline())
                            .append(Component.text("End: ").color(ColorManager.YELLOW)).append(Component.text(pu.getEndDate().toString()).color(ColorManager.WHITE))
                            .append(Component.newline())
                            .append(Component.text("Expiry: ").color(ColorManager.YELLOW)).append(Component.text(pu.getExpiryDate().toString()).color(ColorManager.WHITE))
                    ));

                    punishmentComponent = punishmentComponent.clickEvent(ClickEvent.suggestCommand("/editpunishment " + pu.getId().toString()));

                    sender.sendMessage(punishmentComponent);
                }

                sender.sendMessage(Component.text("Click any punishment to edit them.").color(ColorManager.GREEN));
            });

            return true;
        }

        return false;
    }
}
