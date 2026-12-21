package dev.rylex.gmaddons.client;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class GmaddonsClient {
    private GmaddonsClient() {}

    public static void init(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class, (mod, parent) -> new ConfigurationScreen(mod, parent));
    }
}
