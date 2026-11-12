package fun.justs.mixin.trickster;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

@Mixin(targets = "dev.enjarai.trickster.cca.SharedManaComponent$PoolState")
public abstract class PoolStateMixin extends SavedData {
    @Unique private CompoundTag covenshexpatcher$lastSaved;

    @Inject(method = "save(Ljava/io/File;Lnet/minecraft/core/HolderLookup$Provider;)V", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$skipUnchanged(File file, HolderLookup.Provider registries, CallbackInfo ci) {
        CompoundTag now = save(new CompoundTag(), registries);
        if (now.equals(covenshexpatcher$lastSaved) && file.exists()) {
            ci.cancel();
            return;
        }
        covenshexpatcher$lastSaved = now;
    }
}
