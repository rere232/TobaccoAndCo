package ch.rere232.tobacco.product;

import java.util.Collection;
import java.util.HashMap;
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
import net.minecraft.world.item.Item;

/** Loads {@link ProductDefinition}s (server side). One instance per data directory. */
public class ProductManager extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().create();
    public static final ProductManager SMOKABLES = new ProductManager("smokables");
    public static final ProductManager DRINKS = new ProductManager("drinks");

    private final String directory;
    private Map<Item, ProductDefinition> byItem = Map.of();

    private ProductManager(String directory) {
        super(GSON, directory);
        this.directory = directory;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> entries, ResourceManager manager, ProfilerFiller profiler) {
        Map<Item, ProductDefinition> map = new HashMap<>();
        entries.forEach((id, json) -> ProductDefinition.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(err -> TobaccoMod.LOGGER.error("Invalid {} definition {}: {}", directory, id, err))
                .ifPresent(def -> map.put(def.item(), def)));
        byItem = Map.copyOf(map);
        TobaccoMod.LOGGER.info("Loaded {} {} definitions", byItem.size(), directory);
    }

    @Nullable
    public ProductDefinition get(Item item) {
        return byItem.get(item);
    }

    public Collection<ProductDefinition> all() {
        return byItem.values();
    }

    /** Looks an item up in both directories. */
    @Nullable
    public static ProductDefinition lookup(Item item) {
        ProductDefinition d = SMOKABLES.get(item);
        return d != null ? d : DRINKS.get(item);
    }
}
