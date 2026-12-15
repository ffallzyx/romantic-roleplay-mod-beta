package com.roleplay.romantic;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class RomanticManager {
    private static final double MAX_HOLD_DISTANCE = 8.0;
    private static final double TARGET_HOLD_DISTANCE = 1.25;
    private static final long REQUEST_TIMEOUT_TICKS = 600L; // 30 detik

    // followerUUID -> leaderUUID
    private static final Map<UUID, UUID> ACTIVE_HAND_HOLDS = new HashMap<>();
    // targetUUID -> PendingRequest(requesterUUID, expireTick)
    private static final Map<UUID, PendingRequest> PENDING_REQUESTS = new HashMap<>();
    // coSleeperUUID -> bedPos
    private static final Map<UUID, BlockPos> CO_SLEEPERS = new HashMap<>();

    private static long serverTickCounter = 0L;

    private RomanticManager() {}

    public static void sendHandHoldRequest(ServerPlayer sender, ServerPlayer target) {
        if (sender.getUUID().equals(target.getUUID())) {
            sender.sendSystemMessage(Component.literal("Kamu tidak bisa menggandeng diri sendiri.")
                    .withStyle(ChatFormatting.YELLOW));
            return;
        }
        if (sender.distanceTo(target) > 4.5) {
            sender.sendSystemMessage(Component.literal("Dekati " + target.getName().getString() + " terlebih dahulu.")
                    .withStyle(ChatFormatting.YELLOW));
            return;
        }

        PENDING_REQUESTS.put(target.getUUID(), new PendingRequest(sender.getUUID(), serverTickCounter + REQUEST_TIMEOUT_TICKS));
        sender.sendSystemMessage(Component.literal("Permintaan bergandengan tangan dikirim ke " + target.getName().getString() + ".")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        target.sendSystemMessage(Component.literal(sender.getName().getString()
                        + " mengajakmu bergandengan tangan! Ketik /terima atau /tolak.")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    public static void acceptRequest(ServerPlayer target) {
        PendingRequest req = PENDING_REQUESTS.remove(target.getUUID());
        if (req == null || serverTickCounter > req.expireTick()) {
            target.sendSystemMessage(Component.literal("Tidak ada permintaan aktif atau permintaan sudah kadaluarsa.")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        ServerPlayer requester = target.level().getServer().getPlayerList().getPlayer(req.requesterId());
        if (requester == null || requester.level() != target.level()) {
            target.sendSystemMessage(Component.literal("Pemain yang mengajak sudah tidak berada di dekatmu.")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        ACTIVE_HAND_HOLDS.put(target.getUUID(), requester.getUUID());
        requester.sendSystemMessage(Component.literal(target.getName().getString() + " menerima gandenganmu! (/lepas untuk melepas)")
                .withStyle(ChatFormatting.GREEN));
        target.sendSystemMessage(Component.literal("Kamu sekarang bergandengan tangan dengan " + requester.getName().getString() + ". (/lepas untuk melepas)")
                .withStyle(ChatFormatting.GREEN));
        spawnHeartBurst(target, 6);
    }

    public static void declineRequest(ServerPlayer target) {
        PendingRequest req = PENDING_REQUESTS.remove(target.getUUID());
        if (req == null) {
            target.sendSystemMessage(Component.literal("Tidak ada permintaan untuk ditolak.")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        ServerPlayer requester = target.level().getServer().getPlayerList().getPlayer(req.requesterId());
        target.sendSystemMessage(Component.literal("Permintaan ditolak.").withStyle(ChatFormatting.GRAY));
        if (requester != null) {
            requester.sendSystemMessage(Component.literal(target.getName().getString() + " menolak ajakan gandengan tangan.")
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    public static void releaseHandHold(ServerPlayer player, boolean notify) {
        UUID removedLeader = ACTIVE_HAND_HOLDS.remove(player.getUUID());
        if (removedLeader != null && notify) {
            player.sendSystemMessage(Component.literal("Gandengan tangan dilepas.").withStyle(ChatFormatting.GRAY));
            ServerPlayer leader = player.level().getServer().getPlayerList().getPlayer(removedLeader);
            if (leader != null) {
                leader.sendSystemMessage(Component.literal(player.getName().getString() + " melepas gandengan tangan.")
                        .withStyle(ChatFormatting.GRAY));
            }
            return;
        }

        // Cek jika player adalah leader
        Iterator<Map.Entry<UUID, UUID>> it = ACTIVE_HAND_HOLDS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, UUID> entry = it.next();
            if (entry.getValue().equals(player.getUUID())) {
                ServerPlayer follower = player.level().getServer().getPlayerList().getPlayer(entry.getKey());
                it.remove();
                if (notify) {
                    player.sendSystemMessage(Component.literal("Gandengan tangan dilepas.").withStyle(ChatFormatting.GRAY));
                    if (follower != null) {
                        follower.sendSystemMessage(Component.literal(player.getName().getString() + " melepas gandengan tangan.")
                                .withStyle(ChatFormatting.GRAY));
                    }
                }
            }
        }
    }

    public static void hugPlayer(ServerPlayer sender, ServerPlayer target) {
        if (sender.getUUID().equals(target.getUUID())) {
            sender.sendSystemMessage(Component.literal("Kamu memeluk dirimu sendiri.").withStyle(ChatFormatting.LIGHT_PURPLE));
            return;
        }
        if (sender.level() != target.level() || sender.distanceTo(target) > 3.0) {
            sender.sendSystemMessage(Component.literal("Kamu harus lebih dekat untuk memeluk " + target.getName().getString() + ".")
                    .withStyle(ChatFormatting.YELLOW));
            return;
        }

        spawnHeartBurst(sender, 8);
        spawnHeartBurst(target, 8);
        sender.level().playSound(null, sender.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7f, 1.2f);
        sender.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, false, true));

        sender.displayClientMessage(Component.literal("Kamu memeluk " + target.getName().getString() + " dengan hangat.")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        target.displayClientMessage(Component.literal(sender.getName().getString() + " memelukmu dengan hangat.")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    public static void headpatPlayer(ServerPlayer sender, ServerPlayer target) {
        if (sender.getUUID().equals(target.getUUID())) return;
        if (sender.level() != target.level() || sender.distanceTo(target) > 3.0) {
            sender.sendSystemMessage(Component.literal("Dekati " + target.getName().getString() + " untuk mengelus kepalanya.")
                    .withStyle(ChatFormatting.YELLOW));
            return;
        }
        spawnHeartBurst(target, 5);
        sender.level().playSound(null, target.blockPosition(), SoundEvents.CAT_PURR, SoundSource.PLAYERS, 0.6f, 1.1f);
        sender.displayClientMessage(Component.literal("Kamu mengelus kepala " + target.getName().getString() + ".")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        target.displayClientMessage(Component.literal(sender.getName().getString() + " mengelus kepalamu.")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    public static boolean tryCoSleep(ServerPlayer player, BlockPos bedPos) {
        if (player.isSleeping()) return false;
        // Cari pemain lain yang sedang tidur di dekat kasur ini
        for (ServerPlayer other : player.level().players()) {
            if (!other.getUUID().equals(player.getUUID()) && other.isSleeping()
                    && other.blockPosition().closerThan(bedPos, 3.0)) {
                startCoSleep(player, bedPos);
                return true;
            }
        }
        return false;
    }

    public static void coSleepWithPlayer(ServerPlayer player, ServerPlayer target) {
        if (!target.isSleeping()) {
            player.sendSystemMessage(Component.literal(target.getName().getString() + " sedang tidak tidur di kasur.")
                    .withStyle(ChatFormatting.YELLOW));
            return;
        }
        if (player.level() != target.level() || player.distanceTo(target) > 5.0) {
            player.sendSystemMessage(Component.literal("Dekati kasur " + target.getName().getString() + " terlebih dahulu.")
                    .withStyle(ChatFormatting.YELLOW));
            return;
        }
        startCoSleep(player, target.blockPosition());
    }

    private static void startCoSleep(ServerPlayer player, BlockPos bedPos) {
        player.startSleeping(bedPos);
        CO_SLEEPERS.put(player.getUUID(), bedPos);
        spawnHeartBurst(player, 6);
        player.displayClientMessage(Component.literal("Tidur berdampingan dengan nyaman. (Tekan Shift untuk bangun)")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    public static void onServerTick(MinecraftServer server) {
        serverTickCounter++;

        // Bersihkan permintaan kadaluarsa
        PENDING_REQUESTS.entrySet().removeIf(e -> serverTickCounter > e.getValue().expireTick());

        // Proses gandengan tangan aktif
        Iterator<Map.Entry<UUID, UUID>> holdIt = ACTIVE_HAND_HOLDS.entrySet().iterator();
        while (holdIt.hasNext()) {
            Map.Entry<UUID, UUID> entry = holdIt.next();
            ServerPlayer follower = server.getPlayerList().getPlayer(entry.getKey());
            ServerPlayer leader = server.getPlayerList().getPlayer(entry.getValue());

            if (follower == null || leader == null || follower.level() != leader.level()) {
                holdIt.remove();
                continue;
            }

            double dist = follower.distanceTo(leader);
            if (dist > MAX_HOLD_DISTANCE) {
                holdIt.remove();
                follower.sendSystemMessage(Component.literal("Gandengan terlepas karena terlalu jauh.")
                        .withStyle(ChatFormatting.GRAY));
                leader.sendSystemMessage(Component.literal("Gandengan terlepas karena terlalu jauh.")
                        .withStyle(ChatFormatting.GRAY));
                continue;
            }

            if (dist > TARGET_HOLD_DISTANCE) {
                Vec3 dir = leader.position().subtract(follower.position()).normalize();
                double speed = Math.min(0.32, (dist - TARGET_HOLD_DISTANCE) * 0.18);
                follower.setDeltaMovement(dir.x * speed, follower.getDeltaMovement().y, dir.z * speed);
                follower.hurtMarked = true;
            }

            if (serverTickCounter % 20 == 0) {
                Vec3 mid = follower.position().add(leader.position()).scale(0.5).add(0, 1.2, 0);
                ((ServerLevel) follower.level()).sendParticles(
                        ParticleTypes.HEART, mid.x, mid.y, mid.z, 1, 0.15, 0.15, 0.15, 0.01);
            }
        }

        // Proses co-sleepers
        Iterator<Map.Entry<UUID, BlockPos>> sleepIt = CO_SLEEPERS.entrySet().iterator();
        while (sleepIt.hasNext()) {
            Map.Entry<UUID, BlockPos> entry = sleepIt.next();
            ServerPlayer sleeper = server.getPlayerList().getPlayer(entry.getKey());
            if (sleeper == null || !sleeper.isSleeping() || sleeper.isShiftKeyDown()) {
                if (sleeper != null && sleeper.isSleeping()) {
                    sleeper.stopSleeping();
                }
                sleepIt.remove();
                continue;
            }
            if (serverTickCounter % 40 == 0) {
                spawnHeartBurst(sleeper, 1);
            }
        }
    }

    public static void cleanupPlayer(UUID uuid) {
        PENDING_REQUESTS.remove(uuid);
        CO_SLEEPERS.remove(uuid);
        ACTIVE_HAND_HOLDS.remove(uuid);
        ACTIVE_HAND_HOLDS.entrySet().removeIf(e -> e.getValue().equals(uuid));
    }

    private static void spawnHeartBurst(ServerPlayer player, int count) {
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.HEART,
                    player.getX(),
                    player.getY() + 1.6,
                    player.getZ(),
                    count,
                    0.35, 0.35, 0.35,
                    0.02
            );
        }
    }

    private record PendingRequest(UUID requesterId, long expireTick) {}
}
