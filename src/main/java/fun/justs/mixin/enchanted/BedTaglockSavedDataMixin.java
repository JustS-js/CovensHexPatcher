package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.enchanted.BedTaglockSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;


@Mixin(BedTaglockSavedData.class)
public abstract class BedTaglockSavedDataMixin {
    @Shadow(remap = false) @Final private Map<BlockPos, BedTaglockSavedData.BedTaglockData> entries;

    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$save(CompoundTag tag, HolderLookup.Provider registries, CallbackInfoReturnable<CompoundTag> cir) {
        ListTag list = new ListTag();
        entries.forEach((pos, data) -> {
            if (data.getData() != null) {
                CompoundTag entry = data.serialize();
                entry.putLong("key", pos.asLong());
                list.add(entry);
            }
        });
        tag.put("entryList", list);
        cir.setReturnValue(tag);
    }
}
