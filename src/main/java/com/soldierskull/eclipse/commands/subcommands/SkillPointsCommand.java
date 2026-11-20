package com.soldierskull.eclipse.commands.subcommands;

import java.util.function.Function;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import com.soldierskull.eclipse.commands.CommandUtil;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.EntityArgument;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.StringTextComponent;

/**
 * /eclipse skillpoints race|faction get|set|add|remove <target> [valor]
 *
 * Controla os pontos de habilidade (os gastos na árvore de habilidades):
 *  - race    = pontos RACIAIS (skills de raça: Vampiro / Lobisomem);
 *  - faction = pontos de FACÇÃO (skills de Caçadores / Cultistas).
 * Os pools são independentes. Não confundir com /eclipse points, que são os pontos de ATRIBUTO.
 * (Os comandos antigos /eclipse skill points e /eclipse skill factionpoints continuam funcionando.)
 */
public class SkillPointsCommand {

    private interface Op {
        void apply(PlayerStats stats, int valor);
    }

    public static LiteralArgumentBuilder<CommandSource> register() {
        return Commands.literal("skillpoints")
                .then(pool("race", "raciais", PlayerStats::getSkillPoints,
                        (stats, v) -> { stats.removeSkillPoints(stats.getSkillPoints()); stats.addSkillPoints(v); },
                        PlayerStats::addSkillPoints, PlayerStats::removeSkillPoints))
                .then(pool("faction", "de facção", PlayerStats::getFactionSkillPoints,
                        (stats, v) -> { stats.removeFactionSkillPoints(stats.getFactionSkillPoints()); stats.addFactionSkillPoints(v); },
                        PlayerStats::addFactionSkillPoints, PlayerStats::removeFactionSkillPoints));
    }

    private static LiteralArgumentBuilder<CommandSource> pool(String literal, String label,
                                                              Function<PlayerStats, Integer> getter,
                                                              Op set, Op add, Op remove) {
        return Commands.literal(literal)
                .then(Commands.literal("get")
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayerEntity player = CommandUtil.getTarget(ctx, "target");
                                    PlayerStats stats = CommandUtil.getStats(player);
                                    report(ctx.getSource(), label, player, getter.apply(stats), false);
                                    return getter.apply(stats);
                                })))
                .then(op("set", label, getter, set))
                .then(op("add", label, getter, add))
                .then(op("remove", label, getter, remove));
    }

    private static LiteralArgumentBuilder<CommandSource> op(String name, String label,
                                                            Function<PlayerStats, Integer> getter, Op op) {
        return Commands.literal(name)
                .then(Commands.argument("target", EntityArgument.player())
                        .then(Commands.argument("valor", IntegerArgumentType.integer(0))
                                .executes(ctx -> {
                                    ServerPlayerEntity player = CommandUtil.getTarget(ctx, "target");
                                    int valor = IntegerArgumentType.getInteger(ctx, "valor");
                                    PlayerStats stats = CommandUtil.getStats(player);
                                    op.apply(stats, valor);
                                    CommandUtil.sync(player, stats);
                                    report(ctx.getSource(), label, player, getter.apply(stats), true);
                                    return getter.apply(stats);
                                })));
    }

    private static void report(CommandSource source, String label, ServerPlayerEntity player, int total, boolean log) {
        source.sendSuccess(new StringTextComponent(
                "Pontos " + label + " de " + player.getName().getString() + " = " + total), log);
    }
}
