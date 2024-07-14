package net.pontiscraft.Core.listeners;

import net.citizensnpcs.api.event.NPCLeftClickEvent;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import net.pontiscraft.Core.events.NPCClickEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class NPCClickListener implements Listener {

    @EventHandler
    public void onNPCRightClick(NPCRightClickEvent event) {
        new NPCClickEvent(event.getClicker(), event.getNPC()).callEvent();
    }

    @EventHandler
    public void onNPCLeftClick(NPCLeftClickEvent event) {
        new NPCClickEvent(event.getClicker(), event.getNPC()).callEvent();
    }

}
