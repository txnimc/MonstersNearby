package ol1v3.monstersnearby.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ol1v3.monstersnearby.config.AllConfigs;
import ol1v3.monstersnearby.config.CClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Client-side answer to "You may not rest now; there are monsters nearby". When the server sends that message, the
 * monsters this client knows of in the box the server just searched (8 blocks around the bed, 5 up and down) get the
 * outline for a few seconds, and the message names them. Nothing is sent to or needed from the server, so it works on
 * any server, vanilla included.
 */
public final class SleepWatch {
    /** The message of Player.BedSleepingProblem.NOT_SAFE, the same key on every version. */
    public static final String NOT_SAFE = "block.minecraft.bed.not_safe";

    /** Outlined monsters and the client tick their outline ends at. */
    private static final Map<UUID, Long> highlighted = new HashMap<>();

    private static long ticks;
    private static ClientLevel lastLevel;

    // for the playtest checks
    public static int refusals;
    public static String lastMessage = "";

    private SleepWatch() {
    }

    public static void tick(Minecraft minecraft) {
        ticks++;
        if (minecraft.level != lastLevel) {
            lastLevel = minecraft.level;
            highlighted.clear();
        }
        if (!highlighted.isEmpty()) highlighted.values().removeIf(end -> end <= ticks);
    }

    public static boolean isNotSafe(Component message) {
        return message != null && message.getContents() instanceof TranslatableContents contents && NOT_SAFE.equals(contents.getKey());
    }

    /**
     * Called when the "monsters nearby" message arrives. Outlines the monsters and returns the message to show in its
     * place, or null to leave the game's own message alone.
     */
    public static Component onRefused(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level == null || player == null) return null;
        CClient config = AllConfigs.client();

        List<Monster> monsters = level.getEntitiesOfClass(Monster.class, searchBox(minecraft, level, player),
            monster -> monster.isAlive() && keepsAwake(monster));
        refusals++;
        lastMessage = "";
        if (monsters.isEmpty()) return null;

        if (config.highlight.get()) {
            long end = ticks + config.highlightSeconds.get() * 20L;
            for (Monster monster : monsters) highlighted.put(monster.getUUID(), end);
        }
        if (!config.message.get()) return null;
        Component message = describe(monsters, config.messageKinds.get());
        lastMessage = message.getString();
        return message;
    }

    /** The box ServerPlayer.startSleepInBed searches: 8 blocks to each side of the bed's head, 5 up and down. */
    private static AABB searchBox(Minecraft minecraft, ClientLevel level, LocalPlayer player) {
        BlockPos pos = player.blockPosition();
        if (minecraft.hitResult instanceof BlockHitResult hit) {
            BlockState state = level.getBlockState(hit.getBlockPos());
            if (state.getBlock() instanceof BedBlock) {
                pos = hit.getBlockPos();
                if (state.getValue(BedBlock.PART) != BedPart.HEAD) pos = pos.relative(state.getValue(BedBlock.FACING));
            }
        }
        Vec3 center = Vec3.atBottomCenterOf(pos);
        return new AABB(center.x - 8, center.y - 5, center.z - 8, center.x + 8, center.y + 5, center.z + 8);
    }

    /**
     * Monster.isPreventingPlayerRest as far as a client can tell: every monster counts, except a zombified piglin that
     * is not attacking (the server asks whether it is angry at this player, which is not sent to clients).
     */
    private static boolean keepsAwake(Monster monster) {
        return !"entity.minecraft.zombified_piglin".equals(monster.getType().getDescriptionId()) || ((Mob) monster).isAggressive();
    }

    /** "You may not rest now; nearby: Zombie x2, Creeper +3 more", most numerous kind first. */
    private static Component describe(List<Monster> monsters, int kinds) {
        Map<EntityType<?>, Integer> counts = new LinkedHashMap<>();
        for (Monster monster : monsters) counts.merge(monster.getType(), 1, Integer::sum);
        List<Map.Entry<EntityType<?>, Integer>> sorted = new ArrayList<>(counts.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());

        MutableComponent list = Component.empty();
        int named = 0, namedMonsters = 0;
        for (Map.Entry<EntityType<?>, Integer> entry : sorted) {
            if (named == kinds) break;
            if (named > 0) list.append(", ");
            Component name = entry.getKey().getDescription();
            list.append(entry.getValue() == 1 ? name : Component.translatable("monstersnearby.entry.many", name, entry.getValue()));
            named++;
            namedMonsters += entry.getValue();
        }
        int rest = monsters.size() - namedMonsters;
        if (rest > 0) list.append(" ").append(Component.translatable("monstersnearby.more", rest));
        return Component.translatable("monstersnearby.message", list);
    }

    public static boolean isHighlighted(Entity entity) {
        return !highlighted.isEmpty() && highlighted.containsKey(entity.getUUID());
    }

    public static int highlightColor() {
        String value = AllConfigs.client().highlightColor.get().trim();
        if (value.startsWith("#")) value = value.substring(1);
        try {
            return Integer.parseInt(value, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return 0xFF5555;
        }
    }

    // playtest hooks
    public static int highlightedCount() {
        return highlighted.size();
    }

    public static void forget() {
        highlighted.clear();
        refusals = 0;
        lastMessage = "";
    }
}
