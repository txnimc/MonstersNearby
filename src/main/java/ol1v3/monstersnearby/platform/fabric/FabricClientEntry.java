package ol1v3.monstersnearby.platform.fabric;

//? fabric {
import ol1v3.monstersnearby.MonstersNearbyClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MonstersNearbyClient.init();
    }
}
//?}
