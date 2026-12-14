package com.roleplay.romantic;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RomanticRoleplayClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger(RomanticRoleplayMod.MOD_ID + "-client");

    @Override
    public void onInitializeClient() {
        LOGGER.info("Romantic Roleplay Client siap terhubung ke server.");
    }
}
