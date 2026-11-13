package fun.justs.mixin.sophisticated;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.p3pp3rf1y.sophisticatedcore.upgrades.crafting.CraftingItemHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.crafting.CraftingUpgradeContainer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = CraftingUpgradeContainer.class, remap = false)
public abstract class CraftingUpgradeContainerMixin {
    @Shadow private List<RecipeHolder<CraftingRecipe>> matchedCraftingRecipes;
    @Shadow @Final private CraftingItemHandler craftMatrix;
    @Shadow @Final private ResultSlot craftingResultSlot;
    @Shadow @Final private ResultContainer craftResult;
    @Shadow private RecipeHolder<CraftingRecipe> lastRecipe;
    @Shadow private int selectedCraftingResultIndex;

    @Inject(method = "selectCraftingResult", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$assembleFromGrid(int resultIndex, CallbackInfo ci) {
        if (!(((UpgradeContainerBaseAccessor) this).covenshexpatcher$getPlayer() instanceof ServerPlayer player)) return;
        ci.cancel();
        if (resultIndex < 0 || resultIndex >= matchedCraftingRecipes.size()) return;
        RecipeHolder<CraftingRecipe> recipe = matchedCraftingRecipes.get(resultIndex);
        var input = craftMatrix.asCraftInput();
        if (!recipe.value().matches(input, player.level())) return;
        selectedCraftingResultIndex = resultIndex;
        lastRecipe = recipe;
        craftingResultSlot.set(recipe.value().assemble(input, player.level().registryAccess()));
        craftResult.setRecipeUsed(player.level(), player, recipe);
    }
}
