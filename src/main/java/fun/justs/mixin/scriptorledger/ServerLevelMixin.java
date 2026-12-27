package fun.justs.mixin.scriptorledger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fun.justs.scriptorledger.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void scriptorledger$spawn(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Audit.spawned(entity);
    }
    @WrapMethod(method = "tickNonPassenger")
    private void scriptorledger$tick(Entity entity, Operation<Void> original) {
        Provenance provenance = ((TaggedEntity) entity).scriptorledger$provenance();
        if (provenance == null) { original.call(entity); return; }
        try (Audit.Scope ignored = new Audit.Scope(provenance)) { original.call(entity); }
    }
}
