package fun.justs.mixin.sophisticated;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.RecipeType;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.compat.jei.CraftingContainerRecipeTransferHandlerServer;
import net.p3pp3rf1y.sophisticatedcore.common.gui.ICraftingContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Mixin(value = CraftingContainerRecipeTransferHandlerServer.class, remap = false)
public abstract class CraftingTransferServerMixin {
    @Inject(method = "setItems", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$validateSlots(Player player, ResourceLocation recipeId, RecipeType<?> recipeType,
                                                      Map<Integer, Integer> slotIdMap, List<Integer> craftingSlots,
                                                      List<Integer> inventorySlots, boolean maxTransfer, CallbackInfo ci) {
        if (!(player.containerMenu instanceof StorageContainerMenuBase<?> menu)) {
            ci.cancel();
            return;
        }
        Optional<? extends UpgradeContainerBase<?, ?>> container = menu.getOpenOrFirstCraftingContainer(recipeType);
        if (container.isEmpty() || !(container.get() instanceof ICraftingContainer crafting)) {
            ci.cancel();
            return;
        }
        Set<Integer> grid = new HashSet<>();
        for (Slot s : crafting.getRecipeSlots()) grid.add(s.index);
        Set<Integer> inventory = new HashSet<>();
        for (Slot s : menu.realInventorySlots) {
            if (s.mayPickup(player)) inventory.add(s.index);
        }
        Set<Integer> craftingSet = new HashSet<>(craftingSlots);
        boolean ok = craftingSet.size() == craftingSlots.size()
                && grid.containsAll(craftingSet)
                && inventory.containsAll(inventorySlots);
        if (ok) {
            for (Map.Entry<Integer, Integer> e : slotIdMap.entrySet()) {
                Integer target = e.getKey();
                Integer source = e.getValue();
                if (target == null || source == null || !craftingSet.contains(target)
                        || !(grid.contains(source) || inventory.contains(source))) {
                    ok = false;
                    break;
                }
            }
        }
        if (!ok) ci.cancel();
    }
}
