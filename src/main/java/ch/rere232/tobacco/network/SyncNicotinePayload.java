package ch.rere232.tobacco.network;

import ch.rere232.tobacco.TobaccoMod;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client, every second: what the HUD and client effects need. Hidden values stay on the server. */
public record SyncNicotinePayload(float nicotine, int stage, boolean withdrawal, boolean craving,
                                  float bac, int alcoholStage, boolean alcoholWithdrawal, boolean coma) implements CustomPacketPayload {
    public static final Type<SyncNicotinePayload> TYPE = new Type<>(TobaccoMod.id("sync"));

    public static final StreamCodec<ByteBuf, SyncNicotinePayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                FriendlyByteBuf b = new FriendlyByteBuf(buf);
                b.writeFloat(p.nicotine);
                b.writeVarInt(p.stage);
                b.writeBoolean(p.withdrawal);
                b.writeBoolean(p.craving);
                b.writeFloat(p.bac);
                b.writeVarInt(p.alcoholStage);
                b.writeBoolean(p.alcoholWithdrawal);
                b.writeBoolean(p.coma);
            },
            buf -> {
                FriendlyByteBuf b = new FriendlyByteBuf(buf);
                return new SyncNicotinePayload(b.readFloat(), b.readVarInt(), b.readBoolean(), b.readBoolean(),
                        b.readFloat(), b.readVarInt(), b.readBoolean(), b.readBoolean());
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
