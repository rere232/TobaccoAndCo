package ch.rere232.tobacco.registry;

import java.util.Optional;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ch.rere232.tobacco.TobaccoMod;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * One generic trigger for every mod advancement: {@code {"trigger":"tobacco:event","conditions":{"event":"cough"}}}.
 * Game code fires it with {@link #fire(ServerPlayer, String)}.
 */
public final class ModTriggers {
    private ModTriggers() {}

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, TobaccoMod.MODID);

    public static final Supplier<EventTrigger> EVENT = TRIGGERS.register("event", EventTrigger::new);

    public static void fire(ServerPlayer player, String event) {
        EVENT.get().trigger(player, event);
    }

    public static class EventTrigger extends SimpleCriterionTrigger<EventTrigger.Instance> {
        @Override
        public Codec<Instance> codec() {
            return Instance.CODEC;
        }

        public void trigger(ServerPlayer player, String event) {
            trigger(player, inst -> inst.event().equals(event));
        }

        public record Instance(Optional<ContextAwarePredicate> player, String event) implements SimpleInstance {
            public static final Codec<Instance> CODEC = RecordCodecBuilder.create(i -> i.group(
                    EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                    Codec.STRING.fieldOf("event").forGetter(Instance::event)
            ).apply(i, Instance::new));
        }
    }
}
