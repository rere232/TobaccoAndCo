package ch.rere232.tobacco.content;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * Tobacco varieties (section 3). Each has its own crop block and seeds; leaves carry the variety as a component.
 *
 * @param nicotineMultiplier applied to doses of products made from this variety
 * @param growthMultiplier   >1 = slower
 * @param qualityBonus       quality steps added at harvest
 * @param coldResistant      ignores the cold-biome slowdown and snow damage
 * @param needsWater         false = grows as if farmland were always moist
 * @param leafColor          tint used for leaves (ARGB)
 */
public enum Variety implements StringRepresentable {
    VIRGINIA("virginia", 1.0f, 1.0f, 0, false, true, 0xFF5F9E35),
    BURLEY("burley", 1.2f, 1.0f, 0, false, true, 0xFF4E8A2E),
    ORIENTAL("oriental", 1.0f, 1.0f, 0, false, false, 0xFF8BA845),
    CRIOLLO("criollo", 1.0f, 1.5f, 1, false, true, 0xFF3F7A33),
    RUSTICA("rustica", 1.5f, 1.0f, 0, true, true, 0xFF6C9440),
    CRIMSON("crimson", 1.3f, 1.2f, 1, true, false, 0xFFB0303A),
    CHORUS("chorus", 1.1f, 1.3f, 1, true, false, 0xFF9C6FAE);

    public static final Codec<Variety> CODEC = StringRepresentable.fromEnum(Variety::values);
    public static final StreamCodec<ByteBuf, Variety> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(i -> values()[Math.clamp(i, 0, values().length - 1)], Variety::ordinal);

    private final String name;
    public final float nicotineMultiplier;
    public final float growthMultiplier;
    public final int qualityBonus;
    public final boolean coldResistant;
    public final boolean needsWater;
    public final int leafColor;

    Variety(String name, float nicotine, float growth, int quality, boolean cold, boolean water, int color) {
        this.name = name;
        this.nicotineMultiplier = nicotine;
        this.growthMultiplier = growth;
        this.qualityBonus = quality;
        this.coldResistant = cold;
        this.needsWater = water;
        this.leafColor = color;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** Dried / fermented leaves get progressively browner versions of the leaf color. */
    public int driedColor() {
        return switch (this) {
            case CRIMSON -> 0xFF8E3A2A;
            case CHORUS -> 0xFF8A6A8E;
            default -> 0xFFB07A38;
        };
    }

    public int fermentedColor() {
        return switch (this) {
            case CRIMSON -> 0xFF6A2420;
            case CHORUS -> 0xFF5E4466;
            default -> 0xFF7A4D24;
        };
    }
}
