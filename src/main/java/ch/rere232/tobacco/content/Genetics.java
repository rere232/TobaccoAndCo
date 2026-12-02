package ch.rere232.tobacco.content;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** Seed grades 1-5 (section 3): yield, nicotine, aroma. Hybrids come from two different neighbouring varieties. */
public record Genetics(int yield, int nicotine, int aroma, boolean hybrid) {
    public static final Genetics DEFAULT = new Genetics(3, 3, 3, false);

    public static final Codec<Genetics> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(1, 5).fieldOf("yield").forGetter(Genetics::yield),
            Codec.intRange(1, 5).fieldOf("nicotine").forGetter(Genetics::nicotine),
            Codec.intRange(1, 5).fieldOf("aroma").forGetter(Genetics::aroma),
            Codec.BOOL.optionalFieldOf("hybrid", false).forGetter(Genetics::hybrid)
    ).apply(i, Genetics::new));

    public static final StreamCodec<ByteBuf, Genetics> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Genetics::yield,
            ByteBufCodecs.VAR_INT, Genetics::nicotine,
            ByteBufCodecs.VAR_INT, Genetics::aroma,
            ByteBufCodecs.BOOL, Genetics::hybrid,
            Genetics::new);

    /** Child seed: 10% chance per grade to drift by one step. */
    public Genetics mutate(RandomSource random) {
        return new Genetics(drift(yield, random), drift(nicotine, random), drift(aroma, random), false);
    }

    /** Hybrid of two parents: best grade of each, plus a small chance of improvement. */
    public Genetics crossWith(Genetics other, RandomSource random) {
        return new Genetics(
                Mth.clamp(Math.max(yield, other.yield) + (random.nextInt(4) == 0 ? 1 : 0), 1, 5),
                Mth.clamp(Math.max(nicotine, other.nicotine) + (random.nextInt(4) == 0 ? 1 : 0), 1, 5),
                Mth.clamp(Math.max(aroma, other.aroma) + (random.nextInt(4) == 0 ? 1 : 0), 1, 5),
                true);
    }

    private static int drift(int v, RandomSource random) {
        if (random.nextInt(10) != 0) return v;
        return Mth.clamp(v + (random.nextBoolean() ? 1 : -1), 1, 5);
    }

    /** Extra leaves at harvest from the yield grade. */
    public int extraLeaves() {
        return Math.max(0, yield - 3);
    }

    /** Nicotine multiplier from the nicotine grade: 0.8 to 1.2. */
    public float nicotineMultiplier() {
        return 0.8f + (nicotine - 1) * 0.1f;
    }

    public int total() {
        return yield + nicotine + aroma;
    }
}
