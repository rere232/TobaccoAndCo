package ch.rere232.tobacco.quest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import ch.rere232.tobacco.TobaccoMod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** Loads the quest book from {@code data/<ns>/quests/} (server side). Datapacks can add, replace or remove quests. */
public class QuestManager extends SimpleJsonResourceReloadListener {
    public static final QuestManager INSTANCE = new QuestManager();
    /** Chapters shown first, in this order; any other chapter follows alphabetically. */
    private static final List<String> CHAPTER_ORDER = List.of("tobacco", "cellar", "wellbeing");

    private Map<ResourceLocation, QuestDefinition> quests = Map.of();
    private List<String> chapters = List.of();

    private QuestManager() {
        super(new GsonBuilder().create(), "quests");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> entries, ResourceManager manager, ProfilerFiller profiler) {
        List<Map.Entry<ResourceLocation, QuestDefinition>> loaded = new ArrayList<>();
        entries.forEach((id, json) -> QuestDefinition.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(err -> TobaccoMod.LOGGER.error("Invalid quest {}: {}", id, err))
                .ifPresent(def -> loaded.add(Map.entry(id, def))));
        loaded.sort(Comparator.<Map.Entry<ResourceLocation, QuestDefinition>>comparingInt(e -> chapterRank(e.getValue().chapter()))
                .thenComparing(e -> e.getValue().chapter())
                .thenComparingInt(e -> e.getValue().order())
                .thenComparing(e -> e.getKey().toString()));
        Map<ResourceLocation, QuestDefinition> map = new LinkedHashMap<>();
        List<String> chapterList = new ArrayList<>();
        for (var e : loaded) {
            map.put(e.getKey(), e.getValue());
            if (!chapterList.contains(e.getValue().chapter())) chapterList.add(e.getValue().chapter());
        }
        for (var e : map.entrySet()) {
            for (ResourceLocation r : e.getValue().requires()) {
                if (!map.containsKey(r)) TobaccoMod.LOGGER.warn("Quest {} requires unknown quest {}", e.getKey(), r);
            }
        }
        quests = java.util.Collections.unmodifiableMap(map);
        chapters = List.copyOf(chapterList);
        TobaccoMod.LOGGER.info("Loaded {} quests in {} chapters", quests.size(), chapters.size());
    }

    private static int chapterRank(String chapter) {
        int i = CHAPTER_ORDER.indexOf(chapter);
        return i < 0 ? CHAPTER_ORDER.size() : i;
    }

    /** Every quest, sorted by chapter then order. */
    public Map<ResourceLocation, QuestDefinition> all() {
        return quests;
    }

    public List<String> chapters() {
        return chapters;
    }

    @Nullable
    public QuestDefinition get(ResourceLocation id) {
        return quests.get(id);
    }
}
