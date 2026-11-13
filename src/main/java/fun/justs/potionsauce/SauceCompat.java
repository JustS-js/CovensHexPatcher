package fun.justs.potionsauce;

import dev.obscuria.elixirum.common.alchemy.PackedEffect;
import dev.obscuria.elixirum.common.alchemy.elixir.ElixirContents;
import dev.obscuria.elixirum.common.item.ElixirItem;
import dev.obscuria.elixirum.common.item.SplashElixirItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;


public final class SauceCompat {
    private static final ResourceLocation SAUCED = ResourceLocation.fromNamespaceAndPath("potionsauce", "sauced");

    private SauceCompat() {}

    private static DataComponentType<?> sauced() {
        return BuiltInRegistries.DATA_COMPONENT_TYPE.get(SAUCED);
    }

    public static boolean isSauceableFood(ItemStack stack) {
        DataComponentType<?> sauced = sauced();
        return sauced != null && !stack.isEmpty() && stack.has(DataComponents.FOOD) && !stack.has(sauced);
    }

    public static ItemStack asPotion(ItemStack stack) {
        if (stack.isEmpty()) return null;
        if (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION)) {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            if (contents == null || !contents.hasEffects()) return null;
            ItemStack potion = new ItemStack(Items.POTION);
            potion.set(DataComponents.POTION_CONTENTS, contents);
            return potion;
        }
        if (stack.getItem() instanceof ElixirItem || stack.getItem() instanceof SplashElixirItem) {
            Optional<ElixirContents> elixir = ElixirContents.getOptional(stack);
            if (elixir.isEmpty()) return null;
            // same filter as ElixirContents.apply: weak and pale effects do nothing
            List<MobEffectInstance> effects = elixir.get().effects().stream()
                    .filter(e -> !e.isWeak() && !e.isPale())
                    .map(PackedEffect::instantiate)
                    .toList();
            if (effects.isEmpty()) return null;
            ItemStack potion = new ItemStack(Items.POTION);
            potion.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(elixir.get().color()), effects));
            return potion;
        }
        return null;
    }

    public static boolean isSaucePotion(ItemStack stack) {
        return asPotion(stack) != null;
    }

    public static boolean isBrewable(NonNullList<ItemStack> items) {
        if (!isSaucePotion(items.get(3))) return false;
        for (int i = 0; i < 3; i++) {
            ItemStack food = items.get(i);
            if (food.getCount() == 1 && isSauceableFood(food)) return true;
        }
        return false;
    }

    public static void doBrew(Level level, BlockPos pos, NonNullList<ItemStack> items) {
        ItemStack ingredient = items.get(3);
        ItemStack potion = asPotion(ingredient);
        if (potion == null) return;
        for (int i = 0; i < 3; i++) {
            ItemStack food = items.get(i);
            if (food.getCount() != 1 || !isSauceableFood(food)) continue;
            ItemStack result = level.potionBrewing().mix(potion, food);
            if (!isSauceableFood(result) && result.has(DataComponents.FOOD)) items.set(i, result);
        }
        ingredient.shrink(1);
        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
        if (ingredient.isEmpty()) {
            items.set(3, bottle);
        } else {
            items.set(3, ingredient);
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), bottle);
        }
        level.levelEvent(1035, pos, 0);
    }
}
