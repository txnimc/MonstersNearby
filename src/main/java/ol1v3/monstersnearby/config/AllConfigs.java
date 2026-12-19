package ol1v3.monstersnearby.config;

import ol1v3.monstersnearby.MonstersNearby;
import toni.lib.config.ConfigBase;
import toni.lib.config.ConfigType;

/** config/monstersnearby-client.toml, read and written by TxniLib's ConfigBase. */
public final class AllConfigs {
    private static CClient client;

    private AllConfigs() {
    }

    public static CClient client() {
        return client;
    }

    public static void register() {
        if (client == null) client = ConfigBase.register(MonstersNearby.MOD_ID, ConfigType.CLIENT, CClient::new);
    }
}
