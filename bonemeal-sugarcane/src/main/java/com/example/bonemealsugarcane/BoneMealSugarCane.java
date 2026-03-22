package com.example.bonemealsugarcane;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BoneMealSugarCane implements ModInitializer {

    public static final String MOD_ID = "bonemealsugarcane";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Bonemeal Sugar Cane mod loaded! Sugar cane can now be bonemealed.");
    }
}
