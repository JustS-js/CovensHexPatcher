package fun.justs.lunatrick;

import org.spongepowered.asm.mixin.injection.selectors.*;
import org.spongepowered.asm.mixin.injection.selectors.ITargetSelectorDynamic.SelectorId;

/** Select Lunatrick's merged predicate explicitly; wildcard selectors skip merged mixin methods. */
@SelectorId(value = "gesture", namespace = "lunatrick")
public final class KeyboardGestureSelector implements ITargetSelectorDynamic {
    public static KeyboardGestureSelector parse(String input, ISelectorContext context) {
        return new KeyboardGestureSelector();
    }
    @Override public ITargetSelector next() { return null; }
    @Override public ITargetSelector configure(Configure request, String... args) { return this; }
    @Override public ITargetSelector validate() { return this; }
    @Override public ITargetSelector attach(ISelectorContext context) { return this; }
    @Override public int getMinMatchCount() { return 1; }
    @Override public int getMaxMatchCount() { return 1; }
    @Override public <TNode> MatchResult match(ElementNode<TNode> node) {
        return node != null && !node.isField()
                && node.getName().contains("$lunatrick$")
                && node.getName().contains("lambda$handleKeys$0")
                && node.getDesc().matches("\\(Ldev/enjarai/trickster/spell/Fragment;L[^;]+;\\)Z")
            ? MatchResult.EXACT_MATCH : MatchResult.NONE;
    }
    @Override public String toString() { return "@lunatrick:gesture"; }
}
