package fun.justs.mixin.yagm;

import fun.justs.yagm.YagmGuard;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mixin(targets = "it.hurts.sskirillss.yagm.data.gravedata.GraveSaveManager$GraveSavesData")
public abstract class GraveSavesDataMixin {
    @Shadow(remap = false) @Final private Map<UUID, List<CompoundTag>> savesByPlayer;

    @Inject(method = "addSave", at = @At("TAIL"), remap = false)
    private void covenshexpatcher$trimJournal(UUID playerId, CompoundTag saveData, CallbackInfo ci) {
        List<CompoundTag> saves = this.savesByPlayer.get(playerId);
        if (saves == null) return;
        while (saves.size() > YagmGuard.MAX_JOURNAL_PER_PLAYER) {
            saves.removeFirst(); // sorted oldest first
        }
    }
}
