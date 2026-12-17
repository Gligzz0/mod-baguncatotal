package com.baguncatotal;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Bilhete Dourado: ida e volta para o Reino da Festa (reutilizável). */
public class BilheteDouradoItem extends Item {
    public BilheteDouradoItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            player.getCooldowns().addCooldown(stack, 100);
            ReinoDaFesta.travel(serverPlayer, serverLevel);
        }
        return InteractionResult.SUCCESS;
    }
}
