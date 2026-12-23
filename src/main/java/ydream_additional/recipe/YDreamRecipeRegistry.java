/*
 * Loads machine recipes from JSON at init. Works on client and server.
 */
package ydream_additional.recipe;

import ydream_additional.YDreamAdditional;
import ydream_additional.Tags;

import com.google.gson.*;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.JsonContext;
import net.minecraftforge.oredict.OreDictionary;

import java.io.*;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/** Central recipe storage. Recipes loaded from classpath JSON at init. */
public class YDreamRecipeRegistry {

    private static final Map<String, List<Object>> recipes = new HashMap<>();
    private static boolean loaded = false;
    /** 运行时新增配方（CraftTweaker）的 ID 计数器 */
    private static int runtimeRecipeCounter = 0;
    private static int runtimeThreeInputCounter = 0;

    public static void init() {
        if (loaded) return;
        loaded = true;

        JsonContext ctx = new JsonContext(Tags.MOD_ID);

        // Circuit board etcher recipes: discover every JSON in the directory so new processors
        // (AE2S concurrent, addon boards, ...) work without editing a filename list.
        String[] etcherFallback = { "calculation_processor",            "ae2s_concurrent_processor", "energy_processor", "engineering_processor",
            "logic_processor",            "origination_processor", "quantum_processor", "resonating_processor", "simple_processor"
        };
        loadFiles("circuit_board_etcher", discoverRecipeNames(machineDir("circuit_board_etcher/"), etcherFallback),
            machineDir("circuit_board_etcher/"), ctx);

        // 首个匹配配方优先。充能矿也属于 oreCertusQuartz，花岗岩也可能属于 stone；
        // 两种机器都必须先匹配具体输入，再使用兼容其他模组的通用矿辞。
        String[] pulverizerFiles = {
            "charged_certus_quartz_crystal", "charged_certus_quartz_dust",
            "certus_quartz_crystal", "certus_quartz_dust",
            "red_sand", "cobblestone", "ember_dust_from_original_crystal",
            "ender_dust_from_pearl", "ender_dust_from_quartz",
            "entro_dust", "flour", "fluix_dust", "gravel", "gunpowder", "nether_quartz_dust",
            "quantum_crystal_dust_from_crystal", "quantum_crystal_dust_from_ingot",
            "quantum_infused_dust", "redstone",
            "redstone_crystal_dust_from_pure_redstone_crystal", "redstone_crystal_dust_from_redstone_crystal",
            "resonating_crystal_dust", "sand", "sky_dust_from_quartz",
            "sky_dust_from_sky_stone_block"
        };
        loadFiles("crystal_pulverizer", pulverizerFiles, machineDir("crystal_pulverizer/"), ctx);

        // Crystal aggregator recipes: discover every JSON in the directory as well.
        String[] aggregatorFallback = { "atomic_disassembler", "calculation_processor", "certus_quartz_seed",
            "charged_certus_quartz_crystal", "chipped_budding_quartz",
            "damaged_budding_quartz",
            "enchanted_book_of_ender_link", "ender_interface",
            "ender_linker", "ender_quartz_seed", "end_stone",
            "energy_processor", "engineering_processor", "entro_budding_mostly",
            "entro_crystal_seed_from_dust", "entro_crystal_seed_from_original_seed", "extended_ender_interface",
            "extended_integrated_interface",            "extended_resonating_pattern_provider", "flawed_budding_quartz",
            "flawless_budding_quartz", "fluix_crystal", "fluix_crystal_seed",
            "fluix_pearl", "glowstone_dust", "gunpowder",
            "insulating_resin",
            "integrated_interface", "link_crystal_dust", "link_crystal_seed", "logic_processor",
            "mirror_linker", "mirror_pattern_provider", "quantum_entangled_singularity",
            "resonant_template_coding_terminal", "wireless_resonant_terminal",
            "machine_frame_from_entro_ingot", "machine_frame_from_pure_entro_crystal",
            "meka_tool", "meteor_seed",            "mysterious_cube", "nether_quartz_seed",            "origination_processor", "overload_card", "purified_redstone_crystal_from_redstone_crystal", "quantum_processor", "me_redstone_clock",
            "redstone", "redstone_crystal_seed", "resonating_crystal_dust",
            "resonating_drive", "resonating_linker", "resonating_memory_card",
            "resonating_pattern_converter", "resonating_pattern_provider",
            "resonating_processor", "resonating_seed", "simple_pattern_provider",
            "simple_processor", "singularity", "slime_ball", "wireless_hub",
            "ae2s_concurrent_processor", "yuzu_fufu"
        };
        loadFiles("crystal_aggregator", discoverRecipeNames(machineDir("crystal_aggregator/"), aggregatorFallback),
            machineDir("crystal_aggregator/"), ctx);

        // Quartz grindstone shares pulverizer recipes
        loadFiles("quartz_grindstone", pulverizerFiles, machineDir("crystal_pulverizer/"), ctx);

        int total = recipes.values().stream().mapToInt(List::size).sum();
        YDreamAdditional.LOGGER.info("Loaded {} recipes across {} machine types", total, recipes.size());
    }

