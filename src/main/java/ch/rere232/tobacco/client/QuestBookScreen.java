package ch.rere232.tobacco.client;

import java.util.ArrayList;
import java.util.List;

import ch.rere232.tobacco.network.ClaimQuestPayload;
import ch.rere232.tobacco.network.QuestBookPayload;
import ch.rere232.tobacco.network.QuestBookPayload.Quest;
import ch.rere232.tobacco.network.QuestBookPayload.State;
import ch.rere232.tobacco.quest.ClientQuests;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** Quest book: chapter tabs, the chapter's quests on the left, the selected quest on the right. */
public class QuestBookScreen extends Screen {
    private static final int W = 320, H = 210;
    private static final int LIST_X = 8, LIST_Y = 40, LIST_W = 120, ROW = 20;
    private static final int DETAIL_X = 136, DETAIL_W = W - DETAIL_X - 8;
    private static final int GREEN = 0x2E7D32, GOLD = 0xB8860B, GREY = 0x7A6A5A;

    private final GuiTheme theme = GuiTheme.WOOD;
    private static String chapter;
    private static ResourceLocation selected;
    private int scroll;
    private int left, top;
    private final List<ThemedButton> tabs = new ArrayList<>();
    private ThemedButton claim;

    public QuestBookScreen() {
        super(Component.translatable("quest.tobacco.ui.title"));
    }

    private QuestBookPayload book() {
        return ClientQuests.book();
    }

    private List<Quest> chapterQuests() {
        List<Quest> out = new ArrayList<>();
        if (book() == null) return out;
        for (Quest q : book().quests()) if (q.chapter().equals(chapter)) out.add(q);
        return out;
    }

    private Quest selectedQuest() {
        if (book() == null || selected == null) return null;
        for (Quest q : book().quests()) if (q.id().equals(selected) && q.chapter().equals(chapter)) return q;
        return null;
    }

    private int listRows() {
        return (H - LIST_Y - 8 - 4) / ROW;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        tabs.clear();
        List<String> chapters = book() == null ? List.of() : book().chapters();
        if (chapter == null || !chapters.contains(chapter)) chapter = chapters.isEmpty() ? null : chapters.getFirst();
        int n = Math.max(1, chapters.size());
        int tabW = (W - 16 - (n - 1) * 3) / n;
        for (int i = 0; i < chapters.size(); i++) {
            String c = chapters.get(i);
            ThemedButton b = new ThemedButton(theme, left + 8 + i * (tabW + 3), top + 19, tabW, 16,
                    Component.translatable("quest.tobacco.chapter." + c), () -> selectChapter(c));
            tabs.add(addRenderableWidget(b));
        }
        claim = addRenderableWidget(new ThemedButton(theme, left + W - 8 - 64, top + H - 8 - 18, 64, 18,
                Component.translatable("quest.tobacco.ui.claim"), this::claimSelected));
        refresh();
    }

    private void selectChapter(String c) {
        chapter = c;
        scroll = 0;
        selected = null;
        refresh();
    }

    /** Called when new data arrives from the server. */
    public void refresh() {
        List<String> chapters = book() == null ? List.of() : book().chapters();
        for (int i = 0; i < tabs.size() && i < chapters.size(); i++) tabs.get(i).active = !chapters.get(i).equals(chapter);
        List<Quest> quests = chapterQuests();
        if (selectedQuest() == null) {
            // first quest that needs attention, else the first one
            selected = quests.stream().filter(q -> q.state() == State.READY).findFirst()
                    .or(() -> quests.stream().filter(q -> q.state() == State.ACTIVE).findFirst())
                    .or(() -> quests.stream().findFirst())
                    .map(Quest::id).orElse(null);
        }
        scroll = Mth.clamp(scroll, 0, Math.max(0, quests.size() - listRows()));
        Quest q = selectedQuest();
        if (claim != null) {
            claim.visible = q != null && q.state() != State.LOCKED;
            claim.active = q != null && q.state() == State.READY;
            claim.setMessage(Component.translatable(q != null && q.state() == State.CLAIMED ? "quest.tobacco.ui.claimed" : "quest.tobacco.ui.claim"));
        }
    }

