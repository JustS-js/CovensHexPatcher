package fun.justs.client.mixin.heracles;

import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "earth.terrarium.heracles.client.components.quests.OffsetBounds", remap = false)
public abstract class HeraclesQuestMapCenterMixin {
    @Unique
    private static final int QUEST_ICON_SIZE = 24;

    @Shadow @Final private Vector2i offset;

    @Inject(method = "center(IIII)V", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$centerQuestIcons(int minX, int minY, int maxX, int maxY, CallbackInfo callback) {
        // Heracles stores the icons' top-left coordinates and adds this offset when drawing them.
        offset.set(
                (int) (-((long) minX + maxX + QUEST_ICON_SIZE) / 2),
                (int) (-((long) minY + maxY + QUEST_ICON_SIZE) / 2)
        );
        callback.cancel();
    }
}
