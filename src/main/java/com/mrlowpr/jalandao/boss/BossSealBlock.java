package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Segel penjaga di struktur. Klik dua kali untuk membangkitkan bosnya; pulih setelah satu hari game. */
public class BossSealBlock extends Block {
    public static final BooleanProperty DORMANT = BooleanProperty.create("dormant");
    public static final int REST_TICKS = 24000;
    private static final int CONFIRM_TICKS = 120;

    private record Pending(BlockPos pos, long until) {}

    private static final Map<UUID, Pending> PENDING = new HashMap<>();

    private final BossKind kind;

    public static void clearPending() {
        PENDING.clear();
    }

    public BossSealBlock(BossKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(DORMANT, false));
    }

    public BossKind kind() {
        return kind;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DORMANT);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer server)) return InteractionResult.SUCCESS;
        if (state.getValue(DORMANT)) {
            Cultivation.say(server, ChatFormatting.GRAY, "message.jalandao.boss.seal_dormant");
            return InteractionResult.CONSUME;
        }
        long now = level.getGameTime();
        Pending pending = PENDING.get(player.getUUID());
        if (pending == null || !pending.pos().equals(pos) || now > pending.until()) {
            PENDING.put(player.getUUID(), new Pending(pos.immutable(), now + CONFIRM_TICKS));
            Cultivation.say(server, ChatFormatting.YELLOW, "message.jalandao.boss.seal_info",
                    Component.translatable(kind.nameKey()), Component.translatable(kind.realm.key()));
            if (!CultivationData.get(server).realm.atLeast(kind.realm)) {
                Cultivation.say(server, ChatFormatting.RED, "message.jalandao.boss.seal_weak");
            }
            return InteractionResult.CONSUME;
        }
        PENDING.remove(player.getUUID());
        if (BossSummoning.summon((ServerLevel) level, pos.above(), kind, pos, server)) {
            level.setBlock(pos, state.setValue(DORMANT, true), 3);
            level.scheduleTick(pos, this, REST_TICKS);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(DORMANT)) level.setBlock(pos, state.setValue(DORMANT, false), 3);
    }
}
