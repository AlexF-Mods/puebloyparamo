package io.github.alexf6.puebloyparamo.block;

import io.github.alexf6.puebloyparamo.PuebloYParamoMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;

/**
 * Registro centralizado de bloques de arquitectura colonial y de pueblo de {@code puebloyparamo}.
 */
public final class ModBlocks {

    // Arquitectura colonial y de pueblo
    public static final Block TEJA_BARRO = register(
            "teja_barro",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .requiresCorrectToolForDrops()
                    .strength(1.8F, 5.0F)
                    .sound(SoundType.DEEPSLATE_TILES)
    );

    public static final Block TEJA_BARRO_STAIRS = register(
            "teja_barro_stairs",
            props -> new StairBlock(TEJA_BARRO.defaultBlockState(), props),
            BlockBehaviour.Properties.ofFullCopy(TEJA_BARRO)
    );

    public static final Block TEJA_BARRO_SLAB = register(
            "teja_barro_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.ofFullCopy(TEJA_BARRO)
    );

    public static final Block BAHAREQUE = register(
            "bahareque",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(1.1F, 2.5F)
                    .sound(SoundType.PACKED_MUD)
    );

    public static final Block BAHAREQUE_ENCALADO = register(
            "bahareque_encalado",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.2F, 3.0F)
                    .sound(SoundType.CALCITE)
    );

    public static final Block ZOCALO_COLONIAL = register(
            "zocalo_colonial",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BLUE)
                    .strength(1.3F, 3.5F)
                    .sound(SoundType.STONE)
    );

    public static final Block ADOQUIN_COLONIAL = register(
            "adoquin_colonial",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.STONE)
    );

    public static final Block ADOQUIN_COLONIAL_STAIRS = register(
            "adoquin_colonial_stairs",
            props -> new StairBlock(ADOQUIN_COLONIAL.defaultBlockState(), props),
            BlockBehaviour.Properties.ofFullCopy(ADOQUIN_COLONIAL)
    );

    public static final Block ADOQUIN_COLONIAL_SLAB = register(
            "adoquin_colonial_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.ofFullCopy(ADOQUIN_COLONIAL)
    );

    public static final Block ADOQUIN_COLONIAL_WALL = register(
            "adoquin_colonial_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(ADOQUIN_COLONIAL)
    );

    public static final Block BALCON_AZUL = register(
            "balcon_azul",
            FenceBlock::new,
            balconyProperties(MapColor.COLOR_BLUE)
    );

    public static final Block BALCON_ROJO = register(
            "balcon_rojo",
            FenceBlock::new,
            balconyProperties(MapColor.COLOR_RED)
    );

    public static final Block BALCON_AMARILLO = register(
            "balcon_amarillo",
            FenceBlock::new,
            balconyProperties(MapColor.COLOR_YELLOW)
    );

    public static final Block PUERTA_TALLADA = register(
            "puerta_tallada",
            props -> new DoorBlock(BlockSetType.DARK_OAK, props),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.5F)
                    .noOcclusion()
                    .sound(SoundType.WOOD)
                    .pushReaction(PushReaction.POPPED)
    );

    public static final Block FAROL_COLONIAL = register(
            "farol_colonial",
            LanternBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F)
                    .lightLevel(state -> 15)
                    .noOcclusion()
                    .sound(SoundType.LANTERN)
                    .pushReaction(PushReaction.POPPED)
    );

    public static final Block BAHAREQUE_STAIRS = stairs("bahareque_stairs", BAHAREQUE);
    public static final Block BAHAREQUE_SLAB = slab("bahareque_slab", BAHAREQUE);
    public static final Block BAHAREQUE_ENCALADO_STAIRS = stairs("bahareque_encalado_stairs", BAHAREQUE_ENCALADO);
    public static final Block BAHAREQUE_ENCALADO_SLAB = slab("bahareque_encalado_slab", BAHAREQUE_ENCALADO);

    public static final Block TAPIA_PISADA = register(
            "tapia_pisada",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(1.5F, 4.0F)
                    .sound(SoundType.PACKED_MUD)
    );
    public static final Block TAPIA_PISADA_STAIRS = stairs("tapia_pisada_stairs", TAPIA_PISADA);
    public static final Block TAPIA_PISADA_SLAB = slab("tapia_pisada_slab", TAPIA_PISADA);
    public static final Block TAPIA_PISADA_WALL = register(
            "tapia_pisada_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(TAPIA_PISADA)
    );

    public static final Block TEJA_ENVEJECIDA = register(
            "teja_envejecida",
            Block::new,
            BlockBehaviour.Properties.ofFullCopy(TEJA_BARRO).mapColor(MapColor.TERRACOTTA_BROWN)
    );
    public static final Block TEJA_ENVEJECIDA_STAIRS = stairs("teja_envejecida_stairs", TEJA_ENVEJECIDA);
    public static final Block TEJA_ENVEJECIDA_SLAB = slab("teja_envejecida_slab", TEJA_ENVEJECIDA);

    public static final Block GUADUA = register("guadua", RotatedPillarBlock::new, guaduaProperties(MapColor.COLOR_LIGHT_GREEN));
    public static final Block ESTERILLA_GUADUA = register("esterilla_guadua", Block::new, guaduaProperties(MapColor.SAND));
    public static final Block ESTERILLA_GUADUA_STAIRS = stairs("esterilla_guadua_stairs", ESTERILLA_GUADUA);
    public static final Block ESTERILLA_GUADUA_SLAB = slab("esterilla_guadua_slab", ESTERILLA_GUADUA);
    public static final Block CERCA_GUADUA = register("cerca_guadua", FenceBlock::new, guaduaProperties(MapColor.COLOR_LIGHT_GREEN));

    public static final Block ZOCALO_ROJO = baseboard("zocalo_rojo", MapColor.TERRACOTTA_RED);
    public static final Block ZOCALO_VERDE = baseboard("zocalo_verde", MapColor.TERRACOTTA_GREEN);
    public static final Block ZOCALO_AMARILLO = baseboard("zocalo_amarillo", MapColor.TERRACOTTA_YELLOW);

    public static final Block BALCON_VERDE = register("balcon_verde", FenceBlock::new, balconyProperties(MapColor.COLOR_GREEN));
    public static final Block BALCON_BLANCO = register("balcon_blanco", FenceBlock::new, balconyProperties(MapColor.SNOW));

    public static final Block PUERTA_AZUL = door("puerta_azul", MapColor.COLOR_BLUE);
    public static final Block PUERTA_VERDE = door("puerta_verde", MapColor.COLOR_GREEN);
    public static final Block PUERTA_ROJA = door("puerta_roja", MapColor.COLOR_RED);

    public static final Block VENTANA_MADERA = window("ventana_madera", MapColor.COLOR_BROWN);
    public static final Block VENTANA_AZUL = window("ventana_azul", MapColor.COLOR_BLUE);
    public static final Block VENTANA_VERDE = window("ventana_verde", MapColor.COLOR_GREEN);
    public static final Block VENTANA_ROJA = window("ventana_roja", MapColor.COLOR_RED);

    public static final Block MACETA_GERANIOS = flowerBox("maceta_geranios");
    public static final Block MACETA_NOVIOS = flowerBox("maceta_novios");
    public static final Block MACETA_MARGARITAS = flowerBox("maceta_margaritas");

    public static final Block LETRERO_TIENDA = shopSign("letrero_tienda");
    public static final Block LETRERO_TALLER = shopSign("letrero_taller");
    public static final Block LETRERO_FONDA = shopSign("letrero_fonda");
    public static final Block LETRERO_PANADERIA = shopSign("letrero_panaderia");
    public static final Block LETRERO_SOMBREROS = shopSign("letrero_sombreros");
    public static final Block LETRERO_MUSICA = shopSign("letrero_musica");

    public static final Block CORTINA_METALICA = shutter("cortina_metalica", MapColor.METAL);
    public static final Block CORTINA_METALICA_AZUL = shutter("cortina_metalica_azul", MapColor.COLOR_BLUE);
    public static final Block CORTINA_METALICA_VERDE = shutter("cortina_metalica_verde", MapColor.COLOR_GREEN);
    public static final Block CORTINA_METALICA_ROJA = shutter("cortina_metalica_roja", MapColor.COLOR_RED);

    private static Block stairs(String name, Block base) {
        return register(name, props -> new StairBlock(base.defaultBlockState(), props), BlockBehaviour.Properties.ofFullCopy(base));
    }

    private static Block slab(String name, Block base) {
        return register(name, SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(base));
    }

    private static Block baseboard(String name, MapColor color) {
        return register(name, Block::new, BlockBehaviour.Properties.ofFullCopy(ZOCALO_COLONIAL).mapColor(color));
    }

    private static Block door(String name, MapColor color) {
        return register(name, props -> new DoorBlock(BlockSetType.DARK_OAK, props),
                BlockBehaviour.Properties.ofFullCopy(PUERTA_TALLADA).mapColor(color));
    }

    private static Block window(String name, MapColor color) {
        return register(name, ColonialWindowBlock::new, BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(1.6F, 2.5F)
                .noOcclusion()
                .sound(SoundType.WOOD)
                .ignitedByLava());
    }

    private static Block shutter(String name, MapColor color) {
        return register(name, RollingShutterBlock::new, BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(2.5F, 6.0F)
                .noOcclusion()
                .sound(SoundType.METAL));
    }

    private static Block flowerBox(String name) {
        return register(name, FlowerBoxBlock::new, BlockBehaviour.Properties.of()
                .mapColor(MapColor.TERRACOTTA_ORANGE)
                .strength(0.6F)
                .noOcclusion()
                .sound(SoundType.DECORATED_POT));
    }

    private static Block shopSign(String name) {
        return register(name, ShopSignBlock::new, BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(1.0F)
                .noOcclusion()
                .noCollision()
                .sound(SoundType.HANGING_SIGN)
                .ignitedByLava());
    }

    private static BlockBehaviour.Properties guaduaProperties(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(1.4F, 2.5F)
                .sound(SoundType.BAMBOO_WOOD)
                .ignitedByLava();
    }

    private static BlockBehaviour.Properties balconyProperties(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(1.6F, 2.5F)
                .sound(SoundType.WOOD)
                .ignitedByLava();
    }

    private static Block register(
            String name,
            Function<BlockBehaviour.Properties, Block> factory,
            BlockBehaviour.Properties properties
    ) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, PuebloYParamoMod.id(name));
        Block block = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }

    public static void init() {
        // Dispara inicialización estática de bloques.
        Blocks.AIR.defaultBlockState();
    }

    private ModBlocks() {
    }
}
