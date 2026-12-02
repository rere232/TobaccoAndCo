package ch.rere232.tobacco.command;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import ch.rere232.tobacco.alcohol.AlcoholData;
import ch.rere232.tobacco.network.ModNetwork;
import ch.rere232.tobacco.nicotine.NicotineData;
import ch.rere232.tobacco.registry.ModAttachments;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** {@code /tobacco stats|set|reset} (op level 2), section 10. */
public final class TobaccoCommand {
    private TobaccoCommand() {}

    private enum Value {
        NICOTINE("nicotine", (p, v) -> p.getData(ModAttachments.NICOTINE).setNicotine(v)),
        CUMULATIVE("cumulative", (p, v) -> p.getData(ModAttachments.NICOTINE).setCumulative(v)),
        TOLERANCE("tolerance", (p, v) -> p.getData(ModAttachments.NICOTINE).setTolerance(v)),
        LUNG_HEALTH("lung_health", (p, v) -> p.getData(ModAttachments.NICOTINE).setLungHealth(v)),
        STAGE("stage", (p, v) -> p.getData(ModAttachments.NICOTINE).setStage(Math.round(v))),
        ALCOHOL("alcohol", (p, v) -> p.getData(ModAttachments.ALCOHOL).setBac(v)),
        ALCOHOL_TOLERANCE("alcohol_tolerance", (p, v) -> p.getData(ModAttachments.ALCOHOL).setTolerance(v)),
        ALCOHOL_STAGE("alcohol_stage", (p, v) -> p.getData(ModAttachments.ALCOHOL).setStage(Math.round(v))),
        LIVER_HEALTH("liver_health", (p, v) -> p.getData(ModAttachments.ALCOHOL).setLiverHealth(v));

        final String name;
        final BiConsumer<ServerPlayer, Float> setter;

        Value(String name, BiConsumer<ServerPlayer, Float> setter) {
            this.name = name;
            this.setter = setter;
        }
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set");
        for (Value v : Value.values()) {
            set.then(Commands.literal(v.name)
                    .then(Commands.argument("amount", FloatArgumentType.floatArg(0))
                            .executes(ctx -> set(ctx, List.of(ctx.getSource().getPlayerOrException()), v))
                            .then(Commands.argument("targets", EntityArgument.players())
                                    .executes(ctx -> set(ctx, EntityArgument.getPlayers(ctx, "targets"), v)))));
        }

        dispatcher.register(Commands.literal("tobacco")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("stats")
                        .executes(ctx -> stats(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> stats(ctx.getSource(), EntityArgument.getPlayer(ctx, "target")))))
                .then(set)
                .then(Commands.literal("reset")
                        .executes(ctx -> reset(ctx.getSource(), List.of(ctx.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> reset(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets"))))));
    }

    private static String f(double v) {
        return String.format("%.1f", v);
    }

    private static int stats(CommandSourceStack src, ServerPlayer player) {
        NicotineData d = player.getData(ModAttachments.NICOTINE);
        AlcoholData a = player.getData(ModAttachments.ALCOHOL);
        src.sendSuccess(() -> Component.translatable("commands.tobacco.stats", player.getDisplayName(),
                f(d.nicotine()), f(d.tolerance()), Component.translatable("stage.tobacco." + d.stage()),
                f(d.cumulative()), f(d.lungHealth()), f(d.cleanDays())), false);
        src.sendSuccess(() -> Component.translatable("commands.tobacco.stats_alcohol",
                f(a.bac()), f(a.tolerance()), Component.translatable("stage.tobacco.alcohol." + a.stage()),
                f(a.cumulative()), f(a.liverHealth()), f(a.cleanDays())), false);
        return 1;
    }

    private static int set(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> players, Value value) {
        float amount = FloatArgumentType.getFloat(ctx, "amount");
        for (ServerPlayer p : players) {
            value.setter.accept(p, amount);
            ModNetwork.sync(p);
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.tobacco.set", value.name, amount, players.size()), true);
        return players.size();
    }

    private static int reset(CommandSourceStack src, Collection<ServerPlayer> players) {
        for (ServerPlayer p : players) {
            p.getData(ModAttachments.NICOTINE).reset();
            p.getData(ModAttachments.ALCOHOL).reset();
            ModNetwork.sync(p);
        }
        src.sendSuccess(() -> Component.translatable("commands.tobacco.reset", players.size()), true);
        return players.size();
    }
}
