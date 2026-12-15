package com.roleplay.romantic;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RomanticPosePayload(int entityId, String pose, int durationTicks) implements CustomPacketPayload {
    public static final Type<RomanticPosePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(RomanticRoleplayMod.MOD_ID, "pose_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RomanticPosePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, RomanticPosePayload::entityId,
                    ByteBufCodecs.STRING_UTF8, RomanticPosePayload::pose,
                    ByteBufCodecs.VAR_INT, RomanticPosePayload::durationTicks,
                    RomanticPosePayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
