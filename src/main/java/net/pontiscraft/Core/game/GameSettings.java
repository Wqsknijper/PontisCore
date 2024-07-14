package net.pontiscraft.Core.game;

import lombok.Getter;
import lombok.Setter;
import net.pontiscraft.Core.server.ServerSettings;

@Setter
@Getter
public class GameSettings extends ServerSettings {

    private boolean hasSpawnsSetting = false;
    private boolean hasRandomSpawns = false;

    private boolean killOnVoidSetting = true;

    private int playerDamageMultiplier = 1;
    private boolean fallDamageSetting = false;

    private long blockDecaySetting = 10 * 20;

    private long combatTimer = 20000;

    private boolean allowHunger = false;
    private boolean allowDrops = false;

    private int maxBuildDistanceFromCenter = 75;
    private int maxBuildHeight = 100;

    private boolean allowKillCommand = true;

    private int randomSpawnsRangeStart = 0;
    private int randomSpawnsRangeEnd = 50;
    private int randomSpawnsRangeAmount = 50;

    private int maxSpawnHeight = 80;
}