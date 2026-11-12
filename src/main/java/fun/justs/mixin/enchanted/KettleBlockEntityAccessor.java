package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.blocks.entity.KettleBlockEntity;
import net.favouriteless.enchanted.common.recipes.KettleRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(value = KettleBlockEntity.class, remap = false)
public interface KettleBlockEntityAccessor {
    @Accessor("recipes")
    List<RecipeHolder<KettleRecipe>> covenshexpatcher$getRecipes();

    @Invoker("updateRecipes")
    void covenshexpatcher$updateRecipes();
}
