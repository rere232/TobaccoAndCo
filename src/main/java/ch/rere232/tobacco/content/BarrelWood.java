package ch.rere232.tobacco.content;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * Aging barrel woods (section 13).
 *
 * @param speed        aging speed multiplier
 * @param maxBonus     cap on the duration bonus (+5% per aged day)
 */
public enum BarrelWood implements StringRepresentable {
    OAK("oak", 1.0f, 0.5f),
    DARK_OAK("dark_oak", 1.0f, 0.5f),
    CHERRY("cherry", 1.0f, 0.5f),
    BIRCH("birch", 1.25f, 0.3f),
    NETHER("nether", 1.0f, 0.5f);

    public static final Codec<BarrelWood> CODEC = StringRepresentable.fromEnum(BarrelWood::values);
    public static final StreamCodec<ByteBuf, BarrelWood> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(i -> values()[Math.clamp(i, 0, values().length - 1)], BarrelWood::ordinal);

    private final String name;
    public final float speed;
    public final float maxBonus;

    BarrelWood(String name, float speed, float maxBonus) {
        this.name = name;
        this.speed = speed;
        this.maxBonus = maxBonus;
    }

    public float durationBonus(int days) {
        return Math.min(maxBonus, days * 0.05f);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
