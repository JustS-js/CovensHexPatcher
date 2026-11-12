package fun.justs.mixin.scriptor;

import com.ssblur.scriptor.helpers.targetable.ContainerTargetable;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(value = ContainerTargetable.class, remap = false)
public class ContainerTargetableMixin {
    @Inject(method = "getContainer", at = @At("RETURN"))
    private void covenshexpatcher$markChanged(CallbackInfoReturnable<Container> cir) {
        Container container = cir.getReturnValue();
        if (container != null) container.setChanged();
    }
}
