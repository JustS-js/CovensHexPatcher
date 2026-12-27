package fun.justs.mixin.minecraft;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fun.justs.ConditionalOverrides;
import fun.justs.CovensHexPatcher;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Pack.class)
abstract class PackMixin {
    @Shadow public abstract String getId();

    @ModifyReturnValue(method = "open", at = @At("RETURN"))
    private PackResources covenshexpatcher$filterOverrides(PackResources original) {
        return getId().equals(CovensHexPatcher.MOD_ID + ":overrides") ? new ConditionalOverrides(original) : original;
    }
}
