package ch.rere232.tobacco;

import java.util.List;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server and client configuration (sections 10 and 17). */
public final class TobaccoConfig {
    private TobaccoConfig() {}

    public enum HudPosition { HOTBAR_RIGHT, HOTBAR_LEFT, HIDDEN }

    public enum Realism {
        ARCADE(0.5f, 0.5f), EQUILIBRE(1f, 1f), REALISTE(1.5f, 1.5f);

        public final float addiction;
        public final float harm;

        Realism(float addiction, float harm) {
            this.addiction = addiction;
            this.harm = harm;
        }
    }

    // ---------------- Server ----------------
    private static final ModConfigSpec.Builder SERVER = new ModConfigSpec.Builder();

    static { SERVER.push("tobacco"); }

    public static final ModConfigSpec.BooleanValue HEALTH_ENABLED = SERVER.comment("Enable lung health")
            .translation("tobacco.configuration.health_enabled").define("health_enabled", true);
    public static final ModConfigSpec.BooleanValue ADDICTION_ENABLED = SERVER.comment("Enable nicotine dependency and withdrawal")
            .translation("tobacco.configuration.addiction_enabled").define("addiction_enabled", true);
    public static final ModConfigSpec.DoubleValue ADDICTION_SPEED = SERVER.comment("Dependency speed multiplier")
            .translation("tobacco.configuration.addiction_speed").defineInRange("addiction_speed", 1.0, 0.0, 10.0);
    public static final ModConfigSpec.EnumValue<Realism> REALISM_MODE = SERVER.comment("arcade / equilibre / realiste: scales dependency and harm")
            .translation("tobacco.configuration.realism_mode").defineEnum("realism_mode", Realism.EQUILIBRE);
    public static final ModConfigSpec.BooleanValue PASSIVE_SMOKE = SERVER.comment("Players within 3 blocks of a smoker get +1 nicotine every 10 s")
            .translation("tobacco.configuration.passive_smoke").define("passive_smoke", false);
    public static final ModConfigSpec.BooleanValue CIGARETTE_FIRE = SERVER.comment("Cigarette butts can start fires (also needs the doCigaretteFire game rule)")
            .translation("tobacco.configuration.cigarette_fire").define("cigarette_fire", true);
    public static final ModConfigSpec.BooleanValue VAPE_OVERCHARGE_EXPLOSION = SERVER.comment("A vape left on a charger when full can rarely explode")
            .translation("tobacco.configuration.vape_overcharge_explosion").define("vape_overcharge_explosion", false);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_FAMILIES = SERVER
            .comment("Product families removed from the game: cigarette, cigar, pipe, hookah, snus, pouch, snuff, chew, vape, quit_aid, and drink families")
            .translation("tobacco.configuration.disabled_families")
            .defineListAllowEmpty("disabled_families", List.of(), () -> "cigarette", o -> o instanceof String);
    public static final ModConfigSpec.IntValue DAILY_LIMIT = SERVER.comment("Uses per in-game day when both health and addiction are disabled (0 = unlimited)")
            .translation("tobacco.configuration.daily_limit").defineInRange("daily_limit", 10, 0, 1000);
    public static final ModConfigSpec.IntValue NICOTINE_DECAY_SECONDS = SERVER.comment("Seconds for the nicotine gauge to drop by 1 point")
            .translation("tobacco.configuration.nicotine_decay_seconds").defineInRange("nicotine_decay_seconds", 30, 1, 3600);
    public static final ModConfigSpec.IntValue DRYING_TIME = SERVER.comment("Ticks a leaf needs on a drying rack (24000 = 1 day)")
            .translation("tobacco.configuration.drying_time").defineInRange("drying_time", 24000, 20, 1_000_000);
    public static final ModConfigSpec.IntValue RAIN_MOLD_SECONDS = SERVER.comment("Rain exposure before leaves on an open-air rack go moldy (0 = never)")
            .translation("tobacco.configuration.rain_mold_seconds").defineInRange("rain_mold_seconds", 60, 0, 100_000);
    public static final ModConfigSpec.DoubleValue FE_COST_MULTIPLIER = SERVER.comment("Multiplier on the FE consumption of every machine")
            .translation("tobacco.configuration.fe_cost_multiplier").defineInRange("fe_cost_multiplier", 1.0, 0.0, 100.0);
    public static final ModConfigSpec.BooleanValue GIVE_QUEST_BOOK = SERVER.comment("Give every player a quest book the first time they join")
            .translation("tobacco.configuration.give_quest_book").define("give_quest_book", true);

