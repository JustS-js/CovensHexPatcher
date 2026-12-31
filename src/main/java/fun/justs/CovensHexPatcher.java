package fun.justs;

import fun.justs.artistry.ArtistryGuard;
import fun.justs.elixirum.AlchemistEyePendant;
import fun.justs.heracles.HeraclesAdvancementProgress;
import fun.justs.scriptorledger.ScriptorLedger;
import fun.justs.stellarity.EmpressGuard;
import fun.justs.trickster.TricksterGuard;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CovensHexPatcher implements ModInitializer {
	public static final String MOD_ID = "covenshexpatcher";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(mod ->
				ResourceManagerHelper.registerBuiltinResourcePack(
						ResourceLocation.fromNamespaceAndPath(MOD_ID, "overrides"), mod,
						Component.translatable("pack.covenshexpatcher.overrides"),
						ResourcePackActivationType.ALWAYS_ENABLED));
		FabricLoader loader = FabricLoader.getInstance();
		if (loader.isModLoaded("losttrinkets")) LootInjections.register();
		if (loader.isModLoaded("stellarity")) EmpressGuard.register();
		if (loader.isModLoaded("elixirum") && loader.isModLoaded("accessories")) AlchemistEyePendant.register();
		if (loader.isModLoaded("trickster")) TricksterGuard.register();
		if (loader.isModLoaded("artistry")) ArtistryGuard.register();
		if (loader.isModLoaded("scriptor") && loader.isModLoaded("ledger")) ScriptorLedger.register();
		if (loader.isModLoaded("heracles")) {
			HeraclesAdvancementProgress.register();
		}
		LOGGER.info("Coven's Hex patched and ready!");
	}
}
