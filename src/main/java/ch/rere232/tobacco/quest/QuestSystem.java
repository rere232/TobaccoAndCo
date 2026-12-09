package ch.rere232.tobacco.quest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.network.QuestBookPayload;
import ch.rere232.tobacco.network.QuestBookPayload.State;
import ch.rere232.tobacco.registry.ModAttachments;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModTriggers;
import ch.rere232.tobacco.world.PlayerStats;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of the quest book: evaluates quests for a player, hands out rewards and keeps the client in sync. */
public final class QuestSystem {
    private QuestSystem() {}

    private static final int CHECK_INTERVAL = 100;

    // ------------------------------------------------------------------ evaluation

    private static PlayerStats stats(ServerPlayer p) {
        return p.getData(ModAttachments.STATS);
    }

    private static boolean advancementDone(ServerPlayer p, ResourceLocation id) {
        AdvancementHolder h = p.server.getAdvancements().get(id);
        return h != null && p.getAdvancements().getOrStartProgress(h).isDone();
    }

    static int progress(ServerPlayer p, QuestDefinition.Task t) {
        if (t.advancement().isPresent()) return advancementDone(p, t.advancement().get()) ? 1 : 0;
        Item item = t.item().orElseThrow();
        return Math.min(t.count(), p.getInventory().countItem(item));
    }

    static boolean tasksDone(ServerPlayer p, QuestDefinition q) {
        for (QuestDefinition.Task t : q.tasks()) {
            if (progress(p, t) < t.total()) return false;
        }
        return true;
    }

    /** A quest counts as complete for its followers once claimed or once its tasks are done. */
    static boolean complete(ServerPlayer p, ResourceLocation id) {
        if (stats(p).questClaimed(id.toString())) return true;
        QuestDefinition q = QuestManager.INSTANCE.get(id);
        return q != null && tasksDone(p, q);
    }

    static List<ResourceLocation> missing(ServerPlayer p, QuestDefinition q) {
        List<ResourceLocation> out = new ArrayList<>();
        for (ResourceLocation r : q.requires()) {
            if (QuestManager.INSTANCE.get(r) != null && !complete(p, r)) out.add(r);
        }
        return out;
    }

    public static State state(ServerPlayer p, ResourceLocation id, QuestDefinition q) {
        if (stats(p).questClaimed(id.toString())) return State.CLAIMED;
        if (!missing(p, q).isEmpty()) return State.LOCKED;
        return tasksDone(p, q) ? State.READY : State.ACTIVE;
    }

    private static Component taskLabel(ServerPlayer p, QuestDefinition.Task t) {
        if (t.advancement().isPresent()) {
            ResourceLocation id = t.advancement().get();
            AdvancementHolder h = p.server.getAdvancements().get(id);
            Component title = h != null && h.value().display().isPresent() ? h.value().display().get().getTitle() : Component.literal(id.toString());
            return Component.translatable("quest.tobacco.ui.advancement", title);
        }
        ItemStack stack = new ItemStack(t.item().orElseThrow());
        return Component.translatable(t.consume() ? "quest.tobacco.ui.deliver" : "quest.tobacco.ui.have", stack.getHoverName(), t.count());
    }

    // ------------------------------------------------------------------ sync

    public static void sync(ServerPlayer p, boolean open) {
        if (p.connection == null || !p.connection.hasChannel(QuestBookPayload.TYPE)) return;
        List<QuestBookPayload.Quest> quests = new ArrayList<>();
        for (Map.Entry<ResourceLocation, QuestDefinition> e : QuestManager.INSTANCE.all().entrySet()) {
            QuestDefinition q = e.getValue();
            List<QuestBookPayload.Task> tasks = new ArrayList<>();
            for (QuestDefinition.Task t : q.tasks()) {
                int kind = t.advancement().isPresent() ? 0 : t.consume() ? 2 : 1;
                ItemStack icon = t.item().map(ItemStack::new).orElseGet(() -> {
                    AdvancementHolder h = p.server.getAdvancements().get(t.advancement().get());
                    return h != null && h.value().display().isPresent() ? h.value().display().get().getIcon() : ItemStack.EMPTY;
                });
                tasks.add(new QuestBookPayload.Task(kind, taskLabel(p, t), icon, progress(p, t), t.total()));
            }
            quests.add(new QuestBookPayload.Quest(e.getKey(), q.chapter(), new ItemStack(q.icon()), state(p, e.getKey(), q), tasks,
                    q.rewards().items(), q.rewards().xp(), missing(p, q)));
        }
        PacketDistributor.sendToPlayer(p, new QuestBookPayload(open, QuestManager.INSTANCE.chapters(), quests));
    }

    // ------------------------------------------------------------------ claiming

    public static void claim(ServerPlayer p, ResourceLocation id) {
        QuestDefinition q = QuestManager.INSTANCE.get(id);
        if (q == null || state(p, id, q) != State.READY) {
            sync(p, false);
            return;
        }
        for (QuestDefinition.Task t : q.tasks()) {
            if (t.consume() && t.item().isPresent()) {
                Item item = t.item().get();
                p.getInventory().clearOrCountMatchingItems(s -> s.is(item), t.count(), p.inventoryMenu.getCraftSlots());
            }
        }
        for (ItemStack reward : q.rewards().items()) ItemHandlerHelper.giveItemToPlayer(p, reward.copy());
        if (q.rewards().xp() > 0) p.giveExperiencePoints(q.rewards().xp());
        PlayerStats stats = stats(p);
        stats.claimQuest(id.toString());
        p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.2f);
        p.displayClientMessage(Component.translatable("quest.tobacco.ui.claimed_message",
                Component.translatable("quest." + id.getNamespace() + "." + id.getPath() + ".title")).withStyle(ChatFormatting.GOLD), true);

        boolean all = QuestManager.INSTANCE.all().keySet().stream().allMatch(k -> stats.questClaimed(k.toString()));
        if (all && !QuestManager.INSTANCE.all().isEmpty()) ModTriggers.fire(p, "quest_master");
        sync(p, false);
    }

    // ------------------------------------------------------------------ events

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        PlayerStats stats = stats(p);
        if (!stats.questBookGiven() && TobaccoConfig.GIVE_QUEST_BOOK.get()) {
            ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(ModItems.QUEST_BOOK.get()));
        }
        stats.setQuestBookGiven();
    }

    /** Tells players carrying the book when a quest becomes ready, once per quest. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % CHECK_INTERVAL != 0) return;
        if (!p.getInventory().contains(new ItemStack(ModItems.QUEST_BOOK.get()))) return;
        PlayerStats stats = stats(p);
        for (Map.Entry<ResourceLocation, QuestDefinition> e : QuestManager.INSTANCE.all().entrySet()) {
            ResourceLocation id = e.getKey();
            if (stats.questClaimed(id.toString())) continue;
            if (state(p, id, e.getValue()) == State.READY && stats.notifyQuest(id.toString())) {
                p.sendSystemMessage(Component.translatable("quest.tobacco.ui.ready_message",
                        Component.translatable("quest." + id.getNamespace() + "." + id.getPath() + ".title").withStyle(ChatFormatting.YELLOW)));
                p.level().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 1f);
            }
        }
    }
}
