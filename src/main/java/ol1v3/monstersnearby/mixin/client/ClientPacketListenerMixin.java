package ol1v3.monstersnearby.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import ol1v3.monstersnearby.client.SleepWatch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A bed's refusal reaches the client as a system chat packet for the line above the hotbar. The tail of the handler
 * only runs on the client thread, after the game has shown its own message, which is then replaced.
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleSystemChat", at = @At("TAIL"))
    private void monstersnearby$bedRefused(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        if (!packet.overlay() || !SleepWatch.isNotSafe(packet.content())) return;
        Minecraft minecraft = Minecraft.getInstance();
        Component message = SleepWatch.onRefused(minecraft);
        if (message == null) return;
        //? if >=26.4 {
        minecraft.gui.hud.setOverlayMessage(message, false);
        //?} else {
        /*minecraft.gui.setOverlayMessage(message, false);
        *///?}
    }
}