    static { SERVER.pop().push("alcohol"); }

    public static final ModConfigSpec.BooleanValue ALCOHOL_ENABLED = SERVER.comment("Enable the whole alcohol branch")
            .translation("tobacco.configuration.alcohol_enabled").define("alcohol_enabled", true);
    public static final ModConfigSpec.BooleanValue ALCOHOL_ADDICTION_ENABLED = SERVER.comment("Alcohol dependency and withdrawal")
            .translation("tobacco.configuration.alcohol_addiction_enabled").define("alcohol_addiction_enabled", true);
    public static final ModConfigSpec.BooleanValue LIVER_HEALTH_ENABLED = SERVER.comment("Liver health")
            .translation("tobacco.configuration.liver_health_enabled").define("liver_health_enabled", true);
    public static final ModConfigSpec.BooleanValue ALCOHOL_COMA = SERVER.comment("Alcohol coma at 100")
            .translation("tobacco.configuration.alcohol_coma").define("alcohol_coma", true);
    public static final ModConfigSpec.BooleanValue METHANOL_ENABLED = SERVER.comment("Badly cut distillations give rotgut")
            .translation("tobacco.configuration.methanol_enabled").define("methanol_enabled", true);
    public static final ModConfigSpec.BooleanValue DRUNK_CHAT = SERVER.comment("Garble the chat messages of drunk players")
            .translation("tobacco.configuration.drunk_chat").define("drunk_chat", false);
    public static final ModConfigSpec.BooleanValue MILK_CLEARS_ALCOHOL = SERVER.comment("Milk resets blood alcohol to 0")
            .translation("tobacco.configuration.milk_clears_alcohol").define("milk_clears_alcohol", false);

    static { SERVER.pop(); }

    public static final ModConfigSpec SERVER_SPEC = SERVER.build();

    // ---------------- Client ----------------
    private static final ModConfigSpec.Builder CLIENT = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue WARNING_SCREEN = CLIENT.comment("Show the warning screen on the next launch")
            .translation("tobacco.configuration.warning_screen").define("warning_screen", true);
    public static final ModConfigSpec.EnumValue<HudPosition> HUD_POSITION = CLIENT.comment("Where the nicotine gauge is drawn")
            .translation("tobacco.configuration.hud_position").defineEnum("hud_position", HudPosition.HOTBAR_RIGHT);
    public static final ModConfigSpec.DoubleValue DRUNK_CAMERA_INTENSITY = CLIENT.comment("Camera sway when drunk or in withdrawal (0 = off)")
            .translation("tobacco.configuration.drunk_camera_intensity").defineInRange("drunk_camera_intensity", 1.0, 0.0, 2.0);
    public static final ModConfigSpec.BooleanValue WITHDRAWAL_VIGNETTE = CLIENT.comment("Grey vignette during withdrawal")
            .translation("tobacco.configuration.withdrawal_vignette").define("withdrawal_vignette", true);
    public static final ModConfigSpec.BooleanValue REDUCED_PARTICLES = CLIENT.comment("Fewer smoke particles")
            .translation("tobacco.configuration.reduced_particles").define("reduced_particles", false);

    public static final ModConfigSpec CLIENT_SPEC = CLIENT.build();

    public static Realism realism() {
        return REALISM_MODE.get();
    }

    public static boolean familyDisabled(String family) {
        return DISABLED_FAMILIES.get().contains(family);
    }
}
