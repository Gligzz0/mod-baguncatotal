package com.baguncatotal;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Comida que, depois de comida, dá efeitos de poção. */
public class EffectFoodItem extends Item {
    public record Eff(Holder<MobEffect> effect, int durationTicks, int amplifier) {}

    private final List<Eff> effects;

    public EffectFoodItem(Properties properties, List<Eff> effects) {
        super(properties);
        this.effects = effects;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (level instanceof ServerLevel) {
            for (Eff e : effects) {
                entity.addEffect(new MobEffectInstance(e.effect(), e.durationTicks(), e.amplifier()));
            }
        }
        return result;
    }
}
