/*
 * 什么时候跑：只在设置了环境变量 YDREAM_ADDITIONAL_CRT_SELFTEST=1 时触发（生产/正常游戏永远不走），
 * 由 YDreamAdditional.init() 在 CrTBridge.applyPending() 之后调用。
 *
 *   YDREAM_ADDITIONAL_CRT_SELFTEST=1 ./gradlew runServer     # 看 latest.log 里的 [CrT-TEST] 行
 *
 * 做法：绕过 ZenScript 解析，直接用真实的 CraftTweaker 对象（MCItemStack/MCOreDictEntry）
 * 调用真实的 Zen 方法，再对真实的 YDreamRecipeRegistry 断言。覆盖：
 *   增/删（三档粒度）/ 覆盖优先级 / 参数校验（拒绝项不入表）/ 矿辞与物品交叉匹配 /
 *   counts 对齐 / 运行时配方 ID / 四台机器列表隔离。
 * 注意：断言会改动本会话的配方表（如 removeAll），但配方不持久化，重启即从 JSON 重载。
 */
package ydream_additional.integration.crafttweaker;

import ydream_additional.YDreamAdditional;
import ydream_additional.recipe.YDreamRecipeRegistry;
import ydream_additional.recipe.YDreamRecipeTypes;
import ydream_additional.recipe.circuit_board_etcher.CircuitBoardEtcherRecipe;
import ydream_additional.recipe.crystal_aggregator.CrystalAggregatorRecipe;
import ydream_additional.recipe.crystal_pulverizer.CrystalPulverizerRecipe;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.mc1120.item.MCItemStack;
import crafttweaker.mc1120.oredict.MCOreDictEntry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class CrTSelfTest {

    private static int pass;
    private static int fail;
    private static final List<String> failures = new ArrayList<>();

    private CrTSelfTest() {}

    public static void runIfRequested() {
        if (!"1".equals(System.getenv("YDREAM_ADDITIONAL_CRT_SELFTEST"))) return;
        YDreamAdditional.LOGGER.info("[CrT-TEST] ===== start =====");
        try {
            run();
        } catch (Throwable t) {
            fail++;
            failures.add("harness crashed: " + t);
            YDreamAdditional.LOGGER.error("[CrT-TEST] harness crashed", t);
        }
        YDreamAdditional.LOGGER.info("[CrT-TEST] ===== result: {} passed, {} failed =====", pass, fail);
        for (String f : failures) {
            YDreamAdditional.LOGGER.warn("[CrT-TEST] FAILED {}", f);
        }
    }

    // ---------------------------------------------------------------- harness

    private static void check(String name, boolean ok) {
        if (ok) {
            pass++;
            YDreamAdditional.LOGGER.info("[CrT-TEST] PASS {}", name);
        } else {
            fail++;
            failures.add(name);
            YDreamAdditional.LOGGER.warn("[CrT-TEST] FAIL {}", name);
        }
    }

    private static IItemStack stack(Item item) {
        return new MCItemStack(new ItemStack(item));
    }

    private static IItemStack stack(net.minecraft.block.Block block) {
        return new MCItemStack(new ItemStack(block));
    }

    private static IItemStack stack(ItemStack stack) {
        return new MCItemStack(stack);
    }

    private static int size(String type) {
        return YDreamRecipeRegistry.<Object>getRecipes(type).size();
    }

    private static List<CrystalPulverizerRecipe> pulverizerRecipes() {
        return YDreamRecipeRegistry.getRecipes(YDreamRecipeTypes.CRYSTAL_PULVERIZER);
    }

    private static CrystalPulverizerRecipe pulverizerHead() {
        List<CrystalPulverizerRecipe> list = pulverizerRecipes();
        return list.isEmpty() ? null : list.get(0);
    }

    private static int pulverizerProducingCount(Item item) {
        int count = 0;
        for (CrystalPulverizerRecipe r : pulverizerRecipes()) {
            if (!r.getResult().isEmpty() && r.getResult().getItem() == item) count++;
        }
        return count;
    }

    private static List<Integer> pulverizerProducingEnergies(Item item) {
        List<Integer> out = new ArrayList<>();
        for (CrystalPulverizerRecipe r : pulverizerRecipes()) {
            if (!r.getResult().isEmpty() && r.getResult().getItem() == item) out.add(r.getEnergyCost());
        }
        return out;
    }

    private static int pulverizerProducingIds(Item item) {
        int distinct = 0;
        List<String> ids = new ArrayList<>();
        for (CrystalPulverizerRecipe r : pulverizerRecipes()) {
            if (r.getResult().isEmpty() || r.getResult().getItem() != item) continue;
            String id = r.getRecipeId() == null ? "<null>" + r.getEnergyCost() : r.getRecipeId().toString();
            if (!ids.contains(id)) {
                ids.add(id);
                distinct++;
            }
        }
        return distinct;
    }

    private static boolean pulverizerConsumes(ItemStack probe) {
        for (CrystalPulverizerRecipe r : pulverizerRecipes()) {
            if (r.getInput() != null && r.getInput().apply(probe)) return true;
        }
        return false;
    }

    // ----------------------------------------------------------------- tests

    private static void run() {
        final String PULV = YDreamRecipeTypes.CRYSTAL_PULVERIZER;
        final String GRIND = YDreamRecipeTypes.QUARTZ_GRINDSTONE;
        final String AGG = YDreamRecipeTypes.CRYSTAL_AGGREGATOR;
        final String ETCH = YDreamRecipeTypes.CIRCUIT_BOARD_ETCHER;

        IItemStack diamond = stack(Items.DIAMOND);
        IItemStack emerald = stack(Items.EMERALD);
        IItemStack gravel = stack(Blocks.GRAVEL);
        IItemStack dirt = stack(Blocks.DIRT);
        IIngredient cobble = stack(Blocks.COBBLESTONE);
        IIngredient stoneOre = new MCOreDictEntry("stone");
        Item stoneItem = Item.getItemFromBlock(Blocks.STONE);

        // ---- T1 addRecipe 基本行为 ----
        int p0 = size(PULV);
        ZenCrystalPulverizer.addRecipe(diamond, cobble, 123);
        check("T1.1 addRecipe 增加一条配方", size(PULV) == p0 + 1);
        CrystalPulverizerRecipe head = pulverizerHead();
        check("T1.2 脚本配方排在表头", head != null && head.getResult().getItem() == Items.DIAMOND);
        check("T1.3 energyCost 写入配方", head != null && head.getEnergyCost() == 123);
        check("T1.4 运行时配方有稳定的 runtime ID", head != null && head.getRecipeId() != null
            && head.getRecipeId().toString().startsWith("ydream_additional:crystal_pulverizer/runtime_"));

        // ---- T2 覆盖内置配方（同输入同产出）----
        ZenCrystalPulverizer.addRecipe(gravel, cobble, 100);
        CrystalPulverizerRecipe gravelHead = pulverizerHead();
        check("T2 同输入同产出时脚本配方优先匹配", gravelHead != null
            && gravelHead.getResult().getItem() == Item.getItemFromBlock(Blocks.GRAVEL)
            && gravelHead.getEnergyCost() == 100);

        // ---- T3 同产物两条配方 + 精确删除 ----
        ZenCrystalPulverizer.addRecipe(diamond, dirt, 456);
        check("T3.1 同产物不同输入的两条配方共存", pulverizerProducingCount(Items.DIAMOND) == 2);
        check("T3.2 两条运行时配方 ID 不冲突", pulverizerProducingIds(Items.DIAMOND) == 2);
        ZenCrystalPulverizer.removeRecipe(diamond, cobble);
        check("T3.3 removeRecipe(output,input) 只删命中那条", pulverizerProducingCount(Items.DIAMOND) == 1);
        check("T3.4 留下的是另一条（energy=456）", pulverizerProducingEnergies(Items.DIAMOND).contains(456));
        ZenCrystalPulverizer.removeRecipe(diamond);
        check("T3.5 单参 removeRecipe 删掉全部同产物", pulverizerProducingCount(Items.DIAMOND) == 0);

        // ---- T4 按输入删除（物品 ↔ 矿辞交叉）----
        // 此时粉碎机里仍有内置 gravel.json（input = ore:cobblestone）与 T2 的（input = 物品 cobblestone）
        ZenCrystalPulverizer.removeRecipeByInput(cobble);
        check("T4.1 物品 matcher 能命中矿辞输入的配方", !pulverizerConsumes(new ItemStack(Blocks.COBBLESTONE)));
        ZenCrystalPulverizer.addRecipe(dirt, stack(Blocks.STONE), 50);
        ZenCrystalPulverizer.removeRecipeByInput(stoneOre);
        check("T4.2 矿辞 matcher 能命中物品输入的配方", !pulverizerConsumes(new ItemStack(Blocks.STONE)));

        // ---- T5 参数校验 ----
        int p1 = size(PULV);
        ZenCrystalPulverizer.addRecipe(null, cobble, 100);                                     // 产物 null
        ZenCrystalPulverizer.addRecipe(stack(new ItemStack(Items.DIAMOND, 100)), cobble, 100);  // 产物 count>64
        ZenCrystalPulverizer.addRecipe(diamond, cobble, -1);                                   // 负能耗
        ZenCrystalPulverizer.addRecipe(diamond, null, 100);                                    // 输入 null
        check("T5.1 产物 null / count>64 / 负能耗 / 输入 null 全部被拒绝", size(PULV) == p1);
        ZenCrystalPulverizer.addRecipe(diamond, new MCOreDictEntry("ydream_additionalTestNoSuchOre"), 100);
        check("T5.2 未注册矿辞被接受（可能稍后注册）", size(PULV) == p1 + 1);
        ZenCrystalPulverizer.removeAll();
        check("T5.3 removeAll 清空该机器", size(PULV) == 0);

        // ---- T6 聚合器：counts 与校验 ----
        int a0 = size(AGG);
        ZenCrystalAggregator.addRecipeWithCounts(emerald, new IIngredient[]{cobble, dirt}, new int[]{2, 4}, 800);
        CrystalAggregatorRecipe aggHead = YDreamRecipeRegistry.<CrystalAggregatorRecipe>getRecipes(AGG).get(0);
        check("T6.1 聚合器写入 2 个有效输入", aggHead.getInputs().size() == 2);
        check("T6.2 每个输入的消耗数量正确", aggHead.getEffectiveCounts().get(0) == 2
            && aggHead.getEffectiveCounts().get(1) == 4);
        check("T6.3 聚合器 energyCost 正确", aggHead.getEnergyCost() == 800);
        int a1 = size(AGG);
        ZenCrystalAggregator.addRecipeWithCounts(emerald, new IIngredient[]{cobble}, new int[]{128}, 800);
        ZenCrystalAggregator.addRecipeWithCounts(emerald, new IIngredient[]{cobble, dirt}, new int[]{1}, 800);
        ZenCrystalAggregator.addRecipe(emerald, null, null, null, 800);
        ZenCrystalAggregator.addRecipe(emerald, cobble, dirt, stack(Blocks.STONE), -5);
        check("T6.4 count>64 / counts 长度不符 / 全空输入 / 负能耗 全部被拒绝", size(AGG) == a1);
        ZenCrystalAggregator.removeRecipeByInput(dirt);
        check("T6.5 聚合器按输入删除", size(AGG) == a0);

        // 中间空槽：counts 必须跟着「保留下来的输入」对齐（B 空 → C 的 count 3 必须落到 dirt 上）
        ZenCrystalAggregator.addRecipeWithCounts(emerald,
            new IIngredient[]{cobble, null, dirt}, new int[]{2, 1, 3}, 700);
        CrystalAggregatorRecipe gapHead = YDreamRecipeRegistry.<CrystalAggregatorRecipe>getRecipes(AGG).get(0);
        check("T6.6 中间空槽时输入与 counts 仍对齐", gapHead.getInputs().size() == 2
            && gapHead.getEffectiveCounts().get(0) == 2
            && gapHead.getEffectiveCounts().get(1) == 3
            && gapHead.getInputs().get(1).apply(new ItemStack(Blocks.DIRT)));
        ZenCrystalAggregator.removeRecipe(emerald);

        int a3 = size(AGG);
        ZenCrystalAggregator.addRecipe(emerald, new MCOreDictEntry("ydream_additionalTestNoSuchOre"), null, null, 100);
        check("T6.7 聚合器把未注册矿辞当作有效输入", size(AGG) == a3 + 1);

        ZenCrystalAggregator.addRecipe(emerald, stoneOre.amount(3), dirt.withAmount(2), 200);
        var two = YDreamRecipeRegistry.<CrystalAggregatorRecipe>getRecipes(AGG).getFirst();
        check("T6.8 双输入分别读取矿辞和物品数量", two.getEffectiveCounts().equals(List.of(3, 2))
            && two.getEnergyCost() == 200);
        var stones = new ItemStack(Blocks.STONE, 2);
        var soils = new ItemStack(Blocks.DIRT, 5);
        var slots = List.of(soils, ItemStack.EMPTY, stones);
        check("T6.9 矿辞数量不足时不能匹配", !two.matches(slots));
        stones.setCount(4);
        two.consumeInputs(slots);
        check("T6.10 乱序放置时只扣实际所需数量", stones.getCount() == 1 && soils.getCount() == 3);

        ZenCrystalAggregator.addRecipe(emerald, cobble.amount(2), null, dirt.withAmount(4), 200);
        var legacy = YDreamRecipeRegistry.<CrystalAggregatorRecipe>getRecipes(AGG).getFirst();
        check("T6.11 五参数旧写法跳过中间空位", legacy.getEffectiveCounts().equals(List.of(2, 4)));
        ZenCrystalAggregator.addRecipeWithCounts(emerald, new IIngredient[]{stoneOre.amount(5)}, new int[]{1}, 200);
        var explicit = YDreamRecipeRegistry.<CrystalAggregatorRecipe>getRecipes(AGG).getFirst();
        check("T6.12 显式数量覆盖矿辞包装的数量", explicit.getEffectiveCounts().equals(List.of(1))
            && explicit.matches(List.of(new ItemStack(Blocks.STONE), ItemStack.EMPTY, ItemStack.EMPTY)));
        int valid = size(AGG);
        ZenCrystalAggregator.addRecipe(emerald, stoneOre.amount(0), 200);
        ZenCrystalAggregator.addRecipe(emerald, stoneOre.amount(65), dirt, 200);
        check("T6.13 简写也拒绝超出 1–64 的数量", size(AGG) == valid);
        ZenCrystalAggregator.addRecipe(emerald, new MCOreDictEntry("ydream_additionalTestNoSuchOre").amount(3), 200);
        check("T6.14 带数量的未注册矿辞保留到后续注册", size(AGG) == valid + 1
            && YDreamRecipeRegistry.<CrystalAggregatorRecipe>getRecipes(AGG).getFirst().getEffectiveCounts().equals(List.of(3)));
        ZenCrystalAggregator.removeAll();
        check("T6.15 聚合器 removeAll", size(AGG) == 0);

        // ---- T7 四台机器列表相互独立 ----
        int g0 = size(GRIND);
        int e0 = size(ETCH);
        int a2 = size(AGG);
        int p2 = size(PULV);
        ZenCircuitBoardEtcher.addRecipe(emerald, cobble, dirt, stack(Blocks.STONE), 100);
        check("T7.1 蚀刻机新增不影响其它三台", size(ETCH) == e0 + 1 && size(GRIND) == g0
            && size(AGG) == a2 && size(PULV) == p2);
        CircuitBoardEtcherRecipe etchHead = YDreamRecipeRegistry.<CircuitBoardEtcherRecipe>getRecipes(ETCH).get(0);
        check("T7.2 蚀刻机表头是脚本配方且输入齐全", etchHead.getResult().getItem() == Items.EMERALD
            && etchHead.getEffective().size() == 3);
        ZenCircuitBoardEtcher.removeRecipe(emerald, dirt);
        check("T7.3 蚀刻机 removeRecipe(output,input)", size(ETCH) == e0);
        ZenCircuitBoardEtcher.addRecipe(emerald, dirt.withAmount(2), stoneOre.amount(3), 400);
        var etchTwo = YDreamRecipeRegistry.<CircuitBoardEtcherRecipe>getRecipes(ETCH).getFirst();
        check("T7.4 蚀刻机双输入使用相同的数量规则", etchTwo.getEffectiveCounts().equals(List.of(2, 3))
            && etchTwo.getEnergyCost() == 400);
        ZenCircuitBoardEtcher.removeRecipe(emerald, stoneOre);
        check("T7.5 仍可用单个矿辞删除多数量配方", size(ETCH) == e0);

        // ---- T8 石英磨 removeAll 的隔离性 ----
        int g1 = size(GRIND);
        ZenQuartzGrindstone.removeAll();
        check("T8.1 石英磨 removeAll 清空自己", size(GRIND) == 0 && g1 > 0);
        check("T8.2 removeAll 不影响粉碎机", size(PULV) == p2);

        YDreamAdditional.LOGGER.info("[CrT-TEST] note: built-in machine recipes are mutated in this "
            + "session only; restarting the server reloads them from JSON");
    }
}
