package com.roleplay.romantic;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
    private static final long REQUEST_TIMEOUT_TICKS = 600L;

    private static final Map<UUID, UUID> ACTIVE_HAND_HOLDS = new HashMap<>();
    private static final Map<UUID, PendingRequest> PENDING_REQUESTS = new HashMap<>();
    private static final Map<UUID, BlockPos> CO_SLEEPERS = new HashMap<>();
    private static final Map<UUID, UUID> ACTIVE_PIGGYBACKS = new HashMap<>();

    private static long serverTickCounter = 0L;

    private RomanticManager() {}

    public static void openMenuFor(ServerPlayer viewer, ServerPlayer target) {
        PendingRequest req = PENDING_REQUESTS.get(viewer.getUUID());
        boolean hasPending = req != null && req.requesterId().equals(target.getUUID())
                && serverTickCounter <= req.expireTick();
        boolean isHolding = ACTIVE_HAND_HOLDS.containsKey(viewer.getUUID())
                || ACTIVE_HAND_HOLDS.containsValue(viewer.getUUID());

        ServerPlayNetworking.send(viewer, new OpenRomanticMenuPayload(
                target.getId(),
                target.getName().getString(),
                hasPending,
                isHolding,
                target.isSleeping()
        ));
    }

    public static void handleMenuAction(ServerPlayer sender, ServerPlayer target, String action) {
        switch (action) {
            case "ACCEPT" -> acceptRequest(sender);
            case "DECLINE" -> declineRequest(sender);
            case "RELEASE" -> releaseHandHold(sender, true);
            case "DISMOUNT" -> dismountPiggyback(sender);
            case "HOLD_HAND" -> { if (target != null) sendHandHoldRequest(sender, target); }
            case "HUG" -> { if (target != null) hugPlayer(sender, target); }
            case "BACK_HUG" -> { if (target != null) backHugPlayer(sender, target); }
            case "PIGGYBACK" -> { if (target != null) piggybackPlayer(sender, target); }
            case "KISS" -> { if (target != null) kissPlayer(sender, target); }
            case "HEADPAT" -> { if (target != null) headpatPlayer(sender, target); }
            case "CO_SLEEP" -> { if (target != null) coSleepWithPlayer(sender, target); }
            default -> {}
        }
    }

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
        sender.sendSystemMessage(Component.literal("Ajakan bergandengan tangan dikirim ke " + target.getName().getString() + ".")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        // Langsung buka menu konfirmasi di layar target agar tidak perlu ketik command
        openMenuFor(target, sender);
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
        syncPose(requester, "HOLD_RIGHT", 12000);
        syncPose(target, "HOLD_LEFT", 12000);

        requester.displayClientMessage(Component.literal(target.getName().getString() + " menerima gandenganmu!")
                .withStyle(ChatFormatting.GREEN), true);
        target.displayClientMessage(Component.literal("Bergandengan tangan dengan " + requester.getName().getString() + ".")
                .withStyle(ChatFormatting.GREEN), true);
        spawnHeartBurst(target, 6);
    }

    public static void declineRequest(ServerPlayer target) {
        PendingRequest req = PENDING_REQUESTS.remove(target.getUUID());
        if (req == null) return;
        ServerPlayer requester = target.level().getServer().getPlayerList().getPlayer(req.requesterId());
        target.displayClientMessage(Component.literal("Permintaan ditolak.").withStyle(ChatFormatting.GRAY), true);
        if (requester != null) {
            requester.displayClientMessage(Component.literal(target.getName().getString() + " menolak ajakan.")
                    .withStyle(ChatFormatting.GRAY), true);
        }
    }

    public static void releaseHandHold(ServerPlayer player, boolean notify) {
        UUID removedLeader = ACTIVE_HAND_HOLDS.remove(player.getUUID());
        if (removedLeader != null) {
            syncPose(player, "", 0);
            ServerPlayer leader = player.level().getServer().getPlayerList().getPlayer(removedLeader);
            if (leader != null) {
                syncPose(leader, "", 0);
                if (notify) {
                    leader.displayClientMessage(Component.literal(player.getName().getString() + " melepas gandengan.")
                            .withStyle(ChatFormatting.GRAY), true);
                }
            }
            if (notify) {
                player.displayClientMessage(Component.literal("Gandengan tangan dilepas.").withStyle(ChatFormatting.GRAY), true);
            }
            return;
        }

        Iterator<Map.Entry<UUID, UUID>> it = ACTIVE_HAND_HOLDS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, UUID> entry = it.next();
            if (entry.getValue().equals(player.getUUID())) {
                ServerPlayer follower = player.level().getServer().getPlayerList().getPlayer(entry.getKey());
                it.remove();
                syncPose(player, "", 0);
                if (follower != null) {
                    syncPose(follower, "", 0);
                    if (notify) {
                        follower.displayClientMessage(Component.literal(player.getName().getString() + " melepas gandengan.")
                                .withStyle(ChatFormatting.GRAY), true);
                    }
                }
                if (notify) {
                    player.displayClientMessage(Component.literal("Gandengan tangan dilepas.").withStyle(ChatFormatting.GRAY), true);
                }
            }
        }
    }

    public static void hugPlayer(ServerPlayer sender, ServerPlayer target) {
        if (sender.getUUID().equals(target.getUUID())) return;
        if (sender.level() != target.level() || sender.distanceTo(target) > 3.5) {
            sender.displayClientMessage(Component.literal("Dekati " + target.getName().getString() + " terlebih dahulu.")
                    .withStyle(ChatFormatting.YELLOW), true);
            return;
        }

        faceEachOther(sender, target);
        syncPose(sender, "HUG", 45);
        syncPose(target, "HUG", 45);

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

    public static void backHugPlayer(ServerPlayer sender, ServerPlayer target) {
        if (sender.getUUID().equals(target.getUUID())) return;
        if (sender.level() != target.level() || sender.distanceTo(target) > 3.5) {
            sender.displayClientMessage(Component.literal("Dekati " + target.getName().getString() + " terlebih dahulu.")
                    .withStyle(ChatFormatting.YELLOW), true);
            return;
        }

        Vec3 look = Vec3.directionFromRotation(0f, target.getYRot()).normalize();
        Vec3 behindPos = target.position().subtract(look.scale(0.58));
        sender.teleportTo((ServerLevel) target.level(), behindPos.x, target.getY(), behindPos.z,
                java.util.Set.of(), target.getYRot(), 10f, false);

        syncPose(sender, "BACK_HUG", 55);
        syncPose(target, "BLUSH_IDLE", 55);

        spawnHeartBurst(target, 10);
        sender.level().playSound(null, target.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7f, 1.35f);
        sender.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, false, true));

        sender.displayClientMessage(Component.literal("Kamu memeluk " + target.getName().getString() + " dari belakang.")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        target.displayClientMessage(Component.literal(sender.getName().getString() + " memelukmu dari belakang.")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    public static void piggybackPlayer(ServerPlayer rider, ServerPlayer carrier) {
        if (rider.getUUID().equals(carrier.getUUID())) return;
        if (rider.level() != carrier.level() || rider.distanceTo(carrier) > 3.5) {
            rider.displayClientMessage(Component.literal("Dekati " + carrier.getName().getString() + " untuk naik piggyback.")
                    .withStyle(ChatFormatting.YELLOW), true);
            return;
        }

        boolean mounted = rider.startRiding(carrier, true, false);
        if (!mounted) {
            rider.displayClientMessage(Component.literal("Tidak bisa naik piggyback saat ini.")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        ACTIVE_PIGGYBACKS.put(rider.getUUID(), carrier.getUUID());
        syncPose(carrier, "PIGGYBACK_CARRIER", 12000);
        syncPose(rider, "PIGGYBACK_RIDER", 12000);
        spawnHeartBurst(carrier, 6);

        rider.displayClientMessage(Component.literal("Piggyback di punggung " + carrier.getName().getString() + "! (Tekan Shift untuk turun)")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        carrier.displayClientMessage(Component.literal("Kamu menggendong " + rider.getName().getString() + " di punggung.")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    public static void dismountPiggyback(ServerPlayer player) {
        UUID carrierId = ACTIVE_PIGGYBACKS.remove(player.getUUID());
        if (carrierId != null) {
            player.stopRiding();
            syncPose(player, "", 0);
            ServerPlayer carrier = player.level().getServer().getPlayerList().getPlayer(carrierId);
            if (carrier != null) syncPose(carrier, "", 0);
            return;
        }

        Iterator<Map.Entry<UUID, UUID>> it = ACTIVE_PIGGYBACKS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, UUID> entry = it.next();
            if (entry.getValue().equals(player.getUUID())) {
                ServerPlayer rider = player.level().getServer().getPlayerList().getPlayer(entry.getKey());
                it.remove();
                syncPose(player, "", 0);
                if (rider != null) {
                    rider.stopRiding();
                    syncPose(rider, "", 0);
                }
            }
        }
    }

    public static void kissPlayer(ServerPlayer sender, ServerPlayer target) {
        if (sender.getUUID().equals(target.getUUID())) return;
        if (sender.level() != target.level() || sender.distanceTo(target) > 2.8) {
            sender.displayClientMessage(Component.literal("Dekati " + target.getName().getString() + " terlebih dahulu.")
                    .withStyle(ChatFormatting.YELLOW), true);
            return;
        }

        faceEachOther(sender, target);
        syncPose(sender, "KISS", 40);
        syncPose(target, "KISS", 40);

        Vec3 mid = sender.position().add(target.position()).scale(0.5).add(0, 1.65, 0);
        ((ServerLevel) sender.level()).sendParticles(ParticleTypes.HEART, mid.x, mid.y, mid.z, 12, 0.25, 0.25, 0.25, 0.02);
        sender.level().playSound(null, sender.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.45f, 1.6f);

        sender.displayClientMessage(Component.literal("Kamu mencium " + target.getName().getString() + " dengan lembut.")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        target.displayClientMessage(Component.literal(sender.getName().getString() + " menciummu dengan lembut.")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    public static void headpatPlayer(ServerPlayer sender, ServerPlayer target) {
        if (sender.getUUID().equals(target.getUUID())) return;
        if (sender.level() != target.level() || sender.distanceTo(target) > 3.2) {
            sender.displayClientMessage(Component.literal("Dekati " + target.getName().getString() + " untuk mengelus kepalanya.")
                    .withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        syncPose(sender, "HEADPAT", 35);
        spawnHeartBurst(target, 5);
        sender.level().playSound(null, target.blockPosition(), SoundEvents.CAT_PURR, SoundSource.PLAYERS, 0.6f, 1.1f);
        sender.displayClientMessage(Component.literal("Kamu mengelus kepala " + target.getName().getString() + ".")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        target.displayClientMessage(Component.literal(sender.getName().getString() + " mengelus kepalamu.")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    public static boolean tryCoSleep(ServerPlayer player, BlockPos bedPos) {
        if (player.isSleeping()) return false;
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
            player.displayClientMessage(Component.literal(target.getName().getString() + " sedang tidak tidur di kasur.")
                    .withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        if (player.level() != target.level() || player.distanceTo(target) > 5.0) {
            player.displayClientMessage(Component.literal("Dekati kasur " + target.getName().getString() + " terlebih dahulu.")
                    .withStyle(ChatFormatting.YELLOW), true);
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
        PENDING_REQUESTS.entrySet().removeIf(e -> serverTickCounter > e.getValue().expireTick());

        Iterator<Map.Entry<UUID, UUID>> holdIt = ACTIVE_HAND_HOLDS.entrySet().iterator();
        while (holdIt.hasNext()) {
            Map.Entry<UUID, UUID> entry = holdIt.next();
            ServerPlayer follower = server.getPlayerList().getPlayer(entry.getKey());
            ServerPlayer leader = server.getPlayerList().getPlayer(entry.getValue());

            if (follower == null || leader == null || follower.level() != leader.level()) {
                if (follower != null) syncPose(follower, "", 0);
                if (leader != null) syncPose(leader, "", 0);
                holdIt.remove();
                continue;
            }

            double dist = follower.distanceTo(leader);
            if (dist > MAX_HOLD_DISTANCE) {
                holdIt.remove();
                syncPose(follower, "", 0);
                syncPose(leader, "", 0);
                follower.displayClientMessage(Component.literal("Gandengan terlepas karena terlalu jauh.").withStyle(ChatFormatting.GRAY), true);
                leader.displayClientMessage(Component.literal("Gandengan terlepas karena terlalu jauh.").withStyle(ChatFormatting.GRAY), true);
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

        Iterator<Map.Entry<UUID, UUID>> pigIt = ACTIVE_PIGGYBACKS.entrySet().iterator();
        while (pigIt.hasNext()) {
            Map.Entry<UUID, UUID> entry = pigIt.next();
            ServerPlayer rider = server.getPlayerList().getPlayer(entry.getKey());
            ServerPlayer carrier = server.getPlayerList().getPlayer(entry.getValue());
            if (rider == null || carrier == null || !rider.isPassenger() || rider.getVehicle() != carrier) {
                if (rider != null) syncPose(rider, "", 0);
                if (carrier != null) syncPose(carrier, "", 0);
                pigIt.remove();
            }
        }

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

    public static void cleanupPlayer(ServerPlayer player) {
        UUID uuid = player.getUUID();
        PENDING_REQUESTS.remove(uuid);
        CO_SLEEPERS.remove(uuid);
        releaseHandHold(player, false);
        dismountPiggyback(player);
    }

    private static void faceEachOther(ServerPlayer a, ServerPlayer b) {
        Vec3 diffAB = b.position().subtract(a.position());
        float yawA = (float) (Math.toDegrees(Math.atan2(-diffAB.x, diffAB.z)));
        float yawB = yawA + 180f;
        a.setYRot(yawA);
        a.setYHeadRot(yawA);
        b.setYRot(yawB);
        b.setYHeadRot(yawB);
    }

    private static void syncPose(ServerPlayer target, String pose, int durationTicks) {
        RomanticPosePayload payload = new RomanticPosePayload(target.getId(), pose, durationTicks);
        ServerPlayNetworking.send(target, payload);
        for (ServerPlayer watcher : PlayerLookup.tracking(target)) {
            ServerPlayNetworking.send(watcher, payload);
        }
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
