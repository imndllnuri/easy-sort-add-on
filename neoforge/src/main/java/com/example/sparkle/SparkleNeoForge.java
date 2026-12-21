package com.example.sparkle;

import com.easysort.api.EasySortApi;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * On NeoForge there is no entrypoint list like on Fabric: the add-on tells Easy Sort about itself
 * in its mod constructor. Easy Sort reads the list later, when it registers its scrolls.
 */
@Mod(SparkleNeoForge.MOD_ID)
public class SparkleNeoForge {

	public static final String MOD_ID = "easy_sort_sparkle";

	public SparkleNeoForge() {
		EasySortApi.registerAddon(MOD_ID, new SparkleAddon());
		// The screen is client only. The check keeps the client classes out of a dedicated server.
		if (FMLEnvironment.getDist() == Dist.CLIENT) {
			com.easysort.api.client.EasySortClientApi.registerClientAddon(MOD_ID, new SparkleClient());
		}
	}
}
