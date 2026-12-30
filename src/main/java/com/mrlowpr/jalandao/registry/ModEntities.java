package com.mrlowpr.jalandao.registry;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.boss.BloodElderEntity;
import com.mrlowpr.jalandao.boss.JadeTigerEntity;
import com.mrlowpr.jalandao.boss.TombRemnantEntity;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = JalanDao.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, JalanDao.MODID);

    public static final RegistryObject<EntityType<JadeTigerEntity>> JADE_TIGER = ENTITIES.register("jade_tiger",
            () -> EntityType.Builder.of(JadeTigerEntity::new, MobCategory.MONSTER).sized(1.7f, 1.7f)
                    .clientTrackingRange(10).build("jade_tiger"));
    public static final RegistryObject<EntityType<TombRemnantEntity>> TOMB_REMNANT = ENTITIES.register("tomb_remnant",
            () -> EntityType.Builder.of(TombRemnantEntity::new, MobCategory.MONSTER).sized(0.7f, 2.1f)
                    .clientTrackingRange(10).fireImmune().build("tomb_remnant"));
    public static final RegistryObject<EntityType<BloodElderEntity>> BLOOD_ELDER = ENTITIES.register("blood_elder",
            () -> EntityType.Builder.of(BloodElderEntity::new, MobCategory.MONSTER).sized(0.95f, 2.65f)
                    .clientTrackingRange(10).fireImmune().build("blood_elder"));

    public static final RegistryObject<EntityType<CultivatorEntity>> CULTIVATOR = ENTITIES.register("cultivator",
            () -> EntityType.Builder.of(CultivatorEntity::new, MobCategory.MISC).sized(0.6f, 1.95f)
                    .clientTrackingRange(10).build("cultivator"));

    private ModEntities() {}

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(CULTIVATOR.get(), CultivatorEntity.attributes().build());
        event.put(JADE_TIGER.get(), JadeTigerEntity.attributes().build());
        event.put(TOMB_REMNANT.get(), TombRemnantEntity.attributes().build());
        event.put(BLOOD_ELDER.get(), BloodElderEntity.attributes().build());
    }
}
