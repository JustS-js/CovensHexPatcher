package fun.justs.trickster;

import dev.enjarai.trickster.spell.TrickContext;
import dev.enjarai.trickster.spell.exception.blunder.WrappableBlunder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;

public class PatcherBlunder extends WrappableBlunder {
    private final String key;
    private final String fallback;
    private final Object[] args;

    private PatcherBlunder(String key, String fallback, Object... args) {
        this.key = key;
        this.fallback = fallback;
        this.args = args;
    }

    public static PatcherBlunder tooDeep() {
        return new PatcherBlunder("covenshexpatcher.blunder.too_deep",
                "Value is nested deeper than %s levels", TricksterGuard.MAX_DEPTH);
    }

    public static PatcherBlunder tooManyPins() {
        return new PatcherBlunder("covenshexpatcher.blunder.too_many_pins",
                "Too many pinned chunks in this dimension (%s)", TricksterGuard.MAX_PINS_PER_WORLD);
    }

    public static PatcherBlunder tooManyBars() {
        return new PatcherBlunder("covenshexpatcher.blunder.too_many_bars",
                "Too many bars (%s)", TricksterGuard.MAX_BARS);
    }

    @Override
    public MutableComponent createMessage(@Nullable TrickContext ctx) {
        return Component.translatableWithFallback(key, fallback, args);
    }
}
