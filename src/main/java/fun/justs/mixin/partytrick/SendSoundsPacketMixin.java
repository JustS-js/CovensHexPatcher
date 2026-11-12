package fun.justs.mixin.partytrick;

import com.ashaxolotl.partytrick.misc.ServerSoundStorage;
import com.ashaxolotl.partytrick.net.SendSoundsPacket;
import fun.justs.trickster.TricksterGuard;
import io.wispforest.owo.network.ServerAccess;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** К9, П5: the client chose the UUID key and the list size; the map was never cleaned. */
@Mixin(SendSoundsPacket.class)
public abstract class SendSoundsPacketMixin {
    @Shadow(remap = false) public abstract List<ResourceLocation> sounds();

    @Inject(method = "handleServer", remap = false, at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$own(ServerAccess access, CallbackInfo ci) {
        ci.cancel();
        List<ResourceLocation> sounds = sounds();
        if (sounds == null) return;
        if (sounds.size() > TricksterGuard.MAX_SOUNDS) sounds = List.copyOf(sounds.subList(0, TricksterGuard.MAX_SOUNDS));
        ServerSoundStorage.INSTANCE.setPlayerSounds(access.player().getUUID(), sounds);
    }
}
