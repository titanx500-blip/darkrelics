package com.example.darkrelics;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DarkRelics implements ModInitializer {
    public static final String MOD_ID = "darkrelics";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.registerModItems();
        LOGGER.info("DarkRelics загружен!");
    }
}
