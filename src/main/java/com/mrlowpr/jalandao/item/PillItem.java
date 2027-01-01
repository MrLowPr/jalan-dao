package com.mrlowpr.jalandao.item;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class PillItem extends Item {
    public enum Kind { QI, FOUNDATION, CORE, MARROW }

    private final Kind kind;

    public PillItem(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            if (!consume(server, isLow(stack) ? 0.5 : 1)) return InteractionResultHolder.fail(stack);
            Cultivation.sound(server, SoundEvents.GENERIC_DRINK, 1.2f);
            // jeda agar pil tidak ditelan beruntun
            player.getCooldowns().addCooldown(this, 200);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static final String LOW = "mutu_rendah";

    /** Hasil racikan yang kurang matang: khasiatnya separuh. */
    public static void markLow(ItemStack stack) {
        stack.getOrCreateTag().putBoolean(LOW, true);
    }

    private static boolean isLow(ItemStack stack) {
        return stack.getTag() != null && stack.getTag().getBoolean(LOW);
    }

    @Override
    public Component getName(ItemStack stack) {
        Component name = super.getName(stack);
        return isLow(stack) ? Component.translatable("item.jalandao.pill.low", name) : name;
    }

    private boolean consume(ServerPlayer player, double quality) {
        CultivationData data = CultivationData.get(player);
        switch (kind) {
            case QI -> {
                data.addProgress(quality * 150 * data.root.speed() * data.realm.gain * (data.path == null ? 1 : data.path.pillFactor));
                data.addQi(data.maxQi() * 0.5 * quality);
                Cultivation.say(player, ChatFormatting.AQUA, "message.jalandao.pill_qi");
            }
            case FOUNDATION -> {
                if (data.realm != Realm.QI) return refuse(player);
                data.pillBonus = 0.3 * quality;
                data.addProgress(300 * quality);
                Cultivation.say(player, ChatFormatting.AQUA, "message.jalandao.pill_foundation");
            }
            case CORE -> {
                // hanya berkhasiat di tingkat Bumi
                if (!data.realm.atLeast(Realm.FOUNDATION) || data.realm.tier != Realm.Tier.EARTH) return refuse(player);
                data.addProgress(data.needed() * 0.25 * quality);
                data.pillBonus = 0.2 * quality;
                Cultivation.say(player, ChatFormatting.AQUA, "message.jalandao.pill_core");
            }
            case MARROW -> Cultivation.awaken(player, data);
        }
        Cultivation.commit(player, data);
        return true;
    }

    private static boolean refuse(ServerPlayer player) {
        Cultivation.say(player, ChatFormatting.RED, "message.jalandao.pill_wrong_realm");
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
    }
}
