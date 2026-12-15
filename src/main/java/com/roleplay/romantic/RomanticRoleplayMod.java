package com.roleplay.romantic;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RomanticRoleplayMod implements ModInitializer {
    public static final String MOD_ID = "romanticroleplay";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Romantic Roleplay Mod v2.1.0 (Fabric 1.21.11) aktif!");

        PayloadTypeRegistry.playS2C().register(RomanticPosePayload.TYPE, RomanticPosePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenRomanticMenuPayload.TYPE, OpenRomanticMenuPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RomanticActionPayload.TYPE, RomanticActionPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(RomanticActionPayload.TYPE, (payload, context) -> {
            ServerPlayer sender = context.player();
            context.server().execute(() -> {
                Entity entity = sender.level().getEntity(payload.targetEntityId());
                ServerPlayer target = entity instanceof ServerPlayer sp ? sp : null;
                RomanticManager.handleMenuAction(sender, target, payload.action());
            });
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            RomanticCommands.register(dispatcher);
        });

        // Shift + Klik Kanan pemain lain untuk langsung membuka Menu Interaksi Romantis
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }
            if (player.isShiftKeyDown() && entity instanceof ServerPlayer target
                    && player instanceof ServerPlayer serverPlayer) {
                RomanticManager.openMenuFor(serverPlayer, target);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        // Shift + Klik Kanan kasur yang terisi untuk ikut tidur berdampingan
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClientSide() || hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }
            BlockPos pos = hitResult.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (player.isShiftKeyDown() && state.getBlock() instanceof BedBlock
                    && player instanceof ServerPlayer serverPlayer) {
                if (RomanticManager.tryCoSleep(serverPlayer, pos)) {
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        ServerTickEvents.END_SERVER_TICK.register(RomanticManager::onServerTick);

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            RomanticManager.cleanupPlayer(handler.getPlayer());
        });
    }
}
