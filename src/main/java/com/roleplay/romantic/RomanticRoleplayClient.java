package com.roleplay.romantic;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RomanticRoleplayClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger(RomanticRoleplayMod.MOD_ID + "-client");

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(RomanticPosePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                ClientPoseTracker.setPose(payload.entityId(), payload.pose(), payload.durationTicks());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(OpenRomanticMenuPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                context.client().setScreen(new RomanticMenuScreen(payload));
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientPoseTracker.tick());
        LOGGER.info("Romantic Roleplay Client v2.1.0 siap.");
    }
}
