package fun.justs.mixin.trickster;

import dev.enjarai.trickster.item.ModItems;
import dev.enjarai.trickster.net.MladyPacket;
import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.slot.SlotReference;
import io.wispforest.owo.network.ServerAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MladyPacket.class)
public abstract class MladyPacketMixin {
    @Shadow(remap = false) public abstract boolean hold();

    @Inject(method = "handleServer", remap = false, at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$slotRules(ServerAccess access, CallbackInfo ci) {
        ServerPlayer player = access.player();
        SlotReference hat = SlotReference.of(player, "hat", 0);
        ItemStack hatStack = hat.getStack();
        if (hold()) {
            if (hatStack != null && hatStack.is(ModItems.HOLDABLE_HAT) && player.getOffhandItem().isEmpty()) {
                if (!AccessoriesAPI.canUnequip(hatStack, hat)) ci.cancel();
            } else {
                ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
                if (head.is(ModItems.HOLDABLE_HAT) && !player.isCreative()
                        && EnchantmentHelper.has(head, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) ci.cancel();
            }
        } else {
            ItemStack offhand = player.getOffhandItem();
            if (hatStack != null && hatStack.isEmpty() && offhand.is(ModItems.HOLDABLE_HAT) && !AccessoriesAPI.canEquip(offhand, hat)) ci.cancel();
        }
    }
}
