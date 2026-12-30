package io.github.alexf6.puebloyparamo.item;

import io.github.alexf6.puebloyparamo.PuebloYParamoMod;
import io.github.alexf6.puebloyparamo.block.ModBlocks;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

/**
 * Registro de los ítems de los bloques de arquitectura.
 */
public final class ModItems {

    private static final List<Item> ALL_ITEMS = new ArrayList<>();
    private static final List<Item> BUILDING_ITEMS = new ArrayList<>();
    private static final List<Item> FUNCTIONAL_ITEMS = new ArrayList<>();

    private static final ResourceKey<CreativeModeTab> PUEBLO_TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            PuebloYParamoMod.id("puebloyparamo")
    );

    // BlockItems: Arquitectura colonial y pueblo
    public static final Item TEJA_BARRO = registerBlockItem(ModBlocks.TEJA_BARRO, BUILDING_ITEMS);
    public static final Item TEJA_BARRO_STAIRS = registerBlockItem(ModBlocks.TEJA_BARRO_STAIRS, BUILDING_ITEMS);
    public static final Item TEJA_BARRO_SLAB = registerBlockItem(ModBlocks.TEJA_BARRO_SLAB, BUILDING_ITEMS);
    public static final Item BAHAREQUE = registerBlockItem(ModBlocks.BAHAREQUE, BUILDING_ITEMS);
    public static final Item BAHAREQUE_ENCALADO = registerBlockItem(ModBlocks.BAHAREQUE_ENCALADO, BUILDING_ITEMS);
    public static final Item ZOCALO_COLONIAL = registerBlockItem(ModBlocks.ZOCALO_COLONIAL, BUILDING_ITEMS);
    public static final Item ADOQUIN_COLONIAL = registerBlockItem(ModBlocks.ADOQUIN_COLONIAL, BUILDING_ITEMS);
    public static final Item ADOQUIN_COLONIAL_STAIRS = registerBlockItem(ModBlocks.ADOQUIN_COLONIAL_STAIRS, BUILDING_ITEMS);
    public static final Item ADOQUIN_COLONIAL_SLAB = registerBlockItem(ModBlocks.ADOQUIN_COLONIAL_SLAB, BUILDING_ITEMS);
    public static final Item ADOQUIN_COLONIAL_WALL = registerBlockItem(ModBlocks.ADOQUIN_COLONIAL_WALL, BUILDING_ITEMS);
    public static final Item BALCON_AZUL = registerBlockItem(ModBlocks.BALCON_AZUL, BUILDING_ITEMS);
    public static final Item BALCON_ROJO = registerBlockItem(ModBlocks.BALCON_ROJO, BUILDING_ITEMS);
    public static final Item BALCON_AMARILLO = registerBlockItem(ModBlocks.BALCON_AMARILLO, BUILDING_ITEMS);
    public static final Item PUERTA_TALLADA = registerBlockItem(ModBlocks.PUERTA_TALLADA, BUILDING_ITEMS);
    public static final Item FAROL_COLONIAL = registerBlockItem(ModBlocks.FAROL_COLONIAL, FUNCTIONAL_ITEMS);

    public static final Item BAHAREQUE_STAIRS = registerBlockItem(ModBlocks.BAHAREQUE_STAIRS, BUILDING_ITEMS);
    public static final Item BAHAREQUE_SLAB = registerBlockItem(ModBlocks.BAHAREQUE_SLAB, BUILDING_ITEMS);
    public static final Item BAHAREQUE_ENCALADO_STAIRS = registerBlockItem(ModBlocks.BAHAREQUE_ENCALADO_STAIRS, BUILDING_ITEMS);
    public static final Item BAHAREQUE_ENCALADO_SLAB = registerBlockItem(ModBlocks.BAHAREQUE_ENCALADO_SLAB, BUILDING_ITEMS);
    public static final Item TAPIA_PISADA = registerBlockItem(ModBlocks.TAPIA_PISADA, BUILDING_ITEMS);
    public static final Item TAPIA_PISADA_STAIRS = registerBlockItem(ModBlocks.TAPIA_PISADA_STAIRS, BUILDING_ITEMS);
    public static final Item TAPIA_PISADA_SLAB = registerBlockItem(ModBlocks.TAPIA_PISADA_SLAB, BUILDING_ITEMS);
    public static final Item TAPIA_PISADA_WALL = registerBlockItem(ModBlocks.TAPIA_PISADA_WALL, BUILDING_ITEMS);
    public static final Item TEJA_ENVEJECIDA = registerBlockItem(ModBlocks.TEJA_ENVEJECIDA, BUILDING_ITEMS);
    public static final Item TEJA_ENVEJECIDA_STAIRS = registerBlockItem(ModBlocks.TEJA_ENVEJECIDA_STAIRS, BUILDING_ITEMS);
    public static final Item TEJA_ENVEJECIDA_SLAB = registerBlockItem(ModBlocks.TEJA_ENVEJECIDA_SLAB, BUILDING_ITEMS);
    public static final Item GUADUA = registerBlockItem(ModBlocks.GUADUA, BUILDING_ITEMS);
    public static final Item ESTERILLA_GUADUA = registerBlockItem(ModBlocks.ESTERILLA_GUADUA, BUILDING_ITEMS);
    public static final Item ESTERILLA_GUADUA_STAIRS = registerBlockItem(ModBlocks.ESTERILLA_GUADUA_STAIRS, BUILDING_ITEMS);
    public static final Item ESTERILLA_GUADUA_SLAB = registerBlockItem(ModBlocks.ESTERILLA_GUADUA_SLAB, BUILDING_ITEMS);
    public static final Item CERCA_GUADUA = registerBlockItem(ModBlocks.CERCA_GUADUA, BUILDING_ITEMS);
    public static final Item ZOCALO_ROJO = registerBlockItem(ModBlocks.ZOCALO_ROJO, BUILDING_ITEMS);
    public static final Item ZOCALO_VERDE = registerBlockItem(ModBlocks.ZOCALO_VERDE, BUILDING_ITEMS);
    public static final Item ZOCALO_AMARILLO = registerBlockItem(ModBlocks.ZOCALO_AMARILLO, BUILDING_ITEMS);
    public static final Item BALCON_VERDE = registerBlockItem(ModBlocks.BALCON_VERDE, BUILDING_ITEMS);
    public static final Item BALCON_BLANCO = registerBlockItem(ModBlocks.BALCON_BLANCO, BUILDING_ITEMS);
    public static final Item PUERTA_AZUL = registerBlockItem(ModBlocks.PUERTA_AZUL, BUILDING_ITEMS);
    public static final Item PUERTA_VERDE = registerBlockItem(ModBlocks.PUERTA_VERDE, BUILDING_ITEMS);
    public static final Item PUERTA_ROJA = registerBlockItem(ModBlocks.PUERTA_ROJA, BUILDING_ITEMS);
    public static final Item VENTANA_MADERA = registerBlockItem(ModBlocks.VENTANA_MADERA, BUILDING_ITEMS);
    public static final Item VENTANA_AZUL = registerBlockItem(ModBlocks.VENTANA_AZUL, BUILDING_ITEMS);
    public static final Item VENTANA_VERDE = registerBlockItem(ModBlocks.VENTANA_VERDE, BUILDING_ITEMS);
    public static final Item VENTANA_ROJA = registerBlockItem(ModBlocks.VENTANA_ROJA, BUILDING_ITEMS);
    public static final Item MACETA_GERANIOS = registerBlockItem(ModBlocks.MACETA_GERANIOS, FUNCTIONAL_ITEMS);
    public static final Item MACETA_NOVIOS = registerBlockItem(ModBlocks.MACETA_NOVIOS, FUNCTIONAL_ITEMS);
    public static final Item MACETA_MARGARITAS = registerBlockItem(ModBlocks.MACETA_MARGARITAS, FUNCTIONAL_ITEMS);
    public static final Item LETRERO_TIENDA = registerBlockItem(ModBlocks.LETRERO_TIENDA, FUNCTIONAL_ITEMS);
    public static final Item LETRERO_TALLER = registerBlockItem(ModBlocks.LETRERO_TALLER, FUNCTIONAL_ITEMS);
    public static final Item LETRERO_FONDA = registerBlockItem(ModBlocks.LETRERO_FONDA, FUNCTIONAL_ITEMS);
    public static final Item LETRERO_PANADERIA = registerBlockItem(ModBlocks.LETRERO_PANADERIA, FUNCTIONAL_ITEMS);
    public static final Item LETRERO_SOMBREROS = registerBlockItem(ModBlocks.LETRERO_SOMBREROS, FUNCTIONAL_ITEMS);
    public static final Item LETRERO_MUSICA = registerBlockItem(ModBlocks.LETRERO_MUSICA, FUNCTIONAL_ITEMS);
    public static final Item CORTINA_METALICA = registerBlockItem(ModBlocks.CORTINA_METALICA, FUNCTIONAL_ITEMS);
    public static final Item CORTINA_METALICA_AZUL = registerBlockItem(ModBlocks.CORTINA_METALICA_AZUL, FUNCTIONAL_ITEMS);
    public static final Item CORTINA_METALICA_VERDE = registerBlockItem(ModBlocks.CORTINA_METALICA_VERDE, FUNCTIONAL_ITEMS);
    public static final Item CORTINA_METALICA_ROJA = registerBlockItem(ModBlocks.CORTINA_METALICA_ROJA, FUNCTIONAL_ITEMS);

    private ModItems() {
    }

    private static Item registerBlockItem(Block block, List<Item> categoryList) {
        ResourceKey<Block> blockKey = BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, blockKey.identifier());
        Item item = Registry.register(
                BuiltInRegistries.ITEM,
                itemKey,
                new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix())
        );
        ALL_ITEMS.add(item);
        categoryList.add(item);
        return item;
    }

    public static void init() {
        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                PUEBLO_TAB_KEY,
                FabricCreativeModeTab.builder()
                        .icon(() -> new ItemStack(TEJA_BARRO))
                        .title(Component.translatable("itemGroup.puebloyparamo.puebloyparamo"))
                        .displayItems((params, output) -> ALL_ITEMS.forEach(output::accept))
                        .build()
        );

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS)
                .register(tab -> BUILDING_ITEMS.forEach(tab::accept));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(tab -> FUNCTIONAL_ITEMS.forEach(tab::accept));
    }
}
