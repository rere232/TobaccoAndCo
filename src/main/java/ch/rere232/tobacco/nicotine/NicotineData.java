package ch.rere232.tobacco.nicotine;

import com.mojang.serialization.Codec;

import net.minecraft.nbt.CompoundTag;

/**
 * Per-player hidden tobacco values (sections 5 and 9): nicotine gauge, tolerance, dependency stage, lung health,
 * plus the quitting counters.
 */
public class NicotineData {
    public static final float MAX_NICOTINE = 120f;
    public static final int[] STAGE_THRESHOLDS = {100, 400, 1000, 2500};
    /** Days without a dose before withdrawal, per stage (index 0 unused). */
    public static final float[] WITHDRAWAL_DELAY_DAYS = {0, 2, 1, 0.5f, 0.25f};
    /** Clean days needed to go down one stage, from stage n to n-1. */
    public static final int[] QUIT_DAYS = {0, 3, 3, 4, 5};

    public static final Codec<NicotineData> CODEC = CompoundTag.CODEC.xmap(NicotineData::fromTag, NicotineData::toTag);

    float nicotine;
    float cumulative;
    float tolerance;
    float lungHealth = 100f;
    int stage;
    int maxStage;
    long lastDose = -1;
    long lastSmoke = -1;
    long lastLungRegen = -1;
    long cleanTicks;
    boolean aidUsed;
    long reliefUntil = -1;
    boolean reliefPartial;
    long cravingUntil = -1;
    long nextCraving = -1;
    int cravingsResisted;
    boolean newLungs;
    int dosesToday;
    long doseDay = -1;
    boolean lowLungsAtNight;
    int sprintSeconds;
    int sprintCooldown;

    public NicotineData() {}

    public float nicotine() { return nicotine; }
    public float cumulative() { return cumulative; }
    public float tolerance() { return tolerance; }
    public float lungHealth() { return lungHealth; }
    public int stage() { return stage; }
    public int maxStage() { return maxStage; }
    public long lastDose() { return lastDose; }
    public long lastSmoke() { return lastSmoke; }
    public boolean newLungs() { return newLungs; }
    public double cleanDays() { return cleanTicks / 24000.0; }

    public void setNicotine(float v) { nicotine = Math.clamp(v, 0f, MAX_NICOTINE); }
    public void setCumulative(float v) { cumulative = Math.max(0f, v); }
    public void setTolerance(float v) { tolerance = Math.clamp(v, 0f, 100f); }
    public void setLungHealth(float v) { lungHealth = Math.clamp(v, 0f, 100f); }

    public void setStage(int s) {
        stage = Math.clamp(s, 0, 4);
        maxStage = Math.max(maxStage, stage);
    }

    /** Lung health tier 0 (100-80) to 4 (19-0), section 5. */
    public int lungTier() {
        if (lungHealth >= 80) return 0;
        if (lungHealth >= 60) return 1;
        if (lungHealth >= 40) return 2;
        if (lungHealth >= 20) return 3;
        return 4;
    }

    /** Stage reached from cumulative nicotine alone. */
    public int stageFromCumulative() {
        int s = 0;
        for (int t : STAGE_THRESHOLDS) if (cumulative >= t) s++;
        return s;
    }

    public boolean craving(long now) {
        return cravingUntil > now;
    }

    public boolean relieved(long now) {
        return reliefUntil > now;
    }

    public void reset() {
        NicotineData n = new NicotineData();
        nicotine = n.nicotine; cumulative = n.cumulative; tolerance = n.tolerance; lungHealth = n.lungHealth;
        stage = n.stage; maxStage = n.maxStage; lastDose = n.lastDose; lastSmoke = n.lastSmoke; lastLungRegen = n.lastLungRegen;
        cleanTicks = n.cleanTicks; aidUsed = n.aidUsed; reliefUntil = n.reliefUntil; reliefPartial = n.reliefPartial;
        cravingUntil = n.cravingUntil; nextCraving = n.nextCraving; cravingsResisted = n.cravingsResisted; newLungs = n.newLungs;
        dosesToday = n.dosesToday; doseDay = n.doseDay; lowLungsAtNight = n.lowLungsAtNight;
    }

    public CompoundTag toTag() {
        CompoundTag t = new CompoundTag();
        t.putFloat("nicotine", nicotine);
        t.putFloat("cumulative", cumulative);
        t.putFloat("tolerance", tolerance);
        t.putFloat("lung_health", lungHealth);
        t.putInt("stage", stage);
        t.putInt("max_stage", maxStage);
        t.putLong("last_dose", lastDose);
        t.putLong("last_smoke", lastSmoke);
        t.putLong("last_lung_regen", lastLungRegen);
        t.putLong("clean_ticks", cleanTicks);
        t.putBoolean("aid_used", aidUsed);
        t.putLong("relief_until", reliefUntil);
        t.putBoolean("relief_partial", reliefPartial);
        t.putLong("craving_until", cravingUntil);
        t.putLong("next_craving", nextCraving);
        t.putInt("cravings_resisted", cravingsResisted);
        t.putBoolean("new_lungs", newLungs);
        t.putInt("doses_today", dosesToday);
        t.putLong("dose_day", doseDay);
        t.putBoolean("low_lungs_night", lowLungsAtNight);
        return t;
    }

    public static NicotineData fromTag(CompoundTag t) {
        NicotineData d = new NicotineData();
        d.nicotine = t.getFloat("nicotine");
        d.cumulative = t.getFloat("cumulative");
        d.tolerance = t.getFloat("tolerance");
        d.lungHealth = t.contains("lung_health") ? t.getFloat("lung_health") : 100f;
        d.stage = t.getInt("stage");
        d.maxStage = t.getInt("max_stage");
        d.lastDose = t.contains("last_dose") ? t.getLong("last_dose") : -1;
        d.lastSmoke = t.contains("last_smoke") ? t.getLong("last_smoke") : -1;
        d.lastLungRegen = t.contains("last_lung_regen") ? t.getLong("last_lung_regen") : -1;
        d.cleanTicks = t.getLong("clean_ticks");
        d.aidUsed = t.getBoolean("aid_used");
        d.reliefUntil = t.contains("relief_until") ? t.getLong("relief_until") : -1;
        d.reliefPartial = t.getBoolean("relief_partial");
        d.cravingUntil = t.contains("craving_until") ? t.getLong("craving_until") : -1;
        d.nextCraving = t.contains("next_craving") ? t.getLong("next_craving") : -1;
        d.cravingsResisted = t.getInt("cravings_resisted");
        d.newLungs = t.getBoolean("new_lungs");
        d.dosesToday = t.getInt("doses_today");
        d.doseDay = t.contains("dose_day") ? t.getLong("dose_day") : -1;
        d.lowLungsAtNight = t.getBoolean("low_lungs_night");
        // v0.1 saves had no stage field
        if (!t.contains("stage")) d.stage = d.stageFromCumulative();
        d.maxStage = Math.max(d.maxStage, d.stage);
        return d;
    }
}
