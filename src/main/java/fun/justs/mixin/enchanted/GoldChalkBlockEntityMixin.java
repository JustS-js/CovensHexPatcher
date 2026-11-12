package fun.justs.mixin.enchanted;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.favouriteless.enchanted.common.blocks.entity.GoldChalkBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GoldChalkBlockEntity.class)
public abstract class GoldChalkBlockEntityMixin {
    @Shadow(remap = false) private boolean isExecuting;
    @Shadow(remap = false) private boolean isInitialising;
    @Shadow(remap = false) private List<ItemStack> itemsConsumed;

    @WrapOperation(method = "tryConsumeItem", remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;setItem(Lnet/minecraft/world/item/ItemStack;)V"))
    private void covenshexpatcher$keepRestOfStack(ItemEntity entity, ItemStack spent, Operation<Void> original) {
        int rest = entity.getItem().getCount() - spent.getCount();
        if (rest <= 0) {
            original.call(entity, spent);
            return;
        }
        ItemStack charged = entity.getItem().copyWithCount(rest);
        original.call(entity, charged);
        entity.level().addFreshEntity(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), spent));
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void covenshexpatcher$saveConsumed(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        if (!isInitialising || itemsConsumed.isEmpty()) return;
        ListTag list = new ListTag();
        for (ItemStack stack : itemsConsumed) list.add(stack.save(registries));
        tag.put("covenshexpatcher_refund", list);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void covenshexpatcher$loadConsumed(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        for (Tag entry : tag.getList("covenshexpatcher_refund", Tag.TAG_COMPOUND)) {
            ItemStack.parse(registries, entry).ifPresent(itemsConsumed::add);
        }
    }

    @Inject(method = "serverTick", remap = false, at = @At("HEAD"))
    private static void covenshexpatcher$refund(Level level, BlockPos pos, BlockState state, GoldChalkBlockEntity be, CallbackInfo ci) {
        GoldChalkBlockEntityMixin self = (GoldChalkBlockEntityMixin) (Object) be;
        if (self.isInitialising || self.isExecuting || self.itemsConsumed.isEmpty()) return;
        for (ItemStack stack : self.itemsConsumed) {
            level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, stack));
        }
        self.itemsConsumed.clear();
        be.setChanged();
    }
}
