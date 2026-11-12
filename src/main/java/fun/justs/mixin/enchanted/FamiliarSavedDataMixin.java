package fun.justs.mixin.enchanted;

import fun.justs.CovensHexPatcher;
import net.favouriteless.enchanted.api.familiars.FamiliarEntry;
import net.favouriteless.enchanted.common.enchanted.familiars.FamiliarSavedData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.UUID;

@Mixin(value = FamiliarSavedData.class, remap = false)
public abstract class FamiliarSavedDataMixin {
    @Shadow @Final private Map<UUID, FamiliarEntry> entries;

    @Inject(method = "load", at = @At("RETURN"))
    private static void covenshexpatcher$dropUnknownTypes(CompoundTag nbt, HolderLookup.Provider registries, CallbackInfoReturnable<FamiliarSavedData> cir) {
        Map<UUID, FamiliarEntry> loaded = ((FamiliarSavedDataMixin) (Object) cir.getReturnValue()).entries;
        int before = loaded.size();
        loaded.values().removeIf(entry -> entry == null || entry.getType() == null);
        if (loaded.size() != before) {
            CovensHexPatcher.LOGGER.warn("Enchanted: dropped {} familiar entries with unknown type", before - loaded.size());
        }
    }
}
