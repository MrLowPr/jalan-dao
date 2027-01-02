package com.mrlowpr.jalandao.registry;

import com.mrlowpr.jalandao.JalanDao;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
   private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "jalandao");
   public static final RegistryObject<SoundEvent> MEDITATE = add("meditate");
   public static final RegistryObject<SoundEvent> BREAKTHROUGH = add("breakthrough");
   public static final RegistryObject<SoundEvent> FLIGHT = add("flight");
   public static final RegistryObject<SoundEvent> GONG = add("gong");
   public static final RegistryObject<SoundEvent> CHIME = add("chime");
   public static final RegistryObject<SoundEvent> MUSIC_MENU = add("music.menu");
   public static final RegistryObject<SoundEvent> MUSIC_WORLD = add("music.world");
   public static final RegistryObject<SoundEvent> MUSIC_ARENA = add("music.arena");

   private ModSounds() {
   }

   private static RegistryObject<SoundEvent> add(String var0) {
      return SOUNDS.register(var0, () -> SoundEvent.createVariableRangeEvent(JalanDao.id(var0)));
   }

   public static void register(IEventBus var0) {
      SOUNDS.register(var0);
   }
}
