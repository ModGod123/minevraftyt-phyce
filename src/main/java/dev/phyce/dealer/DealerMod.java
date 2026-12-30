package dev.phyce.dealer;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DealerMod implements ModInitializer {
	public static final String ID = "phyce_dealer";
	public static final Logger LOG = LoggerFactory.getLogger(ID);

	@Override
	public void onInitialize() { LOG.info("Marsh Flowers. Shut since spring."); }
}
