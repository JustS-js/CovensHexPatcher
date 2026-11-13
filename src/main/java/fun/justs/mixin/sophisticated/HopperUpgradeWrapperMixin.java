package fun.justs.mixin.sophisticated;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogic;
import net.p3pp3rf1y.sophisticatedstorage.upgrades.hopper.HopperUpgradeItem;
import net.p3pp3rf1y.sophisticatedstorage.upgrades.hopper.HopperUpgradeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(value = HopperUpgradeWrapper.class, remap = false)
public abstract class HopperUpgradeWrapperMixin {
    @Inject(method = "moveItems", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$extractThenInsert(Storage<ItemVariant> fromHandler, Storage<ItemVariant> toHandler,
                                                   FilterLogic filterLogic, CallbackInfoReturnable<Boolean> cir) {
        int max = ((HopperUpgradeItem) ((UpgradeWrapperBaseAccessor) this).covenshexpatcher$getUpgradeItem()).getMaxTransferStackSize();
        for (StorageView<ItemVariant> view : fromHandler.nonEmptyViews()) {
            ItemVariant resource = view.getResource();
            ItemStack slotStack = resource.toStack((int) Math.min(Integer.MAX_VALUE, view.getAmount()));
            if (slotStack.isEmpty() || !filterLogic.matchesFilter(slotStack)) continue;
            long wanted = StorageUtil.simulateExtract(view, resource, max, null);
            if (wanted <= 0) continue;
            if (covenshexpatcher$move(fromHandler, toHandler, resource, wanted)) {
                cir.setReturnValue(true);
                return;
            }
        }
        cir.setReturnValue(false);
    }

    private static boolean covenshexpatcher$move(Storage<ItemVariant> from, Storage<ItemVariant> to, ItemVariant resource, long amount) {
        long accepted;
        try (Transaction tx = Transaction.openOuter()) {
            long extracted = from.extract(resource, amount, tx);
            if (extracted <= 0) return false;
            accepted = to.insert(resource, extracted, tx);
            if (accepted == extracted) {
                tx.commit();
                return true;
            }
        }
        if (accepted <= 0) return false;
        // target took less: retry with exactly that amount, again all-or-nothing
        try (Transaction tx = Transaction.openOuter()) {
            if (from.extract(resource, accepted, tx) != accepted) return false;
            if (to.insert(resource, accepted, tx) != accepted) return false;
            tx.commit();
            return true;
        }
    }
}
