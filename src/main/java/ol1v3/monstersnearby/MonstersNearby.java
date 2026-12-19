package ol1v3.monstersnearby;

import ol1v3.monstersnearby.platform.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entry point. Every loader's entry class (platform/<loader>) calls {@link #init} first, on the client and on
 * a dedicated server. Keep loader-specific code out of here: ask {@link Platform#get()} for what differs.
 */
public final class MonstersNearby {
    public static final String MOD_ID = "monstersnearby";
    public static final String NAME = "Monsters Nearby";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    private MonstersNearby() {
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        LOG.info("{} loaded on {}", NAME, platform.loader());
    }
}