    private static String machineDir(String sub) {
        return "assets/" + Tags.MOD_ID + "/machine_recipes/" + sub;
    }

    /**
     * List JSON recipe names in a classpath directory. Falls back to the hardcoded
     * list when the resource directory cannot be enumerated (some launch setups).
     */
    private static String[] discoverRecipeNames(String dir, String[] fallback) {
        String prefix = dir.endsWith("/") ? dir : dir + "/";
        Set<String> names = new TreeSet<>();
        try {
            Enumeration<URL> urls = YDreamRecipeRegistry.class.getClassLoader().getResources(prefix);
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                if ("file".equals(url.getProtocol())) {
                    File directory = new File(url.toURI());
                    File[] files = directory.listFiles();
                    if (files != null) {
                        for (File file : files) {
                            String name = file.getName();
                            if (file.isFile() && name.endsWith(".json")) {
                                names.add(name.substring(0, name.length() - 5));
                            }
                        }
                    }
                } else if ("jar".equals(url.getProtocol())) {
                    JarURLConnection connection = (JarURLConnection) url.openConnection();
                    // 只关闭本次扫描打开的句柄，不能关闭类加载器缓存中的共享 JarFile。
                    connection.setUseCaches(false);
                    try (JarFile jar = connection.getJarFile()) {
                        Enumeration<JarEntry> entries = jar.entries();
                        while (entries.hasMoreElements()) {
                            String name = entries.nextElement().getName();
                            if (name.startsWith(prefix) && name.endsWith(".json")
                                && name.indexOf('/', prefix.length()) < 0) {
                                names.add(name.substring(prefix.length(), name.length() - 5));
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            YDreamAdditional.LOGGER.warn("Could not scan recipe directory {}: {}", dir, e.toString());
        }
        if (names.isEmpty()) {
            return fallback;
        }
        YDreamAdditional.LOGGER.info("Discovered {} recipe files in {}", names.size(), dir);
        return names.toArray(new String[0]);
    }

    private static void loadFiles(String type, String[] filenames, String dir, JsonContext ctx) {
        List<Object> list = recipes.computeIfAbsent(type, k -> new ArrayList<>());
        for (String name : filenames) {
            String path = dir + name + ".json";
            JsonObject json = loadJson(path);
            if (json == null) {
                YDreamAdditional.LOGGER.warn("Recipe file not found: {}", path);
                continue;
            }
            try {
                // Skip recipes whose ingredients/result items are not available
                if (!validateIngredients(json, type, name)) {
                    continue;
                }
                Object recipe = parseRecipe(type, json, ctx);
                if (recipe instanceof MachineRecipe machineRecipe) {
                    // 用「配方类型 + 文件名」做稳定 ID：产物相同的多个配方（如 ender_dust_from_pearl /
                    // ender_dust_from_quartz）不会互相覆盖，存档里的进度也不会串味。
                    machineRecipe.setRecipeId(new ResourceLocation(Tags.MOD_ID, type + "/" + name));
                }
                if (recipe != null) list.add(recipe);
            } catch (Exception e) {
                YDreamAdditional.LOGGER.warn("Skipping recipe {}: {}", path, e.getMessage());
            }
        }
    }

    private static JsonObject loadJson(String path) {
        try (InputStream in = YDreamRecipeRegistry.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) return null;
            JsonObject json = new JsonParser().parse(
                new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            return json;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Validate that all ingredient and result items are available.
     * For ore_dict ingredients: check the ore dictionary has entries.
     * For direct item ingredients: check the item exists in the registry.
     * If any are unavailable, the recipe is skipped (required mod not installed).
     */
    private static boolean validateIngredients(JsonObject json, String type, String name) {
        // Validate input fields based on recipe type
        switch (type) {
            case YDreamRecipeTypes.CRYSTAL_PULVERIZER:
            case YDreamRecipeTypes.QUARTZ_GRINDSTONE:
                if (!validateOneIngredient(json, "input", name)) return false;
                break;
            case YDreamRecipeTypes.CRYSTAL_AGGREGATOR:
            case YDreamRecipeTypes.CIRCUIT_BOARD_ETCHER:
                // multi-input recipes: inputs are optional, only validate if present
                if (!validateOptionalIngredient(json, "inputA", name)) return false;
                if (!validateOptionalIngredient(json, "inputB", name)) return false;
                if (!validateOptionalIngredient(json, "inputC", name)) return false;
                break;
        }
        // Validate result item
        if (!validateResultItem(json, name)) return false;
        return true;
    }

    /** Validate a required single-input ingredient. */
    private static boolean validateOneIngredient(JsonObject json, String key, String name) {
        if (!json.has(key)) return true;
        return validateIngredientObject(json.getAsJsonObject(key), name, key);
    }

    /** Validate an optional multi-input ingredient (skip if absent or empty). */
    private static boolean validateOptionalIngredient(JsonObject json, String key, String name) {
        if (!json.has(key)) return true;
        JsonObject obj = json.getAsJsonObject(key);
        if (obj.entrySet().isEmpty()) return true;
        return validateIngredientObject(obj, name, key);
    }

    /** Check a single ingredient JSON object for ore_dict entries or direct items. */
    private static boolean validateIngredientObject(JsonObject ing, String name, String key) {
        // forge:ore_dict — check the ore dictionary has entries
        if (ing.has("type") && "forge:ore_dict".equals(ing.get("type").getAsString())) {
            String ore = ing.get("ore").getAsString();
            if (OreDictionary.getOres(ore).isEmpty()) {
                YDreamAdditional.LOGGER.info("Skipping recipe '{}': ore dict '{}' is empty (required mod not installed?)", name, ore);
                return false;
            }
        }
        // Direct item reference — check the item exists
        if (ing.has("item")) {
            String itemId = ing.get("item").getAsString();
            Item item = Item.getByNameOrId(itemId);
            if (item == null) {
                YDreamAdditional.LOGGER.info("Skipping recipe '{}': item '{}' not found (required mod not installed?)", name, itemId);
                return false;
            }
        }
        return true;
    }

    /** Validate the result item exists. */
    private static boolean validateResultItem(JsonObject json, String name) {
        if (!json.has("result")) return true;
        JsonObject result = json.getAsJsonObject("result");
        if (result.has("item")) {
            String itemId = result.get("item").getAsString();
            Item item = Item.getByNameOrId(itemId);
            if (item == null) {
                YDreamAdditional.LOGGER.info("Skipping recipe '{}': result item '{}' not found (required mod not installed?)", name, itemId);
                return false;
            }
        }
        return true;
    }

    private static Object parseRecipe(String type, JsonObject json, JsonContext ctx) {
        switch (type) {
            case YDreamRecipeTypes.CIRCUIT_BOARD_ETCHER:
                return YDreamRecipeSerializers.parseCircuitBoardEtcher(json, ctx);
            case YDreamRecipeTypes.CRYSTAL_PULVERIZER:
            case YDreamRecipeTypes.QUARTZ_GRINDSTONE:
                return YDreamRecipeSerializers.parseCrystalPulverizer(json, ctx);
            case YDreamRecipeTypes.CRYSTAL_AGGREGATOR:
                return YDreamRecipeSerializers.parseCrystalAggregator(json, ctx);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static <T> List<T> getRecipes(String type) {
        return (List<T>) (List<?>) recipes.getOrDefault(type, Collections.emptyList());
    }

    /** Whether the built-in JSON recipes have been loaded (init phase done). */
    public static boolean isLoaded() {
        return loaded;
    }

    /**
     * Add a recipe to a machine type at runtime (e.g. CraftTweaker).
     * The recipe is inserted at the head: machines take the first matching recipe, so a script can
     * override a built-in recipe without removing it first (the last added script recipe wins).
     */
    public static void addRecipe(String type, Object recipe) {
        // 新增三输入配方的 ID 不能改变旧存档中粉碎机与磨具共用的脚本编号顺序。
        if (recipe instanceof MachineRecipe machine && machine.getRecipeId() == null) {
            int index = recipe instanceof ydream_additional.recipe.crystal_pulverizer.CrystalPulverizerRecipe
                    ? runtimeRecipeCounter++ : runtimeThreeInputCounter++;
            machine.setRecipeId(new ResourceLocation(Tags.MOD_ID, type + "/runtime_" + index));
        }
        recipes.computeIfAbsent(type, k -> new ArrayList<>()).add(0, recipe);
    }

    /** Remove all recipes of a machine type matching the filter. Returns the number removed. */
    public static int removeRecipes(String type, java.util.function.Predicate<Object> filter) {
        List<Object> list = recipes.get(type);
        if (list == null || list.isEmpty()) return 0;
        int before = list.size();
        list.removeIf(filter);
        return before - list.size();
    }

    /** Remove every recipe of a machine type. Returns the number removed. */
    public static int removeAllRecipes(String type) {
        List<Object> list = recipes.get(type);
        if (list == null) return 0;
        int count = list.size();
        list.clear();
        return count;
    }
}
