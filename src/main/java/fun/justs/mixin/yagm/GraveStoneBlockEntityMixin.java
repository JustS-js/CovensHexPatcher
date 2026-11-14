package fun.justs.mixin.yagm;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fun.justs.yagm.YagmGuard;
import it.hurts.sskirillss.yagm.block.entity.GraveStoneBlockEntity;
import it.hurts.sskirillss.yagm.nbt.keys.NbtKeys;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GraveStoneBlockEntity.class)
public abstract class GraveStoneBlockEntityMixin {
    @Shadow(remap = false) private boolean suppressDropsOnRemove;
    @Shadow(remap = false) private CompoundTag inventoryData;
    @Shadow(remap = false) private boolean wasRestoredByKey() { throw new AssertionError(); }

    @ModifyReturnValue(method = "getUpdateTag", at = @At("RETURN"))
    private CompoundTag covenshexpatcher$lightUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        String key = NbtKeys.INSTANCE.getInventoryData();
        if (tag.contains(key, Tag.TAG_COMPOUND)) {
            CompoundTag view = YagmGuard.clientView(tag.getCompound(key));
            if (view.isEmpty()) tag.remove(key);
            else tag.put(key, view);
        }
        return tag;
    }

    @Inject(method = "dropItems", at = @At("HEAD"), cancellable = true, remap = false)
    private void covenshexpatcher$relocateInsteadOfDrop(Level level, BlockPos pos, CallbackInfo ci) {
        if (this.suppressDropsOnRemove || !(level instanceof ServerLevel serverLevel)) return;
        if (this.inventoryData == null || this.inventoryData.isEmpty() || this.wasRestoredByKey()) return;
        YagmGuard.relocate(serverLevel, pos, (GraveStoneBlockEntity) (Object) this);
        this.inventoryData = new CompoundTag();
        ci.cancel();
    }
}
