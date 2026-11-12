package fun.justs.mixin.enchanted;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.favouriteless.enchanted.api.curses.Curse;
import net.favouriteless.enchanted.common.enchanted.curses.CurseInstanceImpl;
import net.minecraft.server.level.ServerLevel;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(value = CurseInstanceImpl.class, remap = false)
public abstract class CurseInstanceImplMixin {
    @Shadow private int level;
    @Shadow private long age;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void covenshexpatcher$assign(Curse curse, UUID target, int level, long age, CallbackInfo ci) {
        this.level = level;
        this.age = age;
    }

    @Redirect(method = "tick", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, ordinal = 1,
            target = "Lnet/favouriteless/enchanted/common/enchanted/curses/CurseInstanceImpl;age:J"))
    private void covenshexpatcher$singleAgeStep(CurseInstanceImpl self, long value) {
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/favouriteless/enchanted/common/util/RandomUtils;nextLong(JJ)J"))
    private long covenshexpatcher$orderedBounds(long lower, long upper, Operation<Long> original) {
        long lo = Math.min(lower, upper);
        return original.call(lo, Math.max(Math.max(lower, upper), lo + 1));
    }
}
