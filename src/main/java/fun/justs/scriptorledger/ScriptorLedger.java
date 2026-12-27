package fun.justs.scriptorledger;

import com.github.quiltservertools.ledger.registry.ActionRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ScriptorLedger {
    public static final Logger LOG = LoggerFactory.getLogger("ScriptorLedger");
    private ScriptorLedger() {}

    public static void register() {
        // Ledger sets up its database during SERVER_STARTING. Register after that.
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            ActionRegistry.INSTANCE.registerActionType(CastAction::new);
            LOG.info("Scriptor audit enabled: action:scriptor-cast, source:@scriptor");
        });
    }
}
