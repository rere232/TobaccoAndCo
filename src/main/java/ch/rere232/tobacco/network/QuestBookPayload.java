package ch.rere232.tobacco.network;

import java.util.ArrayList;
import java.util.List;

import ch.rere232.tobacco.TobaccoMod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Server to client: the player's whole quest book, already evaluated (states, progress, labels). Sent when the
 * book is opened ({@code open}) and after a claim, so the client never needs the quest definitions.
 */
public record QuestBookPayload(boolean open, List<String> chapters, List<Quest> quests) implements CustomPacketPayload {
    public static final Type<QuestBookPayload> TYPE = new Type<>(TobaccoMod.id("quest_book"));

    public enum State { LOCKED, ACTIVE, READY, CLAIMED }

    /** kind: 0 = advancement, 1 = carry items, 2 = hand in items. */
    public record Task(int kind, Component label, ItemStack icon, int progress, int total) {
        public boolean done() {
            return progress >= total;
        }
    }

    public record Quest(ResourceLocation id, String chapter, ItemStack icon, State state, List<Task> tasks,
                        List<ItemStack> rewards, int xp, List<ResourceLocation> missing) {
        public String key(String suffix) {
            return "quest." + id.getNamespace() + "." + id.getPath() + "." + suffix;
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, QuestBookPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.open);
                buf.writeVarInt(p.chapters.size());
                p.chapters.forEach(buf::writeUtf);
                buf.writeVarInt(p.quests.size());
                for (Quest q : p.quests) {
                    buf.writeResourceLocation(q.id);
                    buf.writeUtf(q.chapter);
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, q.icon);
                    buf.writeEnum(q.state);
                    buf.writeVarInt(q.tasks.size());
                    for (Task t : q.tasks) {
                        buf.writeVarInt(t.kind);
                        ComponentSerialization.STREAM_CODEC.encode(buf, t.label);
                        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, t.icon);
                        buf.writeVarInt(t.progress);
                        buf.writeVarInt(t.total);
                    }
                    buf.writeVarInt(q.rewards.size());
                    q.rewards.forEach(s -> ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, s));
                    buf.writeVarInt(q.xp);
                    buf.writeVarInt(q.missing.size());
                    q.missing.forEach(buf::writeResourceLocation);
                }
            },
            buf -> {
                boolean open = buf.readBoolean();
                int nc = buf.readVarInt();
                List<String> chapters = new ArrayList<>(nc);
                for (int i = 0; i < nc; i++) chapters.add(buf.readUtf());
                int nq = buf.readVarInt();
                List<Quest> quests = new ArrayList<>(nq);
                for (int i = 0; i < nq; i++) {
                    ResourceLocation id = buf.readResourceLocation();
                    String chapter = buf.readUtf();
                    ItemStack icon = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
                    State state = buf.readEnum(State.class);
                    int nt = buf.readVarInt();
                    List<Task> tasks = new ArrayList<>(nt);
                    for (int j = 0; j < nt; j++) {
                        tasks.add(new Task(buf.readVarInt(), ComponentSerialization.STREAM_CODEC.decode(buf),
                                ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), buf.readVarInt(), buf.readVarInt()));
                    }
                    int nr = buf.readVarInt();
                    List<ItemStack> rewards = new ArrayList<>(nr);
                    for (int j = 0; j < nr; j++) rewards.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
                    int xp = buf.readVarInt();
                    int nm = buf.readVarInt();
                    List<ResourceLocation> missing = new ArrayList<>(nm);
                    for (int j = 0; j < nm; j++) missing.add(buf.readResourceLocation());
                    quests.add(new Quest(id, chapter, icon, state, tasks, rewards, xp, missing));
                }
                return new QuestBookPayload(open, chapters, quests);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
