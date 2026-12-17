package com.baguncatotal;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTab {
    private ModCreativeTab() {}

    public static final CreativeModeTab TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, BaguncaTotal.id("principal")),
            FabricCreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.bagunca_total"))
                    .icon(() -> new ItemStack(ModItems.VARINHA_DO_CAOS))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.VARINHA_DO_CAOS);
                        output.accept(ModItems.BILHETE_DOURADO);
                        output.accept(ModItems.NARIZ_DE_PALHACO);
                        output.accept(ModItems.PENA_PLANADORA);
                        output.accept(ModItems.BOMBA_DE_CONFETE);
                        output.accept(ModItems.PAO_DE_QUEIJO);
                        output.accept(ModItems.BRIGADEIRO);
                        output.accept(ModItems.COXINHA);
                        output.accept(ModBlocks.CAIXA_MISTERIOSA);
                        output.accept(ModBlocks.GELATINA_PULA_PULA);
                        output.accept(ModBlocks.BLOCO_DISCO);
                    })
                    .build());

    public static void init() {
        // Só carrega a classe para registrar a aba criativa.
    }
}
