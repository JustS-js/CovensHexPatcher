package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.enchanted.mutandis.MutagenSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MutagenSavedData.class, remap = false)
public abstract class MutagenSavedDataMixin {
    @Inject(method = "load", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$load(CompoundTag nbt, HolderLookup.Provider provider, CallbackInfoReturnable<MutagenSavedData> cir) {
        MutagenSavedData data = new MutagenSavedData();
        for (Tag chunk : nbt.getList("chunks", Tag.TAG_COMPOUND)) {
            for (Tag entry : ((CompoundTag) chunk).getList("positions", Tag.TAG_COMPOUND)) {
                CompoundTag position = (CompoundTag) entry;
                data.add(BlockPos.of(position.getLong("pos")), position.getBoolean("extremis"));
            }
        }
        cir.setReturnValue(data);
    }
}
