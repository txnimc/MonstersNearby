package ol1v3.monstersnearby;

import ol1v3.monstersnearby.config.AllConfigs;

/** Client-only setup, called by each loader's client entry after {@link MonstersNearby#init}. Never runs on a dedicated server. */
public final class MonstersNearbyClient {
    private MonstersNearbyClient() {
    }

    public static void init() {
        AllConfigs.register();
        MonstersNearby.LOG.info("{} client ready", MonstersNearby.NAME);
    }
}
