package fun.justs.mixin.galosphere;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.orcinus.galosphere.blocks.blockentities.EchoAltarBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EchoAltarBlockEntity.class)
public abstract class EchoAltarBlockEntityMixin {
    @WrapOperation(method = "serverTick", remap = false,
            at = @At(value = "INVOKE", ordinal = 0, remap = true, target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private static boolean covenshexpatcher$onlyEmptyBook(ItemStack stack, Item item, Operation<Boolean> original) {
        return original.call(stack, item)
                && stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
    }
}
