package fun.justs.mixin.partytrick;

import com.ashaxolotl.partytrick.spell.trick.sound.PlaySoundTrick;
import fun.justs.trickster.TricksterGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Р11: volume had no upper bound (MASTER category), one cast was heard across the whole world. */
@Mixin(PlaySoundTrick.class)
public abstract class PlaySoundTrickMixin {
    @ModifyVariable(method = "play", remap = false, at = @At("STORE"), index = 7)
    private float covenshexpatcher$volume(float volume) {
        return Float.isFinite(volume) ? Math.max(0f, Math.min(TricksterGuard.MAX_SOUND_VOLUME, volume)) : 1f;
    }

    @ModifyVariable(method = "play", remap = false, at = @At("STORE"), index = 8)
    private float covenshexpatcher$pitch(float pitch) {
        return Float.isFinite(pitch) ? Math.max(0f, Math.min(2f, pitch)) : 1f;
    }
}
