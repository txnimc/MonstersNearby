package ol1v3.monstersnearby.config;

import toni.lib.config.ConfigBase;

public class CClient extends ConfigBase {

    public final ConfigBool highlight = b(true, "Highlight",
        "Outline the monsters that keep you from sleeping, so you can see them through walls. Only you see the outline.");
    public final ConfigInt highlightSeconds = i(10, 1, 120, "Highlight Seconds", "How long the monsters stay outlined.");
    public final ConfigString highlightColor = s("#FF5555", "Highlight Color", "Color of the outline, as #RRGGBB.");

    public final ConfigBool message = b(true, "Message",
        "Name the monsters in the message above the hotbar, instead of only saying that there are monsters nearby.");
    public final ConfigInt messageKinds = i(3, 1, 8, "Message Kinds",
        "How many kinds of monster the message names before it sums up the rest.");

    @Override
    public String getName() {
        return "client";
    }
}
