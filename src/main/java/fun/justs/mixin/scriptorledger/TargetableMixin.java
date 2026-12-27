package fun.justs.mixin.scriptorledger;

import com.ssblur.scriptor.helpers.targetable.Targetable;
import fun.justs.scriptorledger.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Targetable.class, remap = false)
public abstract class TargetableMixin implements TaggedTarget {
    @Unique private Origin scriptorledger$origin;
    @Override public Origin scriptorledger$origin() { return scriptorledger$origin; }
    @Override public void scriptorledger$origin(Origin origin) { scriptorledger$origin = origin; }
    @Inject(method = "simpleCopy", at = @At("RETURN"))
    private void scriptorledger$copy(CallbackInfoReturnable<Targetable> cir) {
        if (scriptorledger$origin != null) Origin.tag(cir.getReturnValue(), scriptorledger$origin);
    }
}
