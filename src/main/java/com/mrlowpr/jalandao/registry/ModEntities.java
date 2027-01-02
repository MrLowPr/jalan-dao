package com.mrlowpr.jalandao.registry;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.beast.BeastEntity;
import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.protection.Protection;
import com.mrlowpr.jalandao.boss.BloodElderEntity;
import com.mrlowpr.jalandao.boss.JadeTigerEntity;
import com.mrlowpr.jalandao.boss.TombRemnantEntity;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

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

    private static final Map<BeastKind, RegistryObject<EntityType<BeastEntity>>> BEASTS = new EnumMap<>(BeastKind.class);

    static {
        for (BeastKind kind : BeastKind.values()) {
            BEASTS.put(kind, ENTITIES.register(kind.id, () -> {
                var builder = EntityType.Builder.<BeastEntity>of((type, level) -> new BeastEntity(type, level, kind), MobCategory.MONSTER)
                        .sized(kind.width, kind.height).clientTrackingRange(10);
                if (kind == BeastKind.FENGHUANG || kind == BeastKind.JINSHA_XIE) builder.fireImmune();
                return builder.build(kind.id);
            }));
        }
    }

    private ModEntities() {}

    public static EntityType<BeastEntity> beast(BeastKind kind) {
        return BEASTS.get(kind).get();
    }

    /** Hanya monster biasa yang muncul secara alami, dan tidak di dalam kota atau sekte. */
    @SubscribeEvent
    public static void placements(SpawnPlacementRegisterEvent event) {
        for (BeastKind kind : BeastKind.values()) {
            event.register(beast(kind), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random)
                            && (reason != MobSpawnType.NATURAL || !Protection.isProtected(level.getLevel(), pos)),
                    SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        for (BeastKind kind : BeastKind.values()) event.put(beast(kind), BeastEntity.attributes(kind).build());
        event.put(CULTIVATOR.get(), CultivatorEntity.attributes().build());
        event.put(JADE_TIGER.get(), JadeTigerEntity.attributes().build());
        event.put(TOMB_REMNANT.get(), TombRemnantEntity.attributes().build());
        event.put(BLOOD_ELDER.get(), BloodElderEntity.attributes().build());
    }
}
