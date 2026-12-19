package ol1v3.monstersnearby.mixin.client;

import net.minecraft.world.entity.Entity;
import ol1v3.monstersnearby.client.SleepWatch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The outline color of a monster that keeps the player awake, unless a scoreboard team already gives it one. */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void monstersnearby$outlineColor(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity) (Object) this;
        if (self.getTeam() == null && self.level() instanceof net.minecraft.client.multiplayer.ClientLevel && SleepWatch.isHighlighted(self))
            cir.setReturnValue(SleepWatch.highlightColor());
    }
}
