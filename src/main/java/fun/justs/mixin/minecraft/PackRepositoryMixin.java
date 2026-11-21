package fun.justs.mixin.minecraft;

import com.google.common.collect.ImmutableList;
import fun.justs.CovensHexPatcher;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mixin(PackRepository.class)
public abstract class PackRepositoryMixin {
    @Inject(method = "rebuildSelected", at = @At("RETURN"), cancellable = true)
    private void covenshexpatcher$overridesOnTop(Collection<String> ids, CallbackInfoReturnable<List<Pack>> cir) {
        List<Pack> packs = cir.getReturnValue();
        String overridesId = CovensHexPatcher.MOD_ID + ":overrides";
        int from = -1;
        for (int i = 0; i < packs.size(); i++) {
            if (packs.get(i).getId().equals(overridesId)) { from = i; break; }
        }
        if (from < 0) return; // not this repository (client resource packs) or the pack is missing

        List<Pack> list = new ArrayList<>(packs);
        Pack overrides = list.remove(from);
        int to = list.size();
        while (to > 0 && list.get(to - 1).getId().startsWith("file/")) to--; // below the world's own data packs
        if (to == from) return; // already in place
        list.add(to, overrides);
        cir.setReturnValue(ImmutableList.copyOf(list));
    }
}
