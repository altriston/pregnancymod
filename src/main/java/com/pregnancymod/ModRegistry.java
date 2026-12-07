package com.pregnancymod;

import com.pregnancymod.entity.ChildEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModRegistry {
    private ModRegistry() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, PregnancyMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ChildEntity>> CHILD =
            ENTITIES.register("child", () -> EntityType.Builder.<ChildEntity>of(ChildEntity::new, MobCategory.CREATURE)
                    .sized(0.4F, 1.05F)
                    .clientTrackingRange(8)
                    .build("child"));

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, PregnancyMod.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PregnancyData>> PREGNANCY =
            ATTACHMENTS.register("pregnancy", () -> AttachmentType.builder(() -> PregnancyData.NONE)
                    .serialize(PregnancyData.CODEC)
                    .copyOnDeath()
                    .build());
}
