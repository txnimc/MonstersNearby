package ol1v3.monstersnearby.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import ol1v3.comparator.api.CheckSet;
import ol1v3.monstersnearby.client.SleepWatch;
import ol1v3.monstersnearby.config.AllConfigs;

/**
 * Monsters Nearby's playtest checks (`java <name> [argument]` in dev/playtest scripts). Only part of dev runs, never
 * of the release jar. They read what SleepWatch keeps and ask the game itself which entities are drawn outlined.
 */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        // how often a bed refused the player with monsters found, since the last sleep_reset
        ol1v3.comparator.api.Checks.registerWithArgument("sleep_refused", arg -> ol1v3.comparator.api.Checks.equal(
            "refused", Integer.parseInt(arg.trim()), SleepWatch.refusals));
        // how many entities the game draws with the outline, all in the configured color
        ol1v3.comparator.api.Checks.registerWithArgument("sleep_outlined", arg -> {
            Minecraft minecraft = Minecraft.getInstance();
            int outlined = 0, colored = 0;
            StringBuilder names = new StringBuilder();
            for (Entity entity : minecraft.level.entitiesForRendering()) {
                if (!minecraft.shouldEntityAppearGlowing(entity)) continue;
                outlined++;
                if (entity.getTeamColor() == SleepWatch.highlightColor()) colored++;
                names.append(' ').append(entity.getType().getDescription().getString());
            }
            int expected = Integer.parseInt(arg.trim());
            return ol1v3.comparator.api.Checks.result(outlined == expected && colored == expected,
                outlined + " outlined, " + colored + " in the outline color:" + names);
        });
        // the message shown in place of the game's own (the multiplication sign written as x); no argument: the game's own message was left alone
        ol1v3.comparator.api.Checks.registerWithArgument("sleep_message", arg -> ol1v3.comparator.api.Checks.result(
            ascii(SleepWatch.lastMessage).equals(arg.trim()), "message '" + ascii(SleepWatch.lastMessage) + "'"));
        ol1v3.comparator.api.Checks.register("sleep_message_vanilla", () -> ol1v3.comparator.api.Checks.result(
            SleepWatch.lastMessage.isEmpty(), "message '" + SleepWatch.lastMessage + "'"));
        ol1v3.comparator.api.Checks.register("sleep_sleeping", () -> ol1v3.comparator.api.Checks.result(
            Minecraft.getInstance().player.isSleeping(), "sleeping " + Minecraft.getInstance().player.isSleeping()));
        // forgets outlines and counters and sets Highlight Seconds (in memory only)
        ol1v3.comparator.api.Checks.registerWithArgument("sleep_reset", arg -> {
            SleepWatch.forget();
            AllConfigs.client().highlightSeconds.set(Integer.parseInt(arg.trim()));
            return ol1v3.comparator.api.Checks.result(true, "highlight seconds " + arg.trim());
        });
        ol1v3.comparator.api.Checks.registerWithArgument("sleep_message_option", arg -> {
            AllConfigs.client().message.set(arg.trim().equals("on"));
            return ol1v3.comparator.api.Checks.result(true, "message " + arg.trim());
        });
    }

    /** The message with every character outside ASCII (the multiplication sign) written as x. */
    private static String ascii(String text) {
        StringBuilder out = new StringBuilder();
        for (char c : text.toCharArray()) out.append(c < 128 ? c : 'x');
        return out.toString();
    }
}
