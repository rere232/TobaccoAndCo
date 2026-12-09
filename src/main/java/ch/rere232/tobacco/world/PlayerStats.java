package ch.rere232.tobacco.world;

import java.util.HashSet;
import java.util.Set;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/** Collections and counters behind the advancements (sections 7 and 16). */
public class PlayerStats {
    public static final Codec<PlayerStats> CODEC = CompoundTag.CODEC.xmap(PlayerStats::fromTag, PlayerStats::toTag);

    private final Set<String> products = new HashSet<>();
    private final Set<String> drinks = new HashSet<>();
    private final Set<String> wines = new HashSet<>();
    private final Set<String> cocktails = new HashSet<>();
    /** Quest book: rewards already claimed, and quests the player was told are ready. */
    private final Set<String> claimedQuests = new HashSet<>();
    private final Set<String> notifiedQuests = new HashSet<>();
    private boolean questBookGiven;
    private int ashtrayUses;
    private int buttFires;
    private long lastCigar = -1;
    private long lastWhiskyRum = -1;
    private BlockPos smokedHive;
    private long smokedHiveTime = -1;

    /** Returns the number of distinct products consumed. */
    public int addProduct(String id) { products.add(id); return products.size(); }
    public int addDrink(String id) { drinks.add(id); return drinks.size(); }
    public int addWine(String id) { wines.add(id); return wines.size(); }
    public int addCocktail(String id) { cocktails.add(id); return cocktails.size(); }
    public int addAshtrayUse() { return ++ashtrayUses; }
    public int addButtFire() { return ++buttFires; }
    public int productCount() { return products.size(); }

    public boolean questClaimed(String id) { return claimedQuests.contains(id); }
    public void claimQuest(String id) { claimedQuests.add(id); }
    /** Returns true the first time it is called for a quest. */
    public boolean notifyQuest(String id) { return notifiedQuests.add(id); }
    public boolean questBookGiven() { return questBookGiven; }
    public void setQuestBookGiven() { questBookGiven = true; }

    public long lastCigar() { return lastCigar; }
    public void setLastCigar(long t) { lastCigar = t; }
    public long lastWhiskyRum() { return lastWhiskyRum; }
    public void setLastWhiskyRum(long t) { lastWhiskyRum = t; }

    public void smokedHive(BlockPos pos, long time) {
        smokedHive = pos.immutable();
        smokedHiveTime = time;
    }

    public boolean hiveSmoked(BlockPos pos, long now) {
        return smokedHive != null && smokedHive.equals(pos) && now - smokedHiveTime <= 600;
    }

    private static ListTag list(Set<String> s) {
        ListTag l = new ListTag();
        s.forEach(v -> l.add(StringTag.valueOf(v)));
        return l;
    }

    private static void read(CompoundTag t, String key, Set<String> into) {
        for (Tag e : t.getList(key, Tag.TAG_STRING)) into.add(e.getAsString());
    }

    public CompoundTag toTag() {
        CompoundTag t = new CompoundTag();
        t.put("products", list(products));
        t.put("drinks", list(drinks));
        t.put("wines", list(wines));
        t.put("cocktails", list(cocktails));
        t.put("claimed_quests", list(claimedQuests));
        t.put("notified_quests", list(notifiedQuests));
        t.putBoolean("quest_book_given", questBookGiven);
        t.putInt("ashtray_uses", ashtrayUses);
        t.putInt("butt_fires", buttFires);
        t.putLong("last_cigar", lastCigar);
        t.putLong("last_whisky_rum", lastWhiskyRum);
        return t;
    }

    public static PlayerStats fromTag(CompoundTag t) {
        PlayerStats s = new PlayerStats();
        read(t, "products", s.products);
        read(t, "drinks", s.drinks);
        read(t, "wines", s.wines);
        read(t, "cocktails", s.cocktails);
        read(t, "claimed_quests", s.claimedQuests);
        read(t, "notified_quests", s.notifiedQuests);
        s.questBookGiven = t.getBoolean("quest_book_given");
        s.ashtrayUses = t.getInt("ashtray_uses");
        s.buttFires = t.getInt("butt_fires");
        s.lastCigar = t.contains("last_cigar") ? t.getLong("last_cigar") : -1;
        s.lastWhiskyRum = t.contains("last_whisky_rum") ? t.getLong("last_whisky_rum") : -1;
        return s;
    }
}
