package com.mrlowpr.jalandao.registry;

import com.mrlowpr.jalandao.beast.BeastEntity;
import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.boss.BloodElderEntity;
import com.mrlowpr.jalandao.boss.JadeTigerEntity;
import com.mrlowpr.jalandao.boss.TombRemnantEntity;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.protection.Protection;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.SpawnPlacements.Type;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@EventBusSubscriber(
   modid = "jalandao",
   bus = Bus.MOD
)
public final class ModEntities {
   private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "jalandao");
   public static final RegistryObject<EntityType<JadeTigerEntity>> JADE_TIGER = ENTITIES.register(
      "jade_tiger", () -> Builder.of(JadeTigerEntity::new, MobCategory.MONSTER).sized(1.7F, 1.7F).clientTrackingRange(10).build("jade_tiger")
   );
   public static final RegistryObject<EntityType<TombRemnantEntity>> TOMB_REMNANT = ENTITIES.register(
      "tomb_remnant", () -> Builder.of(TombRemnantEntity::new, MobCategory.MONSTER).sized(0.7F, 2.1F).clientTrackingRange(10).fireImmune().build("tomb_remnant")
   );
   public static final RegistryObject<EntityType<BloodElderEntity>> BLOOD_ELDER = ENTITIES.register(
      "blood_elder", () -> Builder.of(BloodElderEntity::new, MobCategory.MONSTER).sized(0.95F, 2.65F).clientTrackingRange(10).fireImmune().build("blood_elder")
   );
   public static final RegistryObject<EntityType<CultivatorEntity>> CULTIVATOR = ENTITIES.register(
      "cultivator", () -> Builder.of(CultivatorEntity::new, MobCategory.MISC).sized(0.6F, 1.95F).clientTrackingRange(10).build("cultivator")
   );
   private static final Map<BeastKind, RegistryObject<EntityType<BeastEntity>>> BEASTS = new EnumMap<>(BeastKind.class);

   private ModEntities() {
   }

   public static EntityType<BeastEntity> beast(BeastKind kind) {
      return (EntityType<BeastEntity>)BEASTS.get(kind).get();
   }

   @SubscribeEvent
   public static void placements(SpawnPlacementRegisterEvent event) {
      for (BeastKind kind : BeastKind.values()) {
         event.register(
            beast(kind),
            Type.ON_GROUND,
            Types.MOTION_BLOCKING_NO_LEAVES,
            (type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random)
                  && (reason != MobSpawnType.NATURAL || !Protection.isProtected(level.getLevel(), pos)),
            Operation.REPLACE
         );
      }
   }

   public static void register(IEventBus bus) {
      ENTITIES.register(bus);
   }

   @SubscribeEvent
   public static void attributes(EntityAttributeCreationEvent event) {
      for (BeastKind kind : BeastKind.values()) {
         event.put(beast(kind), BeastEntity.attributes(kind).build());
      }

      event.put((EntityType)CULTIVATOR.get(), CultivatorEntity.attributes().build());
      event.put((EntityType)JADE_TIGER.get(), JadeTigerEntity.attributes().build());
      event.put((EntityType)TOMB_REMNANT.get(), TombRemnantEntity.attributes().build());
      event.put((EntityType)BLOOD_ELDER.get(), BloodElderEntity.attributes().build());
   }

   static {
      for (BeastKind kind : BeastKind.values()) {
         BEASTS.put(
            kind,
            ENTITIES.register(
               kind.id,
               () -> {
                  Builder<BeastEntity> builder = Builder.of((type, level) -> new BeastEntity(type, level, kind), MobCategory.MONSTER)
                     .sized(kind.width, kind.height)
                     .clientTrackingRange(10);
                  if (kind == BeastKind.FENGHUANG || kind == BeastKind.JINSHA_XIE) {
                     builder.fireImmune();
                  }

                  return builder.build(kind.id);
               }
            )
         );
      }
   }
}
