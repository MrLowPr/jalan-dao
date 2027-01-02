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

   public BossSealBlock(BossKind kind, Properties properties) {
      super(properties);
      this.kind = kind;
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(DORMANT, false));
   }

   public BossKind kind() {
      return this.kind;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{DORMANT});
   }

   public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (hand != InteractionHand.MAIN_HAND) {
         return InteractionResult.PASS;
      } else if (player instanceof ServerPlayer server) {
         if ((Boolean)state.getValue(DORMANT)) {
            Cultivation.say(server, ChatFormatting.GRAY, "message.jalandao.boss.seal_dormant");
            return InteractionResult.CONSUME;
         } else {
            long now = level.getGameTime();
            BossSealBlock.Pending pending = PENDING.get(player.getUUID());
            if (pending != null && pending.pos().equals(pos) && now <= pending.until()) {
               PENDING.remove(player.getUUID());
               if (BossSummoning.summon((ServerLevel)level, pos.above(), this.kind, pos, server)) {
                  level.setBlock(pos, (BlockState)state.setValue(DORMANT, true), 3);
                  level.scheduleTick(pos, this, 24000);
               }

               return InteractionResult.CONSUME;
            } else {
               PENDING.put(player.getUUID(), new BossSealBlock.Pending(pos.immutable(), now + 120L));
               Cultivation.say(
                  server,
                  ChatFormatting.YELLOW,
                  "message.jalandao.boss.seal_info",
                  Component.translatable(this.kind.nameKey()),
                  Component.translatable(this.kind.realm.key())
               );
               if (!CultivationData.get(server).realm.atLeast(this.kind.realm)) {
                  Cultivation.say(server, ChatFormatting.RED, "message.jalandao.boss.seal_weak");
               }

               return InteractionResult.CONSUME;
            }
         }
      } else {
         return InteractionResult.SUCCESS;
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(DORMANT)) {
         level.setBlock(pos, (BlockState)state.setValue(DORMANT, false), 3);
      }
   }

   private static record Pending(BlockPos pos, long until) {
   }
}
