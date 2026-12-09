package ch.rere232.tobacco.quest;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * One quest of the quest book, loaded from {@code data/<ns>/quests/<id>.json}. Title and description are the
 * translation keys {@code quest.<ns>.<id>.title} and {@code quest.<ns>.<id>.description}.
 *
 * <pre>{@code
 * {
 *   "chapter": "tobacco", "order": 2, "icon": "tobacco:dried_tobacco_leaf",
 *   "requires": ["tobacco:first_harvest"],
 *   "tasks": [ {"advancement": "tobacco:green_thumb"}, {"item": "tobacco:dried_tobacco_leaf", "count": 8, "consume": true} ],
 *   "rewards": { "items": [ {"id": "tobacco:matches", "count": 8} ], "xp": 20 }
 * }
 * }</pre>
 */
public record QuestDefinition(String chapter, int order, Item icon, List<ResourceLocation> requires, List<Task> tasks, Rewards rewards) {
    public static final Codec<QuestDefinition> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("chapter").forGetter(QuestDefinition::chapter),
            Codec.INT.optionalFieldOf("order", 0).forGetter(QuestDefinition::order),
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("icon").forGetter(QuestDefinition::icon),
            ResourceLocation.CODEC.listOf().optionalFieldOf("requires", List.of()).forGetter(QuestDefinition::requires),
            Task.CODEC.listOf().fieldOf("tasks").forGetter(QuestDefinition::tasks),
            Rewards.CODEC.optionalFieldOf("rewards", Rewards.NONE).forGetter(QuestDefinition::rewards)
    ).apply(i, QuestDefinition::new));

    /** Either an advancement to complete or items to carry (and hand in when {@code consume} is set). */
    public record Task(Optional<ResourceLocation> advancement, Optional<Item> item, int count, boolean consume) {
        public static final Codec<Task> CODEC = RecordCodecBuilder.<Task>create(i -> i.group(
                ResourceLocation.CODEC.optionalFieldOf("advancement").forGetter(Task::advancement),
                BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("item").forGetter(Task::item),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(Task::count),
                Codec.BOOL.optionalFieldOf("consume", false).forGetter(Task::consume)
        ).apply(i, Task::new)).validate(t -> t.advancement.isPresent() != t.item.isPresent()
                ? DataResult.success(t) : DataResult.error(() -> "A quest task needs exactly one of 'advancement' or 'item'"));

        public int total() {
            return advancement.isPresent() ? 1 : count;
        }
    }

    public record Rewards(List<ItemStack> items, int xp) {
        public static final Rewards NONE = new Rewards(List.of(), 0);
        public static final Codec<Rewards> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(Rewards::items),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("xp", 0).forGetter(Rewards::xp)
        ).apply(i, Rewards::new));
    }
}
