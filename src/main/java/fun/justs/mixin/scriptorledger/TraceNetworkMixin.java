package fun.justs.mixin.scriptorledger;

import com.ssblur.scriptor.helpers.targetable.Targetable;
import com.ssblur.scriptor.network.server.TraceNetwork;
import fun.justs.scriptorledger.Audit;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

/** Keep attribution across the actual asynchronous client target response. */
@Mixin(value = TraceNetwork.class, remap = false)
public abstract class TraceNetworkMixin {
    @ModifyVariable(method = "requestTraceData", at = @At("HEAD"), argsOnly = true)
    private Function1<? super Targetable, Unit> scriptorledger$trace(Function1<? super Targetable, Unit> callback) {
        TraceNetwork.TraceCallback wrapped = Audit.carry(target -> callback.invoke(target));
        return target -> { wrapped.run(target); return Unit.INSTANCE; };
    }
    @ModifyVariable(method = "requestExtendedTraceData", at = @At("HEAD"), argsOnly = true)
    private TraceNetwork.TraceCallback scriptorledger$extended(TraceNetwork.TraceCallback callback) {
        return Audit.carry(callback);
    }
}
