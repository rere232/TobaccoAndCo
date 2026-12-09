package ch.rere232.tobacco.network;

import ch.rere232.tobacco.alcohol.AlcoholData;
import ch.rere232.tobacco.alcohol.AlcoholSystem;
import ch.rere232.tobacco.nicotine.ClientNicotine;
import ch.rere232.tobacco.nicotine.NicotineData;
import ch.rere232.tobacco.nicotine.NicotineSystem;
import ch.rere232.tobacco.quest.ClientQuests;
import ch.rere232.tobacco.quest.QuestSystem;
import ch.rere232.tobacco.registry.ModAttachments;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    private ModNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("3");
        registrar.playToClient(SyncNicotinePayload.TYPE, SyncNicotinePayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> ClientNicotine.set(payload)));
        registrar.playToClient(QuestBookPayload.TYPE, QuestBookPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> ClientQuests.receive(payload)));
        registrar.playToServer(ClaimQuestPayload.TYPE, ClaimQuestPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) QuestSystem.claim(sp, payload.quest());
                }));
    }

    public static void sync(ServerPlayer player) {
        // fake / mock players (deployers, GameTests) have no channel for our payload
        if (player.connection == null || !player.connection.hasChannel(SyncNicotinePayload.TYPE)) return;
        NicotineData n = player.getData(ModAttachments.NICOTINE);
        AlcoholData a = player.getData(ModAttachments.ALCOHOL);
        long now = player.level().getGameTime();
        PacketDistributor.sendToPlayer(player, new SyncNicotinePayload(n.nicotine(), n.stage(), NicotineSystem.inWithdrawal(player),
                n.craving(now), a.bac(), a.stage(), AlcoholSystem.inWithdrawal(player), a.inComa(now)));
    }
}
