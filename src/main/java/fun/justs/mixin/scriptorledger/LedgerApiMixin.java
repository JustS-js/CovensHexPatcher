package fun.justs.mixin.scriptorledger;

import com.github.quiltservertools.ledger.actions.ActionType;
import fun.justs.scriptorledger.Audit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Built-in Ledger listeners use the queue directly, bypassing LedgerApi.logAction.
@Mixin(targets = "com.github.quiltservertools.ledger.database.ActionQueueService", remap = false)
public abstract class LedgerApiMixin {
    @Inject(method = "addToQueue", at = @At("HEAD"))
    private void scriptorledger$actor(ActionType action, CallbackInfoReturnable<Boolean> cir) {
        try { Audit.nativeAction(action); } catch (RuntimeException e) { Audit.error(e); }
    }
}
