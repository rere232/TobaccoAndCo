package ch.rere232.tobacco.alcohol;

import com.mojang.serialization.Codec;

import net.minecraft.nbt.CompoundTag;

/** Per-player alcohol values (section 15): blood alcohol, tolerance, dependency, liver health and quitting counters. */
public class AlcoholData {
    public static final Codec<AlcoholData> CODEC = CompoundTag.CODEC.xmap(AlcoholData::fromTag, AlcoholData::toTag);

    float bac;
    float tolerance;
    float cumulative;
    int stage;
    int maxStage;
    float liverHealth = 100f;
    long lastDrink = -1;
    long lastLiverRegen = -1;
    long cleanTicks;
    boolean aidUsed;
    long reliefUntil = -1;
    float maxBacSinceSleep;
    long lastAte = -1;
    long comaUntil = -1;
    boolean steelLiver;
    float boatDistance;

    public float bac() { return bac; }
    public float tolerance() { return tolerance; }
    public float cumulative() { return cumulative; }
    public int stage() { return stage; }
    public int maxStage() { return maxStage; }
    public float liverHealth() { return liverHealth; }
    public long lastDrink() { return lastDrink; }
    public boolean steelLiver() { return steelLiver; }
    public double cleanDays() { return cleanTicks / 24000.0; }

    public void setBac(float v) { bac = Math.clamp(v, 0f, 100f); maxBacSinceSleep = Math.max(maxBacSinceSleep, bac); }
    public void setTolerance(float v) { tolerance = Math.clamp(v, 0f, 100f); }
    public void setCumulative(float v) { cumulative = Math.max(0, v); }
    public void setLiverHealth(float v) { liverHealth = Math.clamp(v, 0f, 100f); }
    public void setStage(int s) { stage = Math.clamp(s, 0, 4); maxStage = Math.max(maxStage, stage); }
    public void markAte(long now) { lastAte = now; }

    public boolean inComa(long now) {
        return comaUntil > now;
    }

    /** Drunkenness stage from blood alcohol: 0 sober, 1 tipsy, 2 drunk, 3 very drunk, 4 dead drunk, 5 coma. */
    public int drunkStage() {
        if (bac >= 100) return 5;
        if (bac >= 80) return 4;
        if (bac >= 60) return 3;
        if (bac >= 40) return 2;
        if (bac >= 20) return 1;
        return 0;
    }

    public int liverTier() {
        if (liverHealth >= 60) return 0;
        if (liverHealth >= 40) return 1;
        if (liverHealth >= 20) return 2;
        return 3;
    }

    public int stageFromCumulative() {
        int s = 0;
        for (int t : ch.rere232.tobacco.nicotine.NicotineData.STAGE_THRESHOLDS) if (cumulative >= t) s++;
        return s;
    }

    public void reset() {
        AlcoholData d = new AlcoholData();
        bac = d.bac; tolerance = d.tolerance; cumulative = d.cumulative; stage = 0; maxStage = 0; liverHealth = 100;
        lastDrink = -1; lastLiverRegen = -1; cleanTicks = 0; aidUsed = false; reliefUntil = -1; maxBacSinceSleep = 0;
        lastAte = -1; comaUntil = -1; steelLiver = false; boatDistance = 0;
    }

    public CompoundTag toTag() {
        CompoundTag t = new CompoundTag();
        t.putFloat("bac", bac);
        t.putFloat("tolerance", tolerance);
        t.putFloat("cumulative", cumulative);
        t.putInt("stage", stage);
        t.putInt("max_stage", maxStage);
        t.putFloat("liver_health", liverHealth);
        t.putLong("last_drink", lastDrink);
        t.putLong("last_liver_regen", lastLiverRegen);
        t.putLong("clean_ticks", cleanTicks);
        t.putBoolean("aid_used", aidUsed);
        t.putLong("relief_until", reliefUntil);
        t.putFloat("max_bac_since_sleep", maxBacSinceSleep);
        t.putLong("last_ate", lastAte);
        t.putLong("coma_until", comaUntil);
        t.putBoolean("steel_liver", steelLiver);
        t.putFloat("boat_distance", boatDistance);
        return t;
    }

    public static AlcoholData fromTag(CompoundTag t) {
        AlcoholData d = new AlcoholData();
        d.bac = t.getFloat("bac");
        d.tolerance = t.getFloat("tolerance");
        d.cumulative = t.getFloat("cumulative");
        d.stage = t.getInt("stage");
        d.maxStage = t.getInt("max_stage");
        d.liverHealth = t.contains("liver_health") ? t.getFloat("liver_health") : 100f;
        d.lastDrink = t.contains("last_drink") ? t.getLong("last_drink") : -1;
        d.lastLiverRegen = t.contains("last_liver_regen") ? t.getLong("last_liver_regen") : -1;
        d.cleanTicks = t.getLong("clean_ticks");
        d.aidUsed = t.getBoolean("aid_used");
        d.reliefUntil = t.contains("relief_until") ? t.getLong("relief_until") : -1;
        d.maxBacSinceSleep = t.getFloat("max_bac_since_sleep");
        d.lastAte = t.contains("last_ate") ? t.getLong("last_ate") : -1;
        d.comaUntil = t.contains("coma_until") ? t.getLong("coma_until") : -1;
        d.steelLiver = t.getBoolean("steel_liver");
        d.boatDistance = t.getFloat("boat_distance");
        return d;
    }
}
