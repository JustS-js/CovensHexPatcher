package fun.justs.scriptorledger;

import com.github.quiltservertools.ledger.actions.AbstractActionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import com.google.gson.JsonParser;

/** Audit-only entry: replaying a spell is never a rollback or a restore. */
public final class CastAction extends AbstractActionType {
    @Override public String getIdentifier() { return "scriptor-cast"; }
    @Override public String getTranslationType() { return "scriptor"; }
    @Override public Component getActionMessage() {
        String text = "applied magic";
        try {
            var data = JsonParser.parseString(getExtraData()).getAsJsonObject();
            if (data.get("phase").getAsString().equals("targeting")) text = "started magic";
            else if (data.has("result") && data.get("result").getAsString().equals("threw")) text = "magic action threw";
        } catch (RuntimeException ignored) {}
        return Component.literal(text).withStyle(s -> s.withHoverEvent(
            new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("scriptor-cast\n" + getExtraData()))));
    }
    @Override public Component getObjectMessage(CommandSourceStack source) {
        return Component.literal(getObjectIdentifier().toString());
    }
}
