package fun.justs.mixin.furniture;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fun.justs.CovensHexPatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.lang.reflect.Method;

@Mixin(targets = "net.satisfy.foundation.block.WardrobeBlock")
public abstract class WardrobeBlockMixin extends HorizontalDirectionalBlock {
    @Unique
    private static final String covenshexpatcher$ENTITY = "net.satisfy.foundation.block.WardrobeBlockEntity";
    @Unique
    private static Method covenshexpatcher$getInventory;

    private WardrobeBlockMixin(Properties properties) {
        super(properties);
    }

    @Unique
    @SuppressWarnings("unchecked")
    private static NonNullList<ItemStack> covenshexpatcher$inventory(BlockEntity be) {
        if (be == null || !be.getClass().getName().equals(covenshexpatcher$ENTITY)) return null;
        try {
            if (covenshexpatcher$getInventory == null) covenshexpatcher$getInventory = be.getClass().getMethod("getInventory");
            return (NonNullList<ItemStack>) covenshexpatcher$getInventory.invoke(be);
        } catch (ReflectiveOperationException e) {
            CovensHexPatcher.LOGGER.error("Wardrobe inventory not reachable", e);
            return null;
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!level.isClientSide() && !state.is(newState.getBlock())) {
            NonNullList<ItemStack> inventory = covenshexpatcher$inventory(level.getBlockEntity(pos));
            if (inventory != null) {
                Containers.dropContents(level, pos, inventory);
                inventory.clear();
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    // intermediary names (useWithoutItem, useItemOn): the target class is given as a string, so the remapper cannot map them
    @WrapOperation(method = {"method_55766", "method_55765"}, remap = false, require = 2,
            at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/world/entity/player/Player;addItem(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean covenshexpatcher$dropIfFull(Player player, ItemStack stack, Operation<Boolean> original) {
        boolean added = original.call(player, stack);
        if (!added && !stack.isEmpty()) {
            player.drop(stack, false);
        }
        return true;
    }
}
