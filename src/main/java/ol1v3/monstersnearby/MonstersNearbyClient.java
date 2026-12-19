package ol1v3.monstersnearby;


/** Client-only setup, called by each loader's client entry after {@link MonstersNearby#init}. Never runs on a dedicated server. */
public final class MonstersNearbyClient {
    private MonstersNearbyClient() {
    }

    public static void init() {
        MonstersNearby.LOG.info("{} client ready", MonstersNearby.NAME);
    }
}
