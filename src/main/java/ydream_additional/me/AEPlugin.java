package ydream_additional.me;

import ae2.api.features.GridLinkables;
import ae2.api.upgrades.Upgrades;
import ydream_additional.api.ids.YDreamConstants;
import ydream_additional.init.YDreamBlocks;
import ydream_additional.init.YDreamEnchantments;
import ydream_additional.item.tools.ToolLinkableHandler;

import net.minecraft.item.Item;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = YDreamConstants.MODID)
public class AEPlugin {

    private static boolean toolsRegistered;

    /**
     * 部件形态的陨石样板供应器逻辑集合（弱引用自动清理）。
     * 部件没有 Tile.update()，其逻辑的 tickServer（产物入仓 + 工作轮刷新）由这里统一驱动。
     */
    private static final Set<ydream_additional.me.logic.MeteoritePatternProviderLogic> PART_LOGICS =
        Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    public static void registerMeteoritePartLogic(ydream_additional.me.logic.MeteoritePatternProviderLogic logic) {
        PART_LOGICS.add(logic);
    }

    public static void unregisterMeteoritePartLogic(ydream_additional.me.logic.MeteoritePatternProviderLogic logic) {
        PART_LOGICS.remove(logic);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (!toolsRegistered) {
            toolsRegistered = true;
            registerLinkableTools();
        }
        // 驱动部件形态供应器逻辑（方块形态由 Tile.update 驱动，不在这里）
        synchronized (PART_LOGICS) {
            for (var logic : PART_LOGICS) {
                logic.tickServer();
            }
        }
    }

    private static void registerLinkableTools() {
        // Grid linkable: AE2's wireless access point resolves the handler per item, so every tool that
        // can ever be linkable must be registered -- not just the LinkableTool ones, otherwise a tool
        // carrying the Ender Link enchantment cannot even be placed into the access point's slot.
        for (Item item : Item.REGISTRY) {
            if (item == null || GridLinkables.get(item) != null) {
                continue;
            }
            if (item instanceof ydream_additional.item.tools.LinkableTool || YDreamEnchantments.isTool(item)) {
                GridLinkables.register(item, ToolLinkableHandler.INSTANCE);
            }
        }
    }

    public static void onCommonSetup() {
        // 集成接口可安装 1 张合成卡。
        Item integratedInterfaceItem = Item.getItemFromBlock(YDreamBlocks.INTEGRATED_INTERFACE);
        Item partItem = Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(
            YDreamConstants.MODID, "integrated_interface_part"));
        Upgrades.add(ae2.core.definitions.AEItems.CRAFTING_CARD.item(), integratedInterfaceItem, 1,
            "block.ydream_additional.integrated_interface");
        if (partItem != null) {
            Upgrades.add(ae2.core.definitions.AEItems.CRAFTING_CARD.item(), partItem, 1,
                "block.ydream_additional.integrated_interface");
        }

        // 末影接口：1×合成卡 + 1×模糊卡（含扩展版）
        addEnderInterfaceUpgrades(YDreamBlocks.ENDER_INTERFACE_BLOCK, "ender_interface_part",
            "block.ydream_additional.ender_interface");
        addEnderInterfaceUpgrades(YDreamBlocks.EX_ENDER_INTERFACE_BLOCK, "extended_ender_interface_part",
            "block.ydream_additional.extended_ender_interface");

