package net.pontiscraft.Core.commands.staff.punishments;

import lombok.AllArgsConstructor;
import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.staff.punishments.PunishmentTrack;
import net.pontiscraft.Core.staff.punishments.TrackPunishment;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

@AllArgsConstructor
public class GetTrackCommand implements CommandExecutor {

    private final PontisAPI api;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) return false;

        Optional<PunishmentTrack> track = PunishmentTrack.fromString(args[0]);
        if (track.isEmpty()) return false;

        sender.sendMessage(Component.text("Showing track for:").color(ColorManager.SECONDARY_PONTIS).append(Component.space()).append(Component.text(track.get().toString()).color(ColorManager.WHITE)));
        Component puTrack = Component.empty();

        int index = 1;
        for (TrackPunishment pu : track.get().getPunishments()) {
            puTrack = puTrack.append(Component.text(pu.duration().toSeconds() == -1 ? "permanent" : pu.duration().toDays() + "d").append(Component.space()).append(Component.text(pu.type().toString().toLowerCase())).color(ColorManager.YELLOW)).append(Component.text(index == track.get().getPunishments().length ? "" : " -> ").color(ColorManager.WHITE));
            index++;
        }

        sender.sendMessage(puTrack);
        return true;
    }
}
