package net.pontiscraft.Core.game.scoreboard;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class CustomScoreboardManager {

    @Getter private final Map<Player, FastBoard> boards = new HashMap<>();
    private final PontisCore core;
    public CustomScoreboardManager(PontisCore core) {
        this.core = core;
    }

    public FastBoard createBoard(Player player) {
        FastBoard board = new FastBoard(player);

        board.updateTitle(Component.text("Pontis").color(ColorManager.MAIN_PONTIS).decorate(TextDecoration.BOLD));

        this.boards.put(player, board);

        return board;
    }



}
