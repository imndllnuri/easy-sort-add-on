package com.example.sparkle;

import com.easysort.api.client.ClientRegistrar;
import com.easysort.api.client.EasySortClientAddon;

/** The client part: only loaded on a client, never on a dedicated server. */
public class SparkleClient implements EasySortClientAddon {

	@Override
	public void registerClient(ClientRegistrar registrar) {
		registrar.screen(SparkleAddon.PEDESTAL_MENU, PedestalScreen::new);
	}
}
