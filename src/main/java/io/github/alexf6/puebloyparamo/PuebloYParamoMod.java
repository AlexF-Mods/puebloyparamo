package io.github.alexf6.puebloyparamo;

import io.github.alexf6.puebloyparamo.block.ModBlocks;
import io.github.alexf6.puebloyparamo.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punto de entrada principal de Pueblo y Páramo.
 * Registra los bloques de arquitectura colonial y de pueblo.
 */
public class PuebloYParamoMod implements ModInitializer {

    public static final String MOD_ID = "puebloyparamo";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModBlocks.init();
        ModItems.init();
        LOGGER.info("Pueblo y Páramo inicializado correctamente.");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
