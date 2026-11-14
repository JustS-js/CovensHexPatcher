package fun.justs.mixin.brewin;

import fun.justs.brewin.BrewinGuard;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import umpaz.brewinandchewin.common.network.serverbound.JEITransferKegRecipeServerboundPacket;

@Mixin(JEITransferKegRecipeServerboundPacket.class)
public abstract class JEITransferKegRecipeServerboundPacketMixin {
    @Inject(method = "lambda$handle$0", at = @At("HEAD"), cancellable = true, remap = false)
    private void covenshexpatcher$checkSlots(ServerPlayer sender, CallbackInfo ci) {
        JEITransferKegRecipeServerboundPacket self = (JEITransferKegRecipeServerboundPacket) (Object) this;
        if (!BrewinGuard.validJeiTransfer(sender, self.resultSlots(), self.fluidSlots(), self.emptyingSlots(),
                self.craftingSlots(), self.inventorySlots())) {
            ci.cancel();
        }
    }
}
