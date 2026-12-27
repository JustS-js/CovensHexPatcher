package fun.justs.mixin.naturalistperf;

import com.crispytwig.naturalist.world.entity.MobPart;
import com.crispytwig.naturalist.world.entity.MultipartMob;
import com.crispytwig.naturalist.world.level.MultipartLevel;
import fun.justs.naturalistperf.PartIndexAccess;
import fun.justs.naturalistperf.SpatialIndex;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityBoundsMixin {
    @Unique private boolean naturalistperf$restoreParts;

    @Inject(method = "setBoundingBox", at = @At("RETURN"))
    private void naturalistperf$boundsChanged(AABB box, CallbackInfo ci) {
        if ((Object) this instanceof MobPart part && part.level() instanceof ServerLevel level && level instanceof PartIndexAccess access) {
            SpatialIndex<MobPart> index = access.naturalistperf$index();
            if (index != null && index.contains(part)) {
                index.updateIfPresent(part, PartIndexAccess.bounds(box));
            }
        }
    }

    // PersistentEntitySectionManager unloads with setRemoved, bypassing the
    // remove overrides in Naturalist's multipart mobs. Clean both registries.
    @Inject(method = "setRemoved", at = @At("HEAD"))
    private void naturalistperf$unregisterOnRemoval(Entity.RemovalReason reason, CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof MultipartMob mob && entity.level() instanceof ServerLevel
                && entity.level() instanceof PartIndexAccess access) {
            MobPart[] parts = mob.getParts();
            if (parts == null) return;
            for (MobPart part : parts) {
                if (access.naturalistperf$index().contains(part)) naturalistperf$restoreParts = true;
            }
            MobPart.unregisterAll((MultipartLevel) entity.level(), parts);
        }
    }

    // If vanilla revives that same object, Naturalist's partsRegistered flag
    // can still be true. Restore exactly the registration we removed above.
    @Inject(method = "unsetRemoved", at = @At("RETURN"))
    private void naturalistperf$restoreOnRevival(CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if (naturalistperf$restoreParts && entity instanceof MultipartMob mob
                && entity.level() instanceof ServerLevel) {
            naturalistperf$restoreParts = false;
            MobPart.registerAll((MultipartLevel) entity.level(), mob.getParts());
        }
    }
}
