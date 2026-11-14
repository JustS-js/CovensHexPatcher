package fun.justs.yagm;

import io.wispforest.accessories.Accessories;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.DropRule;
import io.wispforest.accessories.api.events.OnDropCallback;
import io.wispforest.accessories.api.slot.SlotReference;
import io.wispforest.accessories.api.slot.SlotType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Я-Р3: YAGM takes accessories before Accessories applies its own drop rules on death.
 * Same rules as AccessoriesEventHandler.dropStack: DESTROY and curse of vanishing remove the item,
 * KEEP (or keepAccessoryInventory) leaves it in the slot; only the rest goes to the grave.
 * Kept items are taken out while YAGM copies and clears the slots and put back right after.
 */
final class YagmAccessories {
    private record Kept(String slotName, int index, boolean cosmetic, ItemStack stack) {}

    private static final Map<UUID, List<Kept>> KEPT = new ConcurrentHashMap<>();

    private YagmAccessories() {}

    static void beforeSave(ServerPlayer player) {
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        if (capability == null) return;
        DamageSource source = player.getLastDamageSource() != null ? player.getLastDamageSource() : player.damageSources().generic();
        boolean keepAll = Accessories.RULE_KEEP_ACCESSORY_INVENTORY != null
                && player.serverLevel().getGameRules().getBoolean(Accessories.RULE_KEEP_ACCESSORY_INVENTORY);
        List<Kept> kept = new ArrayList<>();
        for (Map.Entry<String, AccessoriesContainer> entry : capability.getContainers().entrySet()) {
            AccessoriesContainer container = entry.getValue();
            SlotType slotType = container.slotType();
            DropRule slotRule = slotType != null ? slotType.dropRule() : DropRule.DEFAULT;
            boolean changed = false;
            for (int i = 0; i < container.getSize(); i++) {
                SlotReference reference = SlotReference.of(player, container.getSlotName(), i);
                changed |= apply(container.getAccessories(), i, false, slotRule, reference, source, keepAll, container.getSlotName(), kept);
                changed |= apply(container.getCosmeticAccessories(), i, true, slotRule, reference, source, keepAll, container.getSlotName(), kept);
            }
            if (changed) container.markChanged();
        }
        if (!kept.isEmpty()) KEPT.put(player.getUUID(), kept);
    }

    private static boolean apply(Container stacks, int i, boolean cosmetic, DropRule slotRule, SlotReference reference,
                                 DamageSource source, boolean keepAll, String slotName, List<Kept> kept) {
        if (i >= stacks.getContainerSize()) return false;
        ItemStack stack = stacks.getItem(i);
        if (stack.isEmpty()) return false;
        DropRule rule = slotRule;
        Accessory accessory = AccessoriesAPI.getOrDefaultAccessory(stack);
        if (accessory != null && rule == DropRule.DEFAULT) {
            rule = accessory.getDropRule(stack, reference, source);
        }
        rule = OnDropCallback.getAlternativeRule(rule, stack, reference, source);
        if (rule == DropRule.DESTROY
                || rule == DropRule.DEFAULT && !keepAll && EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
            stacks.setItem(i, ItemStack.EMPTY);
            return true;
        }
        if (rule == DropRule.KEEP || rule == DropRule.DEFAULT && keepAll) {
            kept.add(new Kept(slotName, i, cosmetic, stack.copy()));
            stacks.setItem(i, ItemStack.EMPTY);
            return true;
        }
        return false;
    }

    static void afterDeath(ServerPlayer player) {
        List<Kept> kept = KEPT.remove(player.getUUID());
        if (kept == null) return;
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        for (Kept k : kept) {
            AccessoriesContainer container = capability != null ? capability.getContainers().get(k.slotName()) : null;
            Container stacks = container == null ? null : k.cosmetic() ? container.getCosmeticAccessories() : container.getAccessories();
            if (stacks != null && k.index() < stacks.getContainerSize() && stacks.getItem(k.index()).isEmpty()) {
                stacks.setItem(k.index(), k.stack());
                container.markChanged();
            } else if (!player.getInventory().add(k.stack())) {
                player.drop(k.stack(), true, false);
            }
        }
    }
}
