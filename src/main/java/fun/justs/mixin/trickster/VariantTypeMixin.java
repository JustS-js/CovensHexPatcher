package fun.justs.mixin.trickster;

import dev.enjarai.trickster.spell.fragment.storage.VariantType;
import io.wispforest.endec.Endec;
import io.wispforest.owo.serialization.endec.MinecraftEndecs;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;

@Mixin(VariantType.class)
public abstract class VariantTypeMixin {
    @Shadow(remap = false) @Final @Mutable public static Endec<VariantType<?>> ENDEC;
    @Shadow(remap = false) @Final private static HashMap<ResourceLocation, VariantType<?>> registry;

    @Inject(method = "<clinit>", remap = false, at = @At("TAIL"))
    private static void covenshexpatcher$strict(CallbackInfo ci) {
        ENDEC = MinecraftEndecs.IDENTIFIER.xmap(id -> {
            VariantType<?> type = registry.get(id);
            if (type == null) throw new IllegalArgumentException("Unknown storage variant type " + id);
            return type;
        }, type -> type.id);
    }
}
