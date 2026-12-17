package com.baguncatotal;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class ModItems {
    private ModItems() {}

    public static final Item VARINHA_DO_CAOS = register("varinha_do_caos", ChaosWandItem::new,
            new Item.Properties()
                    .durability(120)
                    .rarity(Rarity.EPIC)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final Item PAO_DE_QUEIJO = register("pao_de_queijo",
            p -> new EffectFoodItem(p, List.of(new EffectFoodItem.Eff(MobEffects.SPEED, 20 * 45, 1))),
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));

    public static final Item BRIGADEIRO = register("brigadeiro",
            p -> new EffectFoodItem(p, List.of(
                    new EffectFoodItem.Eff(MobEffects.JUMP_BOOST, 20 * 30, 2),
                    new EffectFoodItem.Eff(MobEffects.LUCK, 20 * 60, 0))),
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.5F).alwaysEdible().build()));

    public static final Item COXINHA = register("coxinha",
            p -> new EffectFoodItem(p, List.of(
                    new EffectFoodItem.Eff(MobEffects.REGENERATION, 20 * 8, 1),
                    new EffectFoodItem.Eff(MobEffects.ABSORPTION, 20 * 30, 1))),
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).build()));

    public static final Item BOMBA_DE_CONFETE = register("bomba_de_confete", ConfettiBombItem::new,
            new Item.Properties().stacksTo(16));

    public static final Item PENA_PLANADORA = register("pena_planadora", GlidingFeatherItem::new,
            new Item.Properties().durability(48));

    public static final Item BILHETE_DOURADO = register("bilhete_dourado", BilheteDouradoItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final Item NARIZ_DE_PALHACO = register("nariz_de_palhaco", NarizDePalhacoItem::new,
            new Item.Properties().stacksTo(16).rarity(Rarity.RARE));

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BaguncaTotal.id(name));
        Item item = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void init() {
        // Só carrega a classe para registrar os itens.
    }
}
