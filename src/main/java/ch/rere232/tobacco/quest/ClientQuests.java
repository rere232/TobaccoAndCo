package ch.rere232.tobacco.quest;

import ch.rere232.tobacco.client.QuestBookScreen;
import ch.rere232.tobacco.network.QuestBookPayload;

import net.minecraft.client.Minecraft;

/** Client copy of the quest book, as last sent by the server. Only loaded on the client. */
public final class ClientQuests {
    private ClientQuests() {}

    private static QuestBookPayload book;

    public static QuestBookPayload book() {
        return book;
    }

    public static void receive(QuestBookPayload payload) {
        book = payload;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof QuestBookScreen screen) screen.refresh();
        else if (payload.open()) mc.setScreen(new QuestBookScreen());
    }
}
