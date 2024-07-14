package net.pontiscraft.Core.server;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Getter
@Accessors(fluent = true)
public class ServerSettings {

    private boolean teleportToLobbyOnJoinSetting = false;
    private boolean playerTakesDamageSetting = true;
    private boolean allowInteractionsSetting = false;

    private ServerType serverType = ServerType.SERVER;

    public enum ServerType {
        GAME,
        SERVER;
    }

}
