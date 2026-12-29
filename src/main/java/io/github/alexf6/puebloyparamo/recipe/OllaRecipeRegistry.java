package io.github.alexf6.puebloyparamo.recipe;

import io.github.alexf6.puebloyparamo.PuebloYParamoConfig;
import io.github.alexf6.puebloyparamo.PuebloYParamoMod;
import io.github.alexf6.puebloyparamo.logic.OllaLogic.IngredientGroup;
import io.github.alexf6.puebloyparamo.logic.OllaLogic.RecipeSpec;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Catálogo de recetas de la Olla de barro, incluyendo recetas propias e integración
 * blanda opcional con los mods hermanos {@code gastronomia} y {@code mitosyfauna}.
 */
public final class OllaRecipeRegistry {

    private static final List<RecipeSpec> RECIPES = new ArrayList<>();

    private OllaRecipeRegistry() {
    }

    public static void init() {
        RECIPES.clear();

        IngredientGroup water = IngredientGroup.of("minecraft:water_bucket", "minecraft:potion");

        // 1. Aguapanela caliente: agua + azúcar o caña de azúcar
        RECIPES.add(new RecipeSpec(
                "aguapanela_caliente",
                List.of(
                        water,
                        IngredientGroup.of("minecraft:sugar", "minecraft:sugar_cane")
                ),
                "puebloyparamo:aguapanela_caliente",
                1
        ));

        // 2. Caldo de costilla: agua + carne de res + papa
        RECIPES.add(new RecipeSpec(
                "caldo_costilla",
                List.of(
                        water,
                        IngredientGroup.of("minecraft:beef", "minecraft:cooked_beef"),
                        IngredientGroup.of("minecraft:potato", "minecraft:baked_potato")
                ),
                "puebloyparamo:caldo_costilla",
                1
        ));

        // 3. Ajiaco santafereño: agua + pollo + papa + leche o zanahoria/bayas
        RECIPES.add(new RecipeSpec(
                "ajiaco",
                List.of(
                        water,
                        IngredientGroup.of("minecraft:chicken", "minecraft:cooked_chicken"),
                        IngredientGroup.of("minecraft:potato", "minecraft:baked_potato"),
                        IngredientGroup.of("minecraft:milk_bucket", "minecraft:carrot", "minecraft:sweet_berries")
                ),
                "puebloyparamo:ajiaco",
                1
        ));

        // 4. Sancocho trifásico: carne (res/cerdo/pollo) + papa + zanahoria + agua
        RECIPES.add(new RecipeSpec(
                "sancocho",
                List.of(
                        water,
                        IngredientGroup.of(
                                "minecraft:beef", "minecraft:cooked_beef",
                                "minecraft:porkchop", "minecraft:cooked_porkchop",
                                "minecraft:chicken", "minecraft:cooked_chicken"
                        ),
                        IngredientGroup.of("minecraft:potato", "minecraft:baked_potato"),
                        IngredientGroup.of("minecraft:carrot", "minecraft:beetroot")
                ),
                "puebloyparamo:sancocho",
                1
        ));

        registerOptionalCrossModRecipes(water);
    }

    private static void registerOptionalCrossModRecipes(IngredientGroup water) {
        if (!PuebloYParamoConfig.get().enableCrossModOllaRecipes()) {
            return;
        }
        if (FabricLoader.getInstance().isModLoaded("gastronomia")) {
            addIfItemsExist(
                    "compat_tinto_en_olla",
                    List.of(
                            water,
                            IngredientGroup.of("gastronomia:roasted_coffee_beans"),
                            IngredientGroup.of("minecraft:sugar", "minecraft:sugar_cane")
                    ),
                    "gastronomia:tinto",
                    2
            );
            addIfItemsExist(
                    "compat_empanadas_olla",
                    List.of(
                            IngredientGroup.of("gastronomia:chili_pepper"),
                            IngredientGroup.of("minecraft:wheat"),
                            IngredientGroup.of("minecraft:beef", "minecraft:porkchop"),
                            IngredientGroup.of("minecraft:potato")
                    ),
                    "gastronomia:empanada_aji",
                    2
            );
        }
        if (FabricLoader.getInstance().isModLoaded("mitosyfauna")) {
            addIfItemsExist(
                    "compat_cafe_campesino_olla",
                    List.of(
                            water,
                            IngredientGroup.of("minecraft:cocoa_beans"),
                            IngredientGroup.of("minecraft:sugar")
                    ),
                    "mitosyfauna:cafe_campesino",
                    2
            );
        }
    }

    private static void addIfItemsExist(
            String id,
            List<IngredientGroup> reqs,
            String resultId,
            int count
    ) {
        if (!BuiltInRegistries.ITEM.containsKey(Identifier.parse(resultId))) {
            PuebloYParamoMod.LOGGER.debug("Omitiendo receta compat {} porque {} no está registrado.", id, resultId);
            return;
        }
        for (IngredientGroup group : reqs) {
            boolean anyPresent = group.acceptedIds().stream().map(Identifier::parse).anyMatch(BuiltInRegistries.ITEM::containsKey);
            if (!anyPresent) {
                PuebloYParamoMod.LOGGER.debug("Omitiendo receta compat {} por falta de ingredientes opcionales.", id);
                return;
            }
        }
        RECIPES.add(new RecipeSpec(id, reqs, resultId, count));
    }

    public static List<RecipeSpec> getRecipes() {
        return List.copyOf(RECIPES);
    }
}
