package fun.justs.mixin.yagmpos;

import com.mojang.brigadier.CommandDispatcher;
import fun.justs.yagmpos.GravePositions;
import it.hurts.sskirillss.yagm.command.YAGMCommands;
import net.minecraft.commands.CommandSourceStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(YAGMCommands.class)
public abstract class CommandsMixin {
    // Brigadier merges existing nodes without replacing their requirements.
    // Install both the public root and protected restore node before YAGM merges
    // its original restore implementation into the same tree.
    @Inject(method = "register", at = @At("HEAD"), remap = false)
    private static void yagmpos$register(CommandDispatcher<CommandSourceStack> dispatcher, CallbackInfo ci) {
        GravePositions.register(dispatcher);
    }
}
