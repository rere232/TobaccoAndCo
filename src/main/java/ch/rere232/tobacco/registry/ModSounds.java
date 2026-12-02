package ch.rere232.tobacco.registry;

import ch.rere232.tobacco.TobaccoMod;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sound events of section 11. assets/tobacco/sounds.json maps them onto sound files (vanilla ones by default). */
public final class ModSounds {
    private ModSounds() {}

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, TobaccoMod.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> MATCH_STRIKE = sound("match_strike");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIGHTER_FLICK = sound("lighter_flick");
    public static final DeferredHolder<SoundEvent, SoundEvent> INHALE = sound("inhale");
    public static final DeferredHolder<SoundEvent, SoundEvent> EXHALE = sound("exhale");
    public static final DeferredHolder<SoundEvent, SoundEvent> COUGH_LIGHT = sound("cough_light");
    public static final DeferredHolder<SoundEvent, SoundEvent> COUGH_MEDIUM = sound("cough_medium");
    public static final DeferredHolder<SoundEvent, SoundEvent> COUGH_HEAVY = sound("cough_heavy");
    public static final DeferredHolder<SoundEvent, SoundEvent> SNEEZE = sound("sneeze");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPIT = sound("spit");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOOKAH_BUBBLE = sound("hookah_bubble");
    public static final DeferredHolder<SoundEvent, SoundEvent> EMBER_SIZZLE = sound("ember_sizzle");
    public static final DeferredHolder<SoundEvent, SoundEvent> CIGARETTE_MACHINE = sound("cigarette_machine");
    public static final DeferredHolder<SoundEvent, SoundEvent> FERMENTATION_BUBBLES = sound("fermentation_bubbles");
    public static final DeferredHolder<SoundEvent, SoundEvent> HICCUP = sound("hiccup");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORK_POP = sound("cork_pop");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(TobaccoMod.id(name)));
    }

    public static Holder<SoundEvent> cough(int intensity) {
        return switch (intensity) {
            case 0 -> COUGH_LIGHT;
            case 1 -> COUGH_MEDIUM;
            default -> COUGH_HEAVY;
        };
    }
}
