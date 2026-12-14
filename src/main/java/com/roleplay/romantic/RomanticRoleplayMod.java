package com.roleplay.romantic;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RomanticRoleplayMod implements ModInitializer {
    public static final String MOD_ID = "romanticroleplay";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Romantic Roleplay Mod (Fabric 1.21.11) aktif!");

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            RomanticCommands.register(dispatcher);
        });

        // Shift + Klik Kanan pemain lain untuk mengirim ajakan bergandengan tangan
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }
            if (player.isShiftKeyDown() && entity instanceof net.minecraft.server.level.ServerPlayer target
                    && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                RomanticManager.sendHandHoldRequest(serverPlayer, target);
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
                    && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                if (RomanticManager.tryCoSleep(serverPlayer, pos)) {
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        // Update posisi gandengan, partikel hati, dan tidur bersama setiap tick
        ServerTickEvents.END_SERVER_TICK.register(RomanticManager::onServerTick);

        // Bersihkan status pemain saat disconnect
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            RomanticManager.cleanupPlayer(handler.getPlayer().getUUID());
        });
    }
}
