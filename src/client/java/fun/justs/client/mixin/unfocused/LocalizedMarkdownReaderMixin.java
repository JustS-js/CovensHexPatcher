package fun.justs.client.mixin.unfocused;

import com.ssblur.unfocused.helper.LocalizedMarkdownReader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

@Environment(EnvType.CLIENT)
@Mixin(value = LocalizedMarkdownReader.class, remap = false)
public class LocalizedMarkdownReaderMixin {

    @Inject(method = "getStream", at = @At("HEAD"), cancellable = true)
    private void justsmppatcher$readFromResourcePacks(ResourceLocation location, @Nullable String lang, CallbackInfoReturnable<InputStream> cir) {
        Minecraft minecraft = Minecraft.getInstance();
        String langPath = (lang != null ? lang : minecraft.getLanguageManager().getSelected()).toLowerCase(Locale.ROOT);
        ResourceLocation page = ResourceLocation.fromNamespaceAndPath(
                location.getNamespace(), "unfocused/markdown/" + langPath + "/" + location.getPath() + ".md"
        );
        minecraft.getResourceManager().getResource(page).ifPresent(resource -> {
            try {
                cir.setReturnValue(resource.open());
            } catch (IOException ignored) {
            }
        });
    }
}
