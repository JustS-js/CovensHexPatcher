package fun.justs.naturalistperf;

import org.spongepowered.asm.mixin.injection.selectors.*;
import org.spongepowered.asm.mixin.injection.selectors.ITargetSelectorDynamic.SelectorId;

/** Explicit single-method selector for Naturalist's renamed, merged callback.
 * Mixin's general regex selector deliberately excludes all merged mixin methods.
 * No Minecraft classes may be loaded while selectors are registered.
 */
@SelectorId(value = "parts", namespace = "naturalistperf")
public final class NaturalistSelector implements ITargetSelectorDynamic {
    public static NaturalistSelector parse(String input, ISelectorContext context) {
        return new NaturalistSelector();
    }
    @Override public ITargetSelector next() { return null; }
    @Override public ITargetSelector configure(Configure request, String... args) { return this; }
    @Override public ITargetSelector validate() { return this; }
    @Override public ITargetSelector attach(ISelectorContext context) { return this; }
    @Override public int getMinMatchCount() { return 1; }
    @Override public int getMaxMatchCount() { return 1; }
    @Override public <TNode> MatchResult match(ElementNode<TNode> node) {
        return node != null && !node.isField()
                && node.getName().endsWith("$naturalist$includeMobParts")
                && node.getDesc().endsWith("Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;)V")
            ? MatchResult.EXACT_MATCH : MatchResult.NONE;
    }
    @Override public String toString() { return "@naturalistperf:parts"; }
}
