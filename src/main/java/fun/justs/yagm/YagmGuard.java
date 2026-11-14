package fun.justs.yagm;

import fun.justs.CovensHexPatcher;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import it.hurts.sskirillss.yagm.api.variant.IGraveVariant;
import it.hurts.sskirillss.yagm.block.entity.GraveStoneBlockEntity;
import it.hurts.sskirillss.yagm.entity.FallingGraveEntity;
import it.hurts.sskirillss.yagm.nbt.keys.NbtKeys;

public final class YagmGuard {
    public static final int MAX_CLIENT_INVENTORY_BYTES = 256 * 1024;
    public static final int MAX_JOURNAL_PER_PLAYER = 10;
    public static final int FALLING_GRAVE_MAX_TICKS = 6000;

    private static final boolean ACCESSORIES = FabricLoader.getInstance().isModLoaded("accessories");

    private YagmGuard() {}

    public static CompoundTag clientView(CompoundTag inventoryData) {
        CompoundTag copy = inventoryData.copy();
        stripComponents(copy);
        if (copy.sizeInBytes() > MAX_CLIENT_INVENTORY_BYTES) {
            return new CompoundTag();
        }
        return copy;
    }

    private static void stripComponents(Tag tag) {
        if (tag instanceof CompoundTag c) {
            if (c.contains("id", Tag.TAG_STRING) && c.contains("count")) {
                c.remove("components");
            }
            for (String key : c.getAllKeys()) {
                stripComponents(c.get(key));
            }
        } else if (tag instanceof ListTag l) {
            for (Tag t : l) {
                stripComponents(t);
            }
        }
    }

    public static void relocate(ServerLevel level, BlockPos pos, GraveStoneBlockEntity grave) {
        CompoundTag itemData = grave.getItemData();
        NbtKeys keys = NbtKeys.INSTANCE;
        if (!itemData.contains(keys.getVariantId())) {
            IGraveVariant variant = grave.getVariant();
            if (variant != null && variant.getId() != null) {
                itemData.putString(keys.getVariantId(), variant.getId().toString());
            }
        }
        // getItemData() carries no death cause; without it the moved grave lost it
        if (!itemData.contains(keys.getDeathCause()) && grave.getGraveData().getDeathCause() != null) {
            itemData.putString(keys.getDeathCause(), Component.Serializer.toJson(grave.getGraveData().getDeathCause(), level.registryAccess()));
        }
        Direction facing = grave.getBlockState().getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(Direction.NORTH);
        FallingGraveEntity falling = FallingGraveEntity.create(
                level,
                new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5),
                Vec3.ZERO,
                itemData,
                grave.getGraveLevel(),
                grave.getGraveData().getOwnerUUID(),
                grave.getGraveData().getOwnerName(),
                facing);
        falling.stopRotation();
        level.addFreshEntity(falling);
        CovensHexPatcher.LOGGER.info("YAGM grave of {} at {} removed by a non-owner; contents moved to a falling grave instead of being dropped",
                grave.getGraveData().getOwnerName(), pos);
    }

    public static void beforeSave(Player player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                inv.removeItemNoUpdate(i);
            }
        }
        if (ACCESSORIES && player instanceof ServerPlayer sp) {
            YagmAccessories.beforeSave(sp);
        }
    }

    public static void afterDeath(ServerPlayer player) {
        if (ACCESSORIES) {
            YagmAccessories.afterDeath(player);
        }
    }
}
