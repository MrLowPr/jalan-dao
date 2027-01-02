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

   public static EntityType<BeastEntity> beast(BeastKind var0) {
      return (EntityType<BeastEntity>)BEASTS.get(var0).get();
   }

   @SubscribeEvent
   public static void placements(SpawnPlacementRegisterEvent var0) {
      for (BeastKind var4 : BeastKind.values()) {
         var0.register(
            beast(var4),
            Type.ON_GROUND,
            Types.MOTION_BLOCKING_NO_LEAVES,
            (var0x, var1, var2, var3, var4x) -> Monster.checkMonsterSpawnRules(var0x, var1, var2, var3, var4x)
                  && (var2 != MobSpawnType.NATURAL || !Protection.isProtected(var1.getLevel(), var3)),
            Operation.REPLACE
         );
      }
   }

   public static void register(IEventBus var0) {
      ENTITIES.register(var0);
   }

   @SubscribeEvent
   public static void attributes(EntityAttributeCreationEvent var0) {
      for (BeastKind var4 : BeastKind.values()) {
         var0.put(beast(var4), BeastEntity.attributes(var4).build());
      }

      var0.put((EntityType)CULTIVATOR.get(), CultivatorEntity.attributes().build());
      var0.put((EntityType)JADE_TIGER.get(), JadeTigerEntity.attributes().build());
      var0.put((EntityType)TOMB_REMNANT.get(), TombRemnantEntity.attributes().build());
      var0.put((EntityType)BLOOD_ELDER.get(), BloodElderEntity.attributes().build());
   }

   static {
      for (BeastKind var3 : BeastKind.values()) {
         BEASTS.put(
            var3,
            ENTITIES.register(
               var3.id,
               () -> {
                  Builder var1 = Builder.of((var1x, var2) -> new BeastEntity(var1x, var2, var3), MobCategory.MONSTER)
                     .sized(var3.width, var3.height)
                     .clientTrackingRange(10);
                  if (var3 == BeastKind.FENGHUANG || var3 == BeastKind.ZHUQUE || var3 == BeastKind.JINSHA_XIE) {
                     var1.fireImmune();
                  }

                  return var1.build(var3.id);
               }
            )
         );
      }
   }
}
