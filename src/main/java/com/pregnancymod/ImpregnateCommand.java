package com.pregnancymod;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ImpregnateCommand {
    private ImpregnateCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("impregnate")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> run(ctx.getSource(), EntityArgument.getPlayer(ctx, "target")))));
    }

    private static int run(CommandSourceStack source, ServerPlayer target) throws CommandSyntaxException {
        ServerPlayer sender = source.getPlayerOrException();

        if (sender == target) {
            source.sendFailure(Component.translatable("message.pregnancymod.impregnate.self"));
            return 0;
        }
        if (sender.level() != target.level() || sender.distanceTo(target) > PregnancyMod.MAX_DISTANCE) {
            source.sendFailure(Component.translatable("message.pregnancymod.impregnate.too_far"));
            return 0;
        }

        InteractionHand hand = null;
        if (sender.getMainHandItem().is(Items.DIAMOND_BLOCK)) {
            hand = InteractionHand.MAIN_HAND;
        } else if (sender.getOffhandItem().is(Items.DIAMOND_BLOCK)) {
            hand = InteractionHand.OFF_HAND;
        }
        if (hand == null) {
            source.sendFailure(Component.translatable("message.pregnancymod.impregnate.no_diamond_block"));
            return 0;
        }

        PregnancyData current = target.getData(ModRegistry.PREGNANCY.get());
        if (current.pregnant()) {
            source.sendFailure(Component.translatable("message.pregnancymod.impregnate.already", target.getDisplayName()));
            return 0;
        }

        if (!sender.getAbilities().instabuild) {
            ItemStack stack = sender.getItemInHand(hand);
            stack.shrink(1);
        }

        long today = target.level().getDayTime() / 24000L;
        target.setData(ModRegistry.PREGNANCY.get(), new PregnancyData(today + PregnancyMod.PREGNANCY_DAYS, false));

        source.sendSuccess(() -> Component.translatable("message.pregnancymod.impregnate.success", target.getDisplayName()), false);
        target.sendSystemMessage(Component.translatable("message.pregnancymod.pregnant", PregnancyMod.PREGNANCY_DAYS));
        return 1;
    }
}
