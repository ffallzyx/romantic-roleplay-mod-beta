package com.roleplay.romantic;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record OpenRomanticMenuPayload(
        int targetEntityId,
        String targetName,
        boolean hasPendingRequest,
        boolean isHoldingHands,
        boolean targetSleeping
) implements CustomPacketPayload {
    public static final Type<OpenRomanticMenuPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(RomanticRoleplayMod.MOD_ID, "open_menu"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenRomanticMenuPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, OpenRomanticMenuPayload::targetEntityId,
                    ByteBufCodecs.STRING_UTF8, OpenRomanticMenuPayload::targetName,
                    ByteBufCodecs.BOOL, OpenRomanticMenuPayload::hasPendingRequest,
                    ByteBufCodecs.BOOL, OpenRomanticMenuPayload::isHoldingHands,
                    ByteBufCodecs.BOOL, OpenRomanticMenuPayload::targetSleeping,
                    OpenRomanticMenuPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
