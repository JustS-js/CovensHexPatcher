package fun.justs.mixin.sophisticated;

import fun.justs.sophisticated.SophGuard;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.compat.jei.SetMemorySlotPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SetMemorySlotPayload.class, remap = false)
public abstract class SetMemorySlotPayloadMixin {
    @Inject(method = "handlePayload", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$validate(SetMemorySlotPayload payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        ServerPlayer player = context.player();
        if (!(player.containerMenu instanceof SettingsContainerMenu<?> menu)) return; // original returns too
        int n = payload.slotNumber();
        if (n < 0 || n >= menu.getStorageInventorySlots().size()
                || SophGuard.sanitizeFilterStack(payload.stack(), player.registryAccess()) == null) {
            ci.cancel();
        }
    }

    @ModifyArg(method = "handlePayload", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedcore/settings/memory/MemorySettingsCategory;setFilter(ILnet/minecraft/world/item/ItemStack;)V"))
    private static ItemStack covenshexpatcher$oneItem(ItemStack stack) {
        return stack.isEmpty() ? stack : stack.copyWithCount(1);
    }
}
