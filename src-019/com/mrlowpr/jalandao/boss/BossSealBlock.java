package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

public class BossSealBlock extends Block {
   public static final BooleanProperty DORMANT = BooleanProperty.create("dormant");
   public static final int REST_TICKS = 24000;
   private static final int CONFIRM_TICKS = 120;
   private static final Map<UUID, BossSealBlock.Pending> PENDING = new HashMap<>();
   private final BossKind kind;

   public static void clearPending() {
      PENDING.clear();
   }

   public BossSealBlock(BossKind var1, Properties var2) {
      super(var2);
      this.kind = var1;
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(DORMANT, false));
   }

   public BossKind kind() {
      return this.kind;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> var1) {
      var1.add(new Property[]{DORMANT});
   }

   public InteractionResult use(BlockState var1, Level var2, BlockPos var3, Player var4, InteractionHand var5, BlockHitResult var6) {
      if (var5 != InteractionHand.MAIN_HAND) {
         return InteractionResult.PASS;
      } else if (var4 instanceof ServerPlayer var7) {
         if ((Boolean)var1.getValue(DORMANT)) {
            Cultivation.say(var7, ChatFormatting.GRAY, "message.jalandao.boss.seal_dormant");
            return InteractionResult.CONSUME;
         } else {
            long var8 = var2.getGameTime();
            BossSealBlock.Pending var10 = PENDING.get(var4.getUUID());
            if (var10 != null && var10.pos().equals(var3) && var8 <= var10.until()) {
               PENDING.remove(var4.getUUID());
               if (BossSummoning.summon((ServerLevel)var2, var3.above(), this.kind, var3, var7)) {
                  var2.setBlock(var3, (BlockState)var1.setValue(DORMANT, true), 3);
                  var2.scheduleTick(var3, this, 24000);
               }

               return InteractionResult.CONSUME;
            } else {
               PENDING.put(var4.getUUID(), new BossSealBlock.Pending(var3.immutable(), var8 + 120L));
               Cultivation.say(
                  var7,
                  ChatFormatting.YELLOW,
                  "message.jalandao.boss.seal_info",
                  Component.translatable(this.kind.nameKey()),
                  Component.translatable(this.kind.realm.key())
               );
               if (!CultivationData.get(var7).realm.atLeast(this.kind.realm)) {
                  Cultivation.say(var7, ChatFormatting.RED, "message.jalandao.boss.seal_weak");
               }

               return InteractionResult.CONSUME;
            }
         }
      } else {
         return InteractionResult.SUCCESS;
      }
   }

   public void tick(BlockState var1, ServerLevel var2, BlockPos var3, RandomSource var4) {
      if ((Boolean)var1.getValue(DORMANT)) {
         var2.setBlock(var3, (BlockState)var1.setValue(DORMANT, false), 3);
      }
   }

   private static record Pending(BlockPos pos, long until) {
   }
}
