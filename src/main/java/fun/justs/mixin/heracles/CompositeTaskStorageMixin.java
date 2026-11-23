package fun.justs.mixin.heracles;

import earth.terrarium.heracles.api.tasks.storage.TaskStorage;
import fun.justs.heracles.CompositeAdvancementProgress;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = "earth.terrarium.heracles.api.tasks.storage.defaults.CompositeTaskStorage", remap = false)
public abstract class CompositeTaskStorageMixin {
    @Shadow @Final private List<? extends TaskStorage<?, ?>> taskStorages;

    @Inject(method = "createDefault", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$mixedNumericDefaults(CallbackInfoReturnable<CollectionTag<Tag>> ci) {
        // Both Heracles numeric stores accept IntTag. Vanilla NBT lists require a single element type.
        var defaults = CompositeAdvancementProgress.mixedNumericDefaults(taskStorages);
        if (defaults != null) ci.setReturnValue(defaults);
    }
}
