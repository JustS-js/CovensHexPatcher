package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.blocks.crops.CropBlockAgeFive;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@Mixin(CropBlockAgeFive.class)
public class CropBlockAgeFiveMixin {
	@Shadow(remap = false) @Final
    private Supplier<? extends ItemLike> seedItem;

	@Inject(method = "getBaseSeedId", at = @At("HEAD"), cancellable = true)
	private void covenshexpatcher$fixNullSeed(CallbackInfoReturnable<ItemLike> cir) {
		if (seedItem != null) return;
		ResourceLocation id = BuiltInRegistries.BLOCK.getKey((Block) (Object) this);
		Item seeds = BuiltInRegistries.ITEM.get(id.withSuffix("_seeds"));
		cir.setReturnValue(seeds != Items.AIR ? seeds : BuiltInRegistries.ITEM.get(id));
	}
}