package fun.justs.mixin.sophisticated;

import fun.justs.sophisticated.SophGuard;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.common.gui.IFilterSlot;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedcore.compat.jei.SetGhostSlotPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SetGhostSlotPayload.class, remap = false)
public abstract class SetGhostSlotPayloadMixin {
    @Inject(method = "handlePayload", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$onlyFilterSlots(SetGhostSlotPayload payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        ci.cancel();
        ServerPlayer player = context.player();
        if (!(player.containerMenu instanceof StorageContainerMenuBase<?> menu)) return;
        int n = payload.slotNumber();
        if (n < 0 || n >= menu.getTotalSlotsNumber()) return;
        Slot slot = menu.getSlot(n);
        if (!(slot instanceof IFilterSlot)) return;
        ItemStack stack = SophGuard.sanitizeFilterStack(payload.stack(), player.registryAccess());
        if (stack == null || (!stack.isEmpty() && !slot.mayPlace(stack))) return;
        slot.set(stack);
    }
}
