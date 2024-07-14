package net.pontiscraft.Core.events;

import lombok.Getter;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class NPCClickEvent extends Event {
    private static final HandlerList handlers = new HandlerList();

    @Getter private final Player clicker;
    @Getter private final NPC clickedNPC;
    public NPCClickEvent(Player clicker, NPC clickedNPC) {
        this.clicker = clicker;
        this.clickedNPC = clickedNPC;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return handlers;
    }
}
