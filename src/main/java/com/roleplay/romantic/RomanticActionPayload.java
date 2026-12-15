package com.roleplay.romantic;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RomanticActionPayload(int targetEntityId, String action) implements CustomPacketPayload {
    public static final Type<RomanticActionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(RomanticRoleplayMod.MOD_ID, "action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RomanticActionPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, RomanticActionPayload::targetEntityId,
                    ByteBufCodecs.STRING_UTF8, RomanticActionPayload::action,
                    RomanticActionPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