    private void claimSelected() {
        Quest q = selectedQuest();
        if (q != null && q.state() == State.READY) PacketDistributor.sendToServer(new ClaimQuestPayload(q.id()));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        List<Quest> quests = chapterQuests();
        int x = left + LIST_X + 2, y = top + LIST_Y + 2;
        for (int i = 0; i < listRows() && scroll + i < quests.size(); i++) {
            if (Gui.in((int) mx, (int) my, x, y + i * ROW, LIST_W - 4, ROW)) {
                selected = quests.get(scroll + i).id();
                refresh();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (Gui.in((int) mx, (int) my, left + LIST_X, top + LIST_Y, LIST_W, H - LIST_Y - 8)) {
            scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, Math.max(0, chapterQuests().size() - listRows()));
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        Gui.panel(g, theme, left, top, W, H);
        g.drawString(font, title, left + 8, top + 7, theme.title, false);
        List<Quest> quests = chapterQuests();
        long done = quests.stream().filter(q -> q.state() == State.CLAIMED).count();
        Component progress = Component.translatable("quest.tobacco.ui.progress", done, quests.size());
        g.drawString(font, progress, left + W - 8 - font.width(progress), top + 7, theme.text, false);

        drawList(g, quests, mouseX, mouseY);
        Gui.inset(g, theme, left + DETAIL_X - 2, top + LIST_Y, DETAIL_W + 4, H - LIST_Y - 8);
        Quest q = selectedQuest();
        if (q == null) {
            Gui.centered(g, font, theme, Component.translatable("quest.tobacco.ui.empty"), left + DETAIL_X + DETAIL_W / 2, top + LIST_Y + 20);
        } else {
            drawDetail(g, q, mouseX, mouseY);
        }
    }

    private void drawList(GuiGraphics g, List<Quest> quests, int mouseX, int mouseY) {
        Gui.inset(g, theme, left + LIST_X, top + LIST_Y, LIST_W, H - LIST_Y - 8);
        int x = left + LIST_X + 2, y = top + LIST_Y + 2;
        for (int i = 0; i < listRows() && scroll + i < quests.size(); i++) {
            Quest q = quests.get(scroll + i);
            int ry = y + i * ROW;
            boolean hover = Gui.in(mouseX, mouseY, x, ry, LIST_W - 4, ROW);
            if (q.id().equals(selected)) g.fill(x, ry, x + LIST_W - 4, ry + ROW, 0x50FFFFFF);
            else if (hover) g.fill(x, ry, x + LIST_W - 4, ry + ROW, 0x25FFFFFF);
            boolean locked = q.state() == State.LOCKED;
            g.renderItem(q.icon(), x + 2, ry + 2);
            if (locked) g.fill(x + 2, ry + 2, x + 18, ry + 18, 0x90C6B49A);
            String mark = switch (q.state()) {
                case CLAIMED -> "✔";
                case READY -> "!";
                default -> "";
            };
            int markColor = q.state() == State.CLAIMED ? GREEN : GOLD;
            int textW = LIST_W - 4 - 22 - (mark.isEmpty() ? 2 : 10);
            String name = Component.translatable(q.key("title")).getString();
            if (font.width(name) > textW) name = font.plainSubstrByWidth(name, textW - font.width("...")) + "...";
            g.drawString(font, name, x + 21, ry + 6, locked ? GREY : theme.text, false);
            if (!mark.isEmpty()) g.drawString(font, mark, x + LIST_W - 4 - 8, ry + 6, markColor, false);
        }
        // scroll bar
        int rows = listRows();
        if (quests.size() > rows) {
            int trackY = top + LIST_Y + 2, trackH = rows * ROW;
            int barH = Math.max(10, trackH * rows / quests.size());
            int barY = trackY + (trackH - barH) * scroll / (quests.size() - rows);
            g.fill(left + LIST_X + LIST_W - 3, barY, left + LIST_X + LIST_W - 1, barY + barH, 0x80000000);
        }
    }

    private void drawDetail(GuiGraphics g, Quest q, int mouseX, int mouseY) {
        int x = left + DETAIL_X + 2, y = top + LIST_Y + 4, w = DETAIL_W - 4;
        g.renderItem(q.icon(), x, y);
        String name = Component.translatable(q.key("title")).getString();
        if (font.width(name) > w - 20) name = font.plainSubstrByWidth(name, w - 20 - font.width("...")) + "...";
        g.drawString(font, name, x + 20, y, theme.title, false);
        Component status = switch (q.state()) {
            case LOCKED -> Component.translatable("quest.tobacco.ui.locked");
            case ACTIVE -> Component.translatable("quest.tobacco.ui.in_progress");
            case READY -> Component.translatable("quest.tobacco.ui.ready");
            case CLAIMED -> Component.translatable("quest.tobacco.ui.claimed");
        };
        int statusColor = switch (q.state()) {
            case LOCKED -> GREY;
            case READY -> GOLD;
            case CLAIMED -> GREEN;
            default -> theme.text;
        };
        g.drawString(font, status, x + 20, y + 9, statusColor, false);
        y += 22;

        for (FormattedCharSequence line : font.split(FormattedText.of(Component.translatable(q.key("description")).getString()), w)) {
            g.drawString(font, line, x, y, theme.text, false);
            y += 9;
        }
        y += 4;

        int rewardsY = top + H - 8 - 18 - 12;
        if (q.state() == State.LOCKED) {
            g.drawString(font, Component.translatable("quest.tobacco.ui.requires"), x, y, theme.title, false);
            y += 10;
            for (ResourceLocation r : q.missing()) {
                if (y > rewardsY - 9) break;
                g.drawString(font, "- " + Component.translatable("quest." + r.getNamespace() + "." + r.getPath() + ".title").getString(), x + 2, y, GREY, false);
                y += 9;
            }
        } else {
            g.drawString(font, Component.translatable("quest.tobacco.ui.tasks"), x, y, theme.title, false);
            y += 10;
            for (QuestBookPayload.Task t : q.tasks()) {
                if (y > rewardsY - 16) break;
                if (!t.icon().isEmpty()) {
                    g.renderItem(t.icon(), x, y);
                    if (t.kind() != 0 && Gui.in(mouseX, mouseY, x, y, 16, 16)) hoveredStack = t.icon();
                }
                String count = t.kind() == 0 ? "" : " " + Math.min(t.progress(), t.total()) + "/" + t.total();
                String check = t.done() ? "✔ " : "";
                int room = w - 20 - font.width(check + count);
                String label = t.label().getString();
                if (font.width(label) > room) label = font.plainSubstrByWidth(label, room - font.width("...")) + "...";
                int color = t.done() ? GREEN : theme.text;
                g.drawString(font, check + label + count, x + 19, y + 4, color, false);
                y += 17;
            }
        }

        // rewards row, left of the claim button
        g.drawString(font, Component.translatable("quest.tobacco.ui.rewards"), x, rewardsY, theme.title, false);
        int rx = x, ry = rewardsY + 11;
        for (ItemStack s : q.rewards()) {
            Gui.slot(g, theme, rx + 1, ry + 1);
            g.renderItem(s, rx + 1, ry + 1);
            g.renderItemDecorations(font, s, rx + 1, ry + 1);
            if (Gui.in(mouseX, mouseY, rx, ry, 18, 18)) hoveredStack = s;
            rx += 19;
        }
        if (q.xp() > 0) {
            Component xp = Component.translatable("quest.tobacco.ui.xp", q.xp());
            g.drawString(font, xp, rx + 3, ry + 5, 0x6A8E1E, false);
        }
    }

    private ItemStack hoveredStack = ItemStack.EMPTY;

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        hoveredStack = ItemStack.EMPTY;
        super.render(g, mouseX, mouseY, partialTick);
        if (!hoveredStack.isEmpty()) g.renderTooltip(font, hoveredStack, mouseX, mouseY);
    }
}
