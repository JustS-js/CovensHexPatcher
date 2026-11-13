package fun.justs.mixin.sophisticated;

import fun.justs.sophisticated.SophGuard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StorageContainerMenuBase.class)
public abstract class StorageContainerMenuBaseMixin {
    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$checkStorageBeforeClick(int slotId, int button, ClickType clickType, Player player, CallbackInfo ci) {
        if (((StorageContainerMenuBase<?>) (Object) this).hasSomethingMessedWithStorage()) {
            if (player instanceof ServerPlayer serverPlayer) serverPlayer.closeContainer();
            ci.cancel();
        }
    }

    @ModifyVariable(method = "setSearchPhrase", at = @At("HEAD"), argsOnly = true, remap = false)
    private String covenshexpatcher$clampSearch(String phrase) {
        if (phrase == null) return "";
        return phrase.length() > SophGuard.MAX_SEARCH_PHRASE ? phrase.substring(0, SophGuard.MAX_SEARCH_PHRASE) : phrase;
    }


    @WrapOperation(method = {"doClick", "method_30010"}, remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/item/ItemStack;overrideOtherStackedOnMe(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/inventory/Slot;Lnet/minecraft/world/inventory/ClickAction;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/SlotAccess;)Z"))
    private boolean covenshexpatcher$writeBackOverride(ItemStack slotStack, ItemStack carried, Slot slot, ClickAction action,
                                                       Player player, SlotAccess access, Operation<Boolean> original) {
        boolean handled = original.call(slotStack, carried, slot, action, player, access);
        if (handled) slot.set(slotStack);
        return handled;
    }
}
