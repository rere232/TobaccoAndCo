package ch.rere232.tobacco.network;

import ch.rere232.tobacco.TobaccoMod;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client to server: claim the rewards of a quest. The server checks everything again. */
public record ClaimQuestPayload(ResourceLocation quest) implements CustomPacketPayload {
    public static final Type<ClaimQuestPayload> TYPE = new Type<>(TobaccoMod.id("claim_quest"));

    public static final StreamCodec<ByteBuf, ClaimQuestPayload> STREAM_CODEC =
            ResourceLocation.STREAM_CODEC.map(ClaimQuestPayload::new, ClaimQuestPayload::quest);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
