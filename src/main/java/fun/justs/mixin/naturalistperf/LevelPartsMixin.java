package fun.justs.mixin.naturalistperf;

import com.crispytwig.naturalist.world.entity.MobPart;
import fun.justs.naturalistperf.PartIndexAccess;
import fun.justs.naturalistperf.SpatialIndex;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;
import java.util.function.Predicate;

// Applied after Naturalist (priority 1000): target its merged handler, without cancelling
// Level.getEntities or skipping any other mod's RETURN injections.
@Mixin(value = Level.class, priority = 900)
public abstract class LevelPartsMixin implements PartIndexAccess {
    @Unique private final SpatialIndex<MobPart> naturalistperf$parts = new SpatialIndex<>();

    @Override public SpatialIndex<MobPart> naturalistperf$index() { return naturalistperf$parts; }

    @Inject(method = "naturalist$addMobPart", at = @At("RETURN"), remap = false)
    private void naturalistperf$add(MobPart part, CallbackInfo ci) {
        if (((Level) (Object) this).isClientSide) return;
        naturalistperf$parts.add(part, PartIndexAccess.bounds(part.getBoundingBox()));
    }

    @Inject(method = "naturalist$removeMobPart", at = @At("RETURN"), remap = false)
    private void naturalistperf$remove(MobPart part, CallbackInfo ci) {
        if (((Level) (Object) this).isClientSide) return;
        naturalistperf$parts.remove(part);
    }

    @Inject(method = "@naturalistperf:parts", at = @At("HEAD"),
        cancellable = true, remap = false)
    private void naturalistperf$query(Entity except, AABB box, Predicate<? super Entity> predicate,
            CallbackInfoReturnable<List<Entity>> original, CallbackInfo ci) {
        if (((Level) (Object) this).isClientSide) return;
        List<Entity> list = original.getReturnValue();
        for (MobPart part : naturalistperf$parts.query(PartIndexAccess.bounds(box))) {
            if (part != except && part.getParent() != except
                    && part.getBoundingBox().intersects(box) && predicate.test(part)) {
                list.add(part);
            }
        }
        ci.cancel();
    }
}
