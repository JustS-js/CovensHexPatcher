package fun.justs.mixin.trickster;

import dev.enjarai.trickster.net.LoadExampleSpellPacket;
import dev.enjarai.trickster.spell.SpellPart;
import fun.justs.trickster.TricksterGuard;
import io.wispforest.owo.network.ServerAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadExampleSpellPacket.class)
public abstract class LoadExampleSpellPacketMixin {
    @Shadow(remap = false) public abstract SpellPart spell();

    @Inject(method = "handleServer", remap = false, at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$validate(ServerAccess access, CallbackInfo ci) {
        String error = TricksterGuard.checkClientFragment(spell());
        if (error != null) {
            ci.cancel();
            TricksterGuard.LOG.warn("Example spell from {} rejected: {}", access.player().getScoreboardName(), error);
        }
    }
}
