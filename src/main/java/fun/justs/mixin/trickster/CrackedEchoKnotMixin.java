package fun.justs.mixin.trickster;

import dev.enjarai.trickster.item.KnotItem;
import fun.justs.trickster.TricksterGuard;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(KnotItem.CrackedEcho.class)
public abstract class CrackedEchoKnotMixin {
    @Inject(method = "lambda$messageListenBehavior$0", remap = false, at = @At("HEAD"))
    private static void covenshexpatcher$request(UUID channel, ServerPlayer player, CallbackInfo ci) {
        TricksterGuard.clipboardRequested(player, channel);
    }
}
