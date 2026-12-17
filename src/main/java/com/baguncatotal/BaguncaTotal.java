package com.baguncatotal;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BaguncaTotal implements ModInitializer {
    public static final String MOD_ID = "bagunca_total";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModBlocks.init();
        ModItems.init();
        ModCreativeTab.init();
        ReinoDaFesta.init();
        ReiPalhacoBoss.init();

        // Quando alguém quebra uma Caixa Misteriosa... acontece QUALQUER coisa!
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (state.is(ModBlocks.CAIXA_MISTERIOSA) && level instanceof ServerLevel serverLevel) {
                MysteryBox.open(serverLevel, player, pos);
            }
        });

        LOGGER.info("Bagunça Total carregado! Que comece a bagunça!");
    }
}
