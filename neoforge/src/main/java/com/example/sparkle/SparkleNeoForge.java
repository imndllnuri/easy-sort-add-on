package com.example.sparkle;

import com.easysort.api.EasySortApi;
import net.neoforged.fml.common.Mod;

/**
 * On NeoForge there is no entrypoint list like on Fabric: the add-on tells Easy Sort about itself
 * in its mod constructor. Easy Sort reads the list later, when it registers its scrolls.
 */
@Mod(SparkleNeoForge.MOD_ID)
public class SparkleNeoForge {

	public static final String MOD_ID = "easy_sort_sparkle";

	public SparkleNeoForge() {
		EasySortApi.registerAddon(MOD_ID, new SparkleAddon());
	}
}
