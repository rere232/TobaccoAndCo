package ch.rere232.tobacco.item;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** Product quality, C (base) to S. S lengthens effects by 50% and cuts harm by 30%. */
public enum Quality implements StringRepresentable {
    C("c", 1.0f, 1.0f, ChatFormatting.GRAY),
    B("b", 1.15f, 0.9f, ChatFormatting.GREEN),
    A("a", 1.3f, 0.8f, ChatFormatting.AQUA),
    S("s", 1.5f, 0.7f, ChatFormatting.GOLD);

    public static final StringRepresentable.EnumCodec<Quality> CODEC = StringRepresentable.fromEnum(Quality::values);
    public static final StreamCodec<ByteBuf, Quality> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(i -> values()[Math.clamp(i, 0, values().length - 1)], Quality::ordinal);

    private final String name;
    private final float durationMultiplier;
    private final float harmMultiplier;
    private final ChatFormatting color;

    Quality(String name, float durationMultiplier, float harmMultiplier, ChatFormatting color) {
        this.name = name;
        this.durationMultiplier = durationMultiplier;
        this.harmMultiplier = harmMultiplier;
        this.color = color;
    }

    public float durationMultiplier() { return durationMultiplier; }
    public float harmMultiplier() { return harmMultiplier; }
    public ChatFormatting color() { return color; }

    public Quality up() {
        return this == S ? S : values()[ordinal() + 1];
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
