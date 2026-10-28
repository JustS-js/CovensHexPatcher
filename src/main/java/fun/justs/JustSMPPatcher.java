package fun.justs;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JustSMPPatcher implements ModInitializer {
	public static final String MOD_ID = "justsmp-patcher";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("JUSTSMP patched and ready!");
	}
}