        // 初级样板供应器：对齐 fork 对样板供应器的升级支持。
        // 注意不注册样板扩展卡——本机样板栏固定 5 槽，扩展卡无效果（fork getActivePatternSlots 取 min(库存,9+卡*9)）
        Item simpleProviderItem = Item.getItemFromBlock(YDreamBlocks.SIMPLE_PATTERN_PROVIDER_BLOCK);
        Item simpleProviderPart = Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(
            YDreamConstants.MODID, "simple_pattern_provider_part"));
        Upgrades.add(ae2.core.definitions.AEItems.PSEUDO_CRAFTING_CARD.item(), simpleProviderItem, 1,
            "block.ydream_additional.simple_pattern_provider");
        if (simpleProviderPart != null) {
            Upgrades.add(ae2.core.definitions.AEItems.PSEUDO_CRAFTING_CARD.item(), simpleProviderPart, 1,
                "block.ydream_additional.simple_pattern_provider");
        }

        // ME红石钟：1×红石卡（解锁红石控制模式）
        Item clockItem = Item.getItemFromBlock(YDreamBlocks.ME_REDSTONE_CLOCK);
        Item clockPart = Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(
            YDreamConstants.MODID, "me_redstone_clock_part"));
        Upgrades.add(ae2.core.definitions.AEItems.REDSTONE_CARD.item(), clockItem, 1,
            "block.ydream_additional.me_redstone_clock");
        if (clockPart != null) {
            Upgrades.add(ae2.core.definitions.AEItems.REDSTONE_CARD.item(), clockPart, 1,
                "block.ydream_additional.me_redstone_clock");
        }

        // 陨石样板供应器：4×加速卡 + 1×晶体生长卡
        Item meteoriteItem = Item.getItemFromBlock(YDreamBlocks.METEORITE_PATTERN_PROVIDER_BLOCK);
        Item meteoritePart = Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(
            YDreamConstants.MODID, "meteorite_pattern_provider_part"));
        Item growthCard = Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(
            YDreamConstants.MODID, "crystal_growth_card"));
        Upgrades.add(ae2.core.definitions.AEItems.SPEED_CARD.item(), meteoriteItem, 4,
            "block.ydream_additional.meteorite_pattern_provider");
        if (meteoritePart != null) {
            Upgrades.add(ae2.core.definitions.AEItems.SPEED_CARD.item(), meteoritePart, 4,
                "block.ydream_additional.meteorite_pattern_provider");
        }
        // 陨石超频卡：电路板蚀刻器/熵变仓/催生仓/谐振仓/粉碎机/聚合器 2 张，
        // 自装配样板供应器 4 张
        Item overloadCard = Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(
            YDreamConstants.MODID, "overload_card"));
        if (overloadCard != null) {
            Upgrades.add(overloadCard, Item.getItemFromBlock(YDreamBlocks.CIRCUIT_BOARD_ETCHER), 2,
                "block.ydream_additional.circuit_board_etcher");
            Upgrades.add(overloadCard, Item.getItemFromBlock(YDreamBlocks.ENTROPY_VARIATION_CHAMBER), 2,
                "block.ydream_additional.entropy_variation_reaction_chamber");
            // 催生仓/谐振仓/粉碎机/聚合器：各 2 张（一次操作最多 4/1 刻）
            Upgrades.add(overloadCard, Item.getItemFromBlock(YDreamBlocks.CRYSTAL_GROWTH_CHAMBER), 2,
                "block.ydream_additional.crystal_growth_chamber");
            Upgrades.add(overloadCard, Item.getItemFromBlock(YDreamBlocks.CRYSTAL_VIBRATION_CHAMBER), 2,
                "block.ydream_additional.crystal_vibration_chamber");
            Upgrades.add(overloadCard, Item.getItemFromBlock(YDreamBlocks.CRYSTAL_PULVERIZER), 2,
                "block.ydream_additional.crystal_pulverizer");
            Upgrades.add(overloadCard, Item.getItemFromBlock(YDreamBlocks.CRYSTAL_AGGREGATOR), 2,
                "block.ydream_additional.crystal_aggregator");
            Upgrades.add(overloadCard, meteoriteItem, 4, "block.ydream_additional.meteorite_pattern_provider");
            if (meteoritePart != null) {
                Upgrades.add(overloadCard, meteoritePart, 4, "block.ydream_additional.meteorite_pattern_provider");
            }
        }

        registerMachineUpgrades();
        addGrowthCardSupport();

        if (growthCard != null) {
            Upgrades.add(growthCard, meteoriteItem, 1, "block.ydream_additional.meteorite_pattern_provider");
            if (meteoritePart != null) {
                Upgrades.add(growthCard, meteoritePart, 1, "block.ydream_additional.meteorite_pattern_provider");
            }

            // 谐振样板供应器：1×晶体生长卡
            Item resonatingItem = Item.getItemFromBlock(YDreamBlocks.RESONATING_PATTERN_PROVIDER);
            Item resonatingPart = Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(
                YDreamConstants.MODID, "resonating_pattern_provider_part"));
            Item exResonatingItem = Item.getItemFromBlock(YDreamBlocks.EX_RESONATING_PATTERN_PROVIDER_BLOCK);
            Item exResonatingPart = Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(
                YDreamConstants.MODID, "extended_resonating_pattern_provider_part"));
            Upgrades.add(growthCard, resonatingItem, 1, "block.ydream_additional.resonating_pattern_provider");
            if (resonatingPart != null) {
                Upgrades.add(growthCard, resonatingPart, 1, "block.ydream_additional.resonating_pattern_provider");
            }
            Upgrades.add(growthCard, exResonatingItem, 1, "block.ydream_additional.extended_resonating_pattern_provider");
            if (exResonatingPart != null) {
                Upgrades.add(growthCard, exResonatingPart, 1, "block.ydream_additional.extended_resonating_pattern_provider");
            }
        }
    }

    /**
     * 晶体生长卡登记。
     * 效果：催生仓会检查四周相邻的方块/部件，装了生长卡的设备等同于一台晶体催生加速器。
     */
    private static void addGrowthCardSupport() {
        Item growthCard = Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(
            YDreamConstants.MODID, "crystal_growth_card"));
        if (growthCard == null) {
            return;
        }

        // AE2 原版总线：各自独立显示名字（不给 group，避免 tooltip 被合并成一行）
        Upgrades.add(growthCard, ae2.core.definitions.AEParts.STORAGE_BUS.item(), 1);
        Upgrades.add(growthCard, ae2.core.definitions.AEParts.IMPORT_BUS.item(), 1);
        Upgrades.add(growthCard, ae2.core.definitions.AEParts.EXPORT_BUS.item(), 1);

        // AE2 接口（部件 + 方块）：共用一个「已存在」的翻译键，tooltip 合并成「ME接口」。
        // 注意 1.12.2 fork 没有 block.ae2.interface 键，机器名在 gui.ae2.Interface / tile.ae2.interface.name。
        String interfaceGroup = "gui.ae2.Interface";
        Upgrades.add(growthCard, ae2.core.definitions.AEParts.INTERFACE.item(), 1, interfaceGroup);
        Upgrades.add(growthCard, ae2.core.definitions.AEBlocks.INTERFACE.item(), 1, interfaceGroup);

        // 本模组：集成接口 / 末影接口（方块 + 部件）
        addGrowthCardToMachineAndPart(growthCard, YDreamBlocks.INTEGRATED_INTERFACE,
            "integrated_interface_part", "block.ydream_additional.integrated_interface");
        addGrowthCardToMachineAndPart(growthCard, YDreamBlocks.ENDER_INTERFACE_BLOCK,
            "ender_interface_part", "block.ydream_additional.ender_interface");
        addGrowthCardToMachineAndPart(growthCard, YDreamBlocks.EX_ENDER_INTERFACE_BLOCK,
            "extended_ender_interface_part", "block.ydream_additional.extended_ender_interface");
    }

    private static void addGrowthCardToMachineAndPart(Item growthCard, net.minecraft.block.Block block,
                                                      String partName, String group) {
        Item blockItem = Item.getItemFromBlock(block);
        if (blockItem != null) {
            Upgrades.add(growthCard, blockItem, 1, group);
        }
        Item part = Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(
            YDreamConstants.MODID, partName));
        if (part != null) {
            Upgrades.add(growthCard, part, 1, group);
        }
    }

    /**
     * 六台处理器机器的加速卡登记。
     * 机器接受哪些升级卡完全由这里决定：其它 mod 的卡想支持某台机器，
     * 由它自己调用 Upgrades.add(card, 机器物品, 上限) 登记即可，无需改本模组代码。
     */
    private static void registerMachineUpgrades() {
        Item speedCard = ae2.core.definitions.AEItems.SPEED_CARD.item();

        // 机器 -> 升级槽数量
        Object[][] machines = {
            { YDreamBlocks.CRYSTAL_AGGREGATOR, 4, "block.ydream_additional.crystal_aggregator" },
            { YDreamBlocks.CRYSTAL_PULVERIZER, 4, "block.ydream_additional.crystal_pulverizer" },
            { YDreamBlocks.CIRCUIT_BOARD_ETCHER, 4, "block.ydream_additional.circuit_board_etcher" },
            { YDreamBlocks.CRYSTAL_GROWTH_CHAMBER, 4, "block.ydream_additional.crystal_growth_chamber" },
            { YDreamBlocks.CRYSTAL_VIBRATION_CHAMBER, 3, "block.ydream_additional.crystal_vibration_chamber" },
            { YDreamBlocks.ENTROPY_VARIATION_CHAMBER, 4, "block.ydream_additional.entropy_variation_reaction_chamber" },
        };
        for (Object[] entry : machines) {
            Item machine = Item.getItemFromBlock((net.minecraft.block.Block) entry[0]);
            int slots = (Integer) entry[1];
            String group = (String) entry[2];
            if (machine == null) {
                continue;
            }
            Upgrades.add(speedCard, machine, slots, group);
        }
    }

    private static void addEnderInterfaceUpgrades(net.minecraft.block.Block block, String partName,
                                                  String group) {
        Item blockItem = Item.getItemFromBlock(block);
        Item part = Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(
            YDreamConstants.MODID, partName));
        Upgrades.add(ae2.core.definitions.AEItems.CRAFTING_CARD.item(), blockItem, 1, group);
        Upgrades.add(ae2.core.definitions.AEItems.FUZZY_CARD.item(), blockItem, 1, group);
        if (part != null) {
            Upgrades.add(ae2.core.definitions.AEItems.CRAFTING_CARD.item(), part, 1, group);
            Upgrades.add(ae2.core.definitions.AEItems.FUZZY_CARD.item(), part, 1, group);
        }
    }
}
