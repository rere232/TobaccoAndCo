package ch.rere232.tobacco.registry;

import net.minecraft.world.level.GameRules;

/** Game rule {@code doCigaretteFire} (section 5). */
public final class ModGameRules {
    private ModGameRules() {}

    public static GameRules.Key<GameRules.BooleanValue> DO_CIGARETTE_FIRE;

    public static void register() {
        DO_CIGARETTE_FIRE = GameRules.register("doCigaretteFire", GameRules.Category.UPDATES, GameRules.BooleanValue.create(true));
    }
}
