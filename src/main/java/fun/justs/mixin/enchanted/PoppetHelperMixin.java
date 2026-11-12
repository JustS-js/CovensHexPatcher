package fun.justs.mixin.enchanted;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.favouriteless.enchanted.common.enchanted.poppet.PoppetHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(PoppetHelper.class)
public abstract class PoppetHelperMixin {
    @WrapOperation(method = "tryTriggerCarried", remap = false,
            at = @At(value = "INVOKE", target = "Ljava/util/function/Predicate;test(Ljava/lang/Object;)Z", remap = false))
    private static boolean covenshexpatcher$boundFirst(Predicate<Object> predicate, Object stack, Operation<Boolean> original,
                                                     @Local(argsOnly = true) ServerPlayer player) {
        return PoppetHelper.isBoundTo((ItemStack) stack, player) && original.call(predicate, stack);
    }

    @Inject(method = "tryUseVoodoo", remap = false, cancellable = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;serverLevel()Lnet/minecraft/server/level/ServerLevel;"))
    private static void covenshexpatcher$noAttacker(ServerPlayer attacker, ServerPlayer target, CallbackInfoReturnable<Boolean> cir) {
        if (attacker == null) cir.setReturnValue(false);
    }
}
