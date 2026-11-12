package fun.justs.mixin.trickster;

import dev.enjarai.trickster.net.EchoSendClipboardPacket;
import dev.enjarai.trickster.spell.Fragment;
import fun.justs.trickster.TricksterGuard;
import io.wispforest.owo.network.ServerAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(EchoSendClipboardPacket.class)
public abstract class EchoSendClipboardPacketMixin {
    @Shadow(remap = false) public abstract UUID uuid();
    @Shadow(remap = false) public abstract Fragment fragment();

    @Inject(method = "handleServer", remap = false, at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$requested(ServerAccess access, CallbackInfo ci) {
        if (!TricksterGuard.clipboardAnswer(access.player(), uuid())) {
            ci.cancel();
            return;
        }
        String error = TricksterGuard.checkClientFragment(fragment());
        if (error != null) {
            ci.cancel();
            TricksterGuard.LOG.warn("Clipboard value from {} rejected: {}", access.player().getScoreboardName(), error);
        }
    }
}
