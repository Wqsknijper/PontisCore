package net.pontiscraft.Core.utils;

import net.kyori.adventure.text.format.TextColor;

public interface ColorManager {

    TextColor MAIN_PONTIS = c("#03fc0b");
    TextColor SECONDARY_PONTIS = c("#33a7ff");
    TextColor LIGHT_RED = c("#ff474c");
    TextColor NOT_ALLOWED = LIGHT_RED;
    TextColor YELLOW = c("#ecf005");
    TextColor RED = c("#f00505");
    TextColor BLUE = c("#054bf0");
    TextColor ORANGE = c("#f0b505");
    TextColor GREEN = c("#09f005");
    TextColor WHITE = c("#ffffff");
    TextColor GRAY = c("#adadad");

    private static TextColor c(String hex) {
        return TextColor.fromHexString(hex);
    }

}
