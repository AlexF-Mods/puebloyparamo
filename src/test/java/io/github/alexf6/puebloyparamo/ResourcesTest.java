package io.github.alexf6.puebloyparamo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Referencias rotas entre modelos, texturas y traducciones: se detectan aquí, no jugando. */
class ResourcesTest {

    private static final String ID = "puebloyparamo";
    private static final Path ROOT = Path.of("src/main/resources");
    private static final Path ASSETS = ROOT.resolve("assets/" + ID);
    private static final Pattern REFERENCE = Pattern.compile("\"" + ID + ":((?:block|item)/[a-z0-9_/]+)\"");

    @Test
    void everyModelAndTextureReferenceExists() throws IOException {
        List<String> missing = new ArrayList<>();
        for (String folder : List.of("items", "blockstates", "models")) {
            for (Path file : jsonFiles(ASSETS.resolve(folder))) {
                Matcher m = REFERENCE.matcher(Files.readString(file));
                while (m.find()) {
                    if (!Files.exists(ASSETS.resolve("models/" + m.group(1) + ".json"))
                            && !Files.exists(ASSETS.resolve("textures/" + m.group(1) + ".png"))) {
                        missing.add(file + " -> " + m.group(1));
                    }
                }
            }
        }
        assertEquals(List.of(), missing);
    }

    @Test
    void everyItemHasANameAndAllLanguagesShareTheSameKeys() throws IOException {
        Set<String> base = keys(ASSETS.resolve("lang/en_us.json"));
        for (Path file : jsonFiles(ASSETS.resolve("lang"))) {
            assertEquals(base, keys(file), file.toString());
        }
        for (Path file : jsonFiles(ASSETS.resolve("items"))) {
            String name = file.getFileName().toString().replace(".json", "");
            assertTrue(base.contains("item." + ID + "." + name) || base.contains("block." + ID + "." + name), name);
        }
    }

    /** Desde 26.3 la lluvia y la aparición de criaturas usan esta etiqueta, no la forma del bloque. */
    @Test
    void rainDoesNotFallThroughFullBlocks() throws IOException {
        String tag = Files.readString(ROOT.resolve("data/minecraft/tags/block/blocks_motion_no_leaves.json"));
        for (Path file : jsonFiles(ASSETS.resolve("blockstates"))) {
            String name = file.getFileName().toString().replace(".json", "");
            // Las piezas con escalera son bloques completos; las escaleras y losas ya van en las etiquetas de vanilla
            boolean full = Files.exists(ASSETS.resolve("blockstates/" + name + "_stairs.json"))
                    || name.startsWith("zocalo_") || name.equals("guadua");
            assertEquals(full, tag.contains("\"" + ID + ":" + name + "\""), name);
        }
    }

    @Test
    void everyBlockDropsSomething() throws IOException {
        for (Path file : jsonFiles(ASSETS.resolve("blockstates"))) {
            assertTrue(Files.exists(ROOT.resolve("data/" + ID + "/loot_table/blocks/" + file.getFileName())), file.toString());
        }
    }

    @Test
    void everyAdvancementHasTextsAndAnExistingParent() throws IOException {
        Path folder = ROOT.resolve("data/" + ID + "/advancement");
        Set<String> texts = keys(ASSETS.resolve("lang/en_us.json"));
        assertFalse(jsonFiles(folder).isEmpty());
        for (Path file : jsonFiles(folder)) {
            String name = file.getFileName().toString().replace(".json", "");
            assertTrue(texts.contains("advancements." + ID + "." + name + ".title"), name);
            assertTrue(texts.contains("advancements." + ID + "." + name + ".description"), name);
            JsonObject advancement = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            if (advancement.has("parent")) {
                String parent = advancement.get("parent").getAsString().replace(ID + ":", "");
                assertTrue(Files.exists(folder.resolve(parent + ".json")), name);
            }
        }
    }

    private static Set<String> keys(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject().keySet();
    }

    private static List<Path> jsonFiles(Path folder) throws IOException {
        if (!Files.exists(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(f -> f.toString().endsWith(".json")).toList();
        }
    }
}
