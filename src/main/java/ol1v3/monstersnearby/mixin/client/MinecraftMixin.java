package ol1v3.monstersnearby.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import ol1v3.monstersnearby.client.SleepWatch;
import ol1v3.monstersnearby.config.AllConfigs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The outline is the game's own glowing outline, switched on for the monsters on this client only: they get no
 * Glowing effect and the server knows nothing of it. The tick only ends outlines whose time is up.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void monstersnearby$tick(CallbackInfo ci) {
        SleepWatch.tick((Minecraft) (Object) this);
    }

    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void monstersnearby$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (SleepWatch.isHighlighted(entity) && AllConfigs.client().highlight.get()) cir.setReturnValue(true);
    }
}
