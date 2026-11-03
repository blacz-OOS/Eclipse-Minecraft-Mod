package com.soldierskull.eclipse.commands;

import com.mojang.brigadier.context.CommandContext;
import com.soldierskull.eclipse.event.eclipse.EclipseEventManager;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Comandos de teste do evento (nível de op 2), sempre no Overworld:
 *   /eclipse event start | stop | status
 * Se o seu /eclipse já existe, a Brigadier junta os dois (mesmo nome de nó).
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class EclipseEventCommand {

    private EclipseEventCommand() { }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("eclipse")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("event")
                                .then(Commands.literal("start").executes(EclipseEventCommand::start))
                                .then(Commands.literal("stop").executes(EclipseEventCommand::stop))
                                .then(Commands.literal("status").executes(EclipseEventCommand::status))));
    }

    private static int start(CommandContext<CommandSource> context) {
        ServerWorld overworld = context.getSource().getServer().overworld();
        EclipseEventManager.start(overworld);
        context.getSource().sendSuccess(new StringTextComponent("Eclipse iniciado no Overworld."), true);
        return 1;
    }

    private static int stop(CommandContext<CommandSource> context) {
        ServerWorld overworld = context.getSource().getServer().overworld();
        if (EclipseEventManager.stop(overworld)) {
            context.getSource().sendSuccess(new StringTextComponent("Eclipse encerrado."), true);
            return 1;
        }
        context.getSource().sendFailure(new StringTextComponent("Não há Eclipse ativo."));
        return 0;
    }

    private static int status(CommandContext<CommandSource> context) {
        ServerWorld overworld = context.getSource().getServer().overworld();
        long endsAt = EclipseEventManager.getActiveEndsAt(overworld);
        long remaining = endsAt == 0L ? 0L : (endsAt - overworld.getGameTime()) / 20L;
        context.getSource().sendSuccess(new StringTextComponent(
                "Eclipse ativo: " + (endsAt != 0L) + " | restam " + remaining + "s | horário "
                        + (overworld.getDayTime() % 24000L) + " | chuva " + overworld.isRaining()
                        + " | tempestade " + overworld.isThundering()), false);
        return 1;
    }
}
