package com.pregnancymod;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.pregnancymod.entity.ChildEntity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = PregnancyMod.MODID)
public class CommonEvents {
    /** Беременные игроки, которые сейчас спят (только серверный поток). */
    private static final Set<UUID> SLEEPERS = new HashSet<>();

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ImpregnateCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        PregnancyData data = player.getData(ModRegistry.PREGNANCY.get());
        UUID id = player.getUUID();

        if (!data.pregnant()) {
            SLEEPERS.remove(id);
            return;
        }

        if (player.isSleeping()) {
            SLEEPERS.add(id);
            return;
        }

        long today = player.level().getDayTime() / 24000L;

        // Игрок только что проснулся: если срок прошёл - рождается ребёнок.
        if (SLEEPERS.remove(id) && data.isDue(today)) {
            giveBirth(player);
            return;
        }

        // Одноразовое напоминание, что срок прошёл.
        if (!data.notified() && data.isDue(today) && player.tickCount % 40 == 0) {
            player.sendSystemMessage(Component.translatable("message.pregnancymod.due"));
            player.setData(ModRegistry.PREGNANCY.get(), new PregnancyData(data.dueDay(), true));
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SLEEPERS.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        SLEEPERS.remove(event.getEntity().getUUID());
    }

    private static void giveBirth(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.setData(ModRegistry.PREGNANCY.get(), PregnancyData.NONE);

        ChildEntity child = new ChildEntity(ModRegistry.CHILD.get(), level);
        child.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
        child.setFollowTarget(player.getUUID());
        level.addFreshEntity(child);

        level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.0D, player.getZ(),
                8, 0.4D, 0.4D, 0.4D, 0.02D);
        player.sendSystemMessage(Component.translatable("message.pregnancymod.born"));
    }
}
