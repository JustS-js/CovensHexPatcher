package fun.justs.mixin.elixirum;

import dev.obscuria.elixirum.common.alchemy.elixir.ElixirHolder;
import dev.obscuria.elixirum.server.ServerElixirumProfile;
import fun.justs.elixirum.ElixirumGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerElixirumProfile.class)
public abstract class ServerElixirumProfileMixin {
    @Inject(method = "addToCollection", at = @At("HEAD"), cancellable = true, remap = false)
    private void covenshexpatcher$limitAdd(ElixirHolder holder, CallbackInfoReturnable<Boolean> cir) {
        if (((ServerElixirumProfile) (Object) this).getCollection().size() >= ElixirumGuard.MAX_COLLECTION) {
            cir.setReturnValue(false);
            return;
        }
        ElixirumGuard.strip(holder);
    }

    @Inject(method = "updateInCollection", at = @At("HEAD"), remap = false)
    private void covenshexpatcher$stripUpdate(ElixirHolder holder, CallbackInfoReturnable<Boolean> cir) {
        ElixirumGuard.strip(holder);
    }
}
