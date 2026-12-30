package com.mrlowpr.jalandao.boss;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Jimat pemanggil: membangkitkan bos di mana saja, sekali pakai. */
public class TalismanItem extends Item {
    private final BossKind kind;

    public TalismanItem(BossKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        ServerPlayer player = context.getPlayer() instanceof ServerPlayer s ? s : null;
        if (!BossSummoning.summon((ServerLevel) level, pos, kind, null, player)) return InteractionResult.FAIL;
        if (player == null || !player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.jalandao.talisman.desc", Component.translatable(kind.nameKey()),
                Component.translatable(kind.realm.key())).withStyle(ChatFormatting.GRAY));
    }
}
