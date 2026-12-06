package com.saiyanpower.entity;

import com.saiyanpower.SaiyanMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SaiyanMod.MODID);

    public static final RegistryObject<EntityType<KiBlastEntity>> KI_BLAST = ENTITIES.register("ki_blast",
            () -> EntityType.Builder.<KiBlastEntity>of(KiBlastEntity::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("ki_blast"));

    public static final RegistryObject<EntityType<GenkidamaEntity>> GENKIDAMA = ENTITIES.register("genkidama",
            () -> EntityType.Builder.<GenkidamaEntity>of(GenkidamaEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .build("genkidama"));

    public static final RegistryObject<EntityType<KamehamehaEntity>> KAMEHAMEHA = ENTITIES.register("kamehameha",
            () -> EntityType.Builder.<KamehamehaEntity>of(KamehamehaEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .build("kamehameha"));

    public static final RegistryObject<EntityType<DragonFistEntity>> DRAGON_FIST = ENTITIES.register("dragon_fist",
            () -> EntityType.Builder.<DragonFistEntity>of(DragonFistEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .build("dragon_fist"));

    public static final RegistryObject<EntityType<MeteorEntity>> METEOR = ENTITIES.register("meteor",
            () -> EntityType.Builder.<MeteorEntity>of(MeteorEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(32)
                    .updateInterval(1)
                    .fireImmune()
                    .build("meteor"));

    public static final RegistryObject<EntityType<MegaGenkidamaEntity>> MEGA_GENKIDAMA = ENTITIES.register("mega_genkidama",
            () -> EntityType.Builder.<MegaGenkidamaEntity>of(MegaGenkidamaEntity::new, MobCategory.MISC)
                    .sized(2.0F, 2.0F)
                    .clientTrackingRange(32)
                    .updateInterval(1)
                    .fireImmune()
                    .build("mega_genkidama"));

    public static final RegistryObject<EntityType<PunchBarrageEntity>> PUNCH_BARRAGE = ENTITIES.register("punch_barrage",
            () -> EntityType.Builder.<PunchBarrageEntity>of(PunchBarrageEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .build("punch_barrage"));

    private ModEntities() {}
}
