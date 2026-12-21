package com.tva.multiverse.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.data.MultiverseSavedData;
import com.tva.multiverse.data.TimelineBranch;
import com.tva.multiverse.dimensions.BranchDimensionManager;
import com.tva.multiverse.roles.TvaRoleSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.UUID;

@EventBusSubscriber(modid = MultiverseTVA.MODID)
public final class TvaCommands {

    private TvaCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("tva")
                // Короткая форма: /tva <ник игрока> <роль>
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("role", StringArgumentType.word())
                                .executes(TvaCommands::setRole)))
                .then(Commands.literal("role")
                        .then(Commands.literal("set")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("role", StringArgumentType.word())
                                                .executes(TvaCommands::setRole)))))
                .then(Commands.literal("branch")
                        .then(Commands.literal("list").executes(TvaCommands::listBranches))
                        .then(Commands.literal("prune")
                                .then(Commands.argument("branchId", StringArgumentType.word())
                                        .executes(TvaCommands::pruneBranch)))
                        .then(Commands.literal("tp")
                                .then(Commands.argument("branchId", StringArgumentType.word())
                                        .executes(TvaCommands::teleportBranch)))));
    }

    private static boolean canManage(CommandSourceStack source) {
        if (source.hasPermission(2)) {
            return true;
        }
        return source.getEntity() instanceof ServerPlayer player
                && TvaRoleSystem.has(player, TvaRoleSystem.TvaRole.JUDGE);
    }

    private static int setRole(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) {
        if (!canManage(ctx.getSource())) {
            ctx.getSource().sendFailure(Component.literal("Недостаточно прав").withStyle(ChatFormatting.RED));
            return 0;
        }
        try {
            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
            TvaRoleSystem.TvaRole role = TvaRoleSystem.TvaRole.parse(StringArgumentType.getString(ctx, "role"));
            TvaRoleSystem.setRole(target, role);
            ctx.getSource().sendSuccess(() -> Component.literal("Роль " + target.getGameProfile().getName()
                    + " = " + role).withStyle(ChatFormatting.GOLD), true);
            return 1;
        } catch (Exception e) {
            ctx.getSource().sendFailure(Component.literal("Игрок не найден"));
            return 0;
        }
    }

    private static int listBranches(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) {
        var data = MultiverseSavedData.getOrCreate(ctx.getSource().getServer().overworld());
        if (data.count() == 0) {
            ctx.getSource().sendSuccess(() -> Component.literal("[УВИ] Активных ветвей нет"), false);
            return 1;
        }
        for (TimelineBranch branch : data.getBranches()) {
            Component tp = Component.literal("[ТП] ").withStyle(ChatFormatting.GOLD)
                    .withStyle(s -> s.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                            "/tva branch tp " + branch.branchId())));
            Component prune = Component.literal("[СТЕРЕТЬ]").withStyle(ChatFormatting.RED)
                    .withStyle(s -> s.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                            "/tva branch prune " + branch.branchId())));
            ctx.getSource().sendSuccess(() -> Component.literal("")
                    .append(tp).append(prune).append(" ")
                    .append(Component.literal(branch.dimensionName() + " | " + branch.variantName()
                            + " | " + branch.nexusReason()
                            + " | " + String.format("%.1f%%", branch.instabilityLevel()))), false);
        }
        return 1;
    }

    private static int pruneBranch(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) {
        if (!canManage(ctx.getSource())) {
            ctx.getSource().sendFailure(Component.literal("Недостаточно прав").withStyle(ChatFormatting.RED));
            return 0;
        }
        UUID id = parseId(ctx);
        if (id == null) {
            return 0;
        }
        var data = MultiverseSavedData.getOrCreate(ctx.getSource().getServer().overworld());
        TimelineBranch branch = data.get(id);
        if (branch == null) {
            ctx.getSource().sendFailure(Component.literal("Ветка не найдена"));
            return 0;
        }
        ResourceKey<Level> key = ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                net.minecraft.resources.ResourceLocation.parse(branch.dimensionName()));
        BranchDimensionManager.deleteBranchDimension(ctx.getSource().getServer(), key);
        data.removeBranch(id);
        ctx.getSource().sendSuccess(() -> Component.literal("Ветка стёрта: " + branch.dimensionName()), true);
        return 1;
    }

    private static int teleportBranch(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) {
        if (!(ctx.getSource().getEntity() instanceof ServerPlayer player)) {
            ctx.getSource().sendFailure(Component.literal("Только для игрока"));
            return 0;
        }
        UUID id = parseId(ctx);
        if (id == null) {
            return 0;
        }
        ResourceKey<Level> key = BranchDimensionManager.branchKey(id);
        ServerLevel level = ctx.getSource().getServer().getLevel(key);
        if (level == null) {
            level = BranchDimensionManager.createBranchDimension(ctx.getSource().getServer(), id, 0L);
        }
        BlockPos spawn = level.getSharedSpawnPos();
        player.teleportTo(level, spawn.getX() + 0.5, spawn.getY() + 1.0, spawn.getZ() + 0.5,
                player.getYRot(), player.getXRot());
        return 1;
    }

    private static UUID parseId(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) {
        try {
            return UUID.fromString(StringArgumentType.getString(ctx, "branchId"));
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendFailure(Component.literal("Неверный UUID ветки"));
            return null;
        }
    }
}
