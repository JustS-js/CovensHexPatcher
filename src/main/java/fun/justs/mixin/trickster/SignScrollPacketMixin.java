package fun.justs.mixin.trickster;

import dev.enjarai.trickster.net.SignScrollPacket;
import fun.justs.trickster.TricksterGuard;
import io.wispforest.owo.network.ServerAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SignScrollPacket.class)
public abstract class SignScrollPacketMixin {
    @Shadow(remap = false) public abstract String name();

    @Inject(method = "handleServer", remap = false, at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$length(ServerAccess access, CallbackInfo ci) {
        if (name() == null || name().length() > TricksterGuard.MAX_SCROLL_NAME) ci.cancel();
    }
}
