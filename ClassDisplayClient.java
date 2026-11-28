// Class Display - Kav94
package com.kav94.class_display;

import com.kav94.class_display.config.DisplaySettings;
import com.kav94.class_display.icon.IconLocator;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClassDisplayClient implements ClientModInitializer {
    public static final String ID = "class_display";
    public static final Logger LOG = LoggerFactory.getLogger(ID);

    @Override
    public void onInitializeClient() {
        DisplaySettings.load();
        IconLocator.hookResourceReload();
    }
}
