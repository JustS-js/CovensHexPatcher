package fun.justs.mixin.brewin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.api.transfer.v1.storage.TransferVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import umpaz.brewinandchewin.fabric.container.KegFluidTankFabric;

@Mixin(KegFluidTankFabric.class)
public abstract class KegFluidTankFabricMixin {
    @WrapOperation(method = "setAbstractedFluid", remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Lumpaz/brewinandchewin/fabric/container/KegFluidTankFabric;extract(Lnet/fabricmc/fabric/api/transfer/v1/storage/TransferVariant;JLnet/fabricmc/fabric/api/transfer/v1/transaction/TransactionContext;)J"))
    private long covenshexpatcher$skipBlank(KegFluidTankFabric tank, TransferVariant<?> variant, long amount, TransactionContext tx, Operation<Long> original) {
        return variant.isBlank() ? 0 : original.call(tank, variant, amount, tx);
    }
}
