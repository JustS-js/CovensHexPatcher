package fun.justs.elixirum;

import com.google.common.base.Suppliers;
import fun.justs.CovensHexPatcher;
import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.slot.SlotReference;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

/** The Alchemist Eye worn as a pendant gives the same bonuses as on the head, but never twice. */
public final class AlchemistEyePendant implements Accessory {
    private static final ResourceLocation MODIFIER = ResourceLocation.fromNamespaceAndPath(CovensHexPatcher.MOD_ID, "alchemist_eye_pendant");

    private static final Supplier<Item> EYE = Suppliers.memoize(() ->
            BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("elixirum", "alchemist_eye")));

    private AlchemistEyePendant() {}

    public static void register() {
        // Items are registered by now regardless of the mods' initialization order
        ServerLifecycleEvents.SERVER_STARTING.register(server ->
                AccessoriesAPI.registerAccessory(EYE.get(), new AlchemistEyePendant()));
    }

    public static boolean isWorn(LivingEntity entity) {
        AccessoriesCapability capability = AccessoriesCapability.get(entity);
        return capability != null && capability.isEquipped(EYE.get());
    }

    @Override
    public void tick(ItemStack stack, SlotReference reference) {
        LivingEntity entity = reference.entity();
        if (entity.level().isClientSide()) return;
        boolean onHead = entity.getItemBySlot(EquipmentSlot.HEAD).is(EYE.get());
        forEachBonus(stack, entity, (attribute, modifier) -> {
            if (onHead) attribute.removeModifier(MODIFIER);
            else if (!attribute.hasModifier(MODIFIER)) {
                attribute.addTransientModifier(new AttributeModifier(MODIFIER, modifier.amount(), modifier.operation()));
            }
        });
    }

    @Override
    public void onUnequip(ItemStack stack, SlotReference reference) {
        LivingEntity entity = reference.entity();
        if (!entity.level().isClientSide()) forEachBonus(stack, entity, (attribute, modifier) -> attribute.removeModifier(MODIFIER));
    }

    private static void forEachBonus(ItemStack stack, LivingEntity entity, BiConsumer<AttributeInstance, AttributeModifier> action) {
        stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
                .forEach(EquipmentSlot.HEAD, (Holder<Attribute> attribute, AttributeModifier modifier) -> {
                    AttributeInstance instance = entity.getAttribute(attribute);
                    if (instance != null) action.accept(instance, modifier);
                });
    }
}
