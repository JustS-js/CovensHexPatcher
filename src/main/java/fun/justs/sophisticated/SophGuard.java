package fun.justs.sophisticated;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public final class SophGuard {
    public static final int MAX_FILTER_STACK_BYTES = 16 * 1024;
    public static final int MAX_SEARCH_PHRASE = 50;
    public static final int LITEMATICA_COOLDOWN_TICKS = 40;
    public static final double SOUND_RANGE = 160;

    private static final Map<Player, Long> LITEMATICA_LAST = new WeakHashMap<>();

    private SophGuard() {}

    public static boolean canReachBlock(Player player, BlockPos pos) {
        return player.level().isLoaded(pos) && player.canInteractWithBlock(pos, 1.0);
    }

    public static boolean withinStorageMenuRange(Player player, BlockPos pos) {
        return player.level().isLoaded(pos)
                && player.distanceToSqr(Vec3.atCenterOf(pos)) <= 64.0;
    }

    public static ItemStack sanitizeFilterStack(ItemStack stack, HolderLookup.Provider registries) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack one = stack.copyWithCount(1);
        try {
            if (one.save(registries).sizeInBytes() > MAX_FILTER_STACK_BYTES) return null;
        } catch (RuntimeException e) {
            return null;
        }
        return one;
    }

    public static boolean canSeeStorageUuid(ServerPlayer player, UUID uuid) {
        if (uuid == null) return false;
        if (hasUuid(player.containerMenu.getCarried(), uuid)) return true;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (hasUuid(inv.getItem(i), uuid)) return true;
        }
        if (menuHasUuid(player.containerMenu, uuid)) return true;
        // backpacks worn in Accessories/Trinkets slots
        if (!FabricLoader.getInstance().isModLoaded("sophisticatedbackpacks")) return false;
        AtomicBoolean found = new AtomicBoolean(false);
        PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, inventoryName, identifier, slot) -> {
            if (hasUuid(backpack, uuid)) found.set(true);
            return found.get();
        });
        return found.get();
    }

    private static boolean menuHasUuid(AbstractContainerMenu menu, UUID uuid) {
        if (menu instanceof StorageContainerMenuBase<?> storageMenu) {
            for (Slot slot : storageMenu.realInventorySlots) {
                if (hasUuid(slot.getItem(), uuid)) return true;
            }
            for (Slot slot : storageMenu.upgradeSlots) {
                if (hasUuid(slot.getItem(), uuid)) return true;
            }
            return false;
        }
        for (Slot slot : menu.slots) {
            if (hasUuid(slot.getItem(), uuid)) return true;
        }
        return false;
    }

    private static boolean hasUuid(ItemStack stack, UUID uuid) {
        return !stack.isEmpty() && uuid.equals(stack.get(ModCoreDataComponents.STORAGE_UUID.get()));
    }

    public static boolean litematicaAllowed(ServerPlayer player) {
        long now = player.serverLevel().getGameTime();
        synchronized (LITEMATICA_LAST) {
            Long last = LITEMATICA_LAST.get(player);
            if (last != null && now - last < LITEMATICA_COOLDOWN_TICKS && now >= last) return false;
            LITEMATICA_LAST.put(player, now);
            return true;
        }
    }

    public static int xpPointsForLevel(Player player, int level) {
        int saved = player.experienceLevel;
        long sum = 0;
        try {
            for (int l = 0; l < level && sum < Integer.MAX_VALUE; l++) {
                player.experienceLevel = l;
                sum += player.getXpNeededForNextLevel();
            }
        } finally {
            player.experienceLevel = saved;
        }
        return (int) Math.min(sum, Integer.MAX_VALUE);
    }

    public static int xpRealPoints(Player player) {
        long pts = (long) xpPointsForLevel(player, player.experienceLevel)
                + (long) (player.experienceProgress * player.getXpNeededForNextLevel());
        return (int) Math.min(pts, Integer.MAX_VALUE);
    }
}
