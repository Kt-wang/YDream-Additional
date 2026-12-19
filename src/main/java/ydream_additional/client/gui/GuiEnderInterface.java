/*
 * 在接口 GUI 基础上增加黑白名单/范围显示开关与吸收范围调节按钮。
 */
package ydream_additional.client.gui;

import ae2.api.config.FuzzyMode;
import ae2.api.config.Settings;
import ae2.client.gui.Icon;
import ae2.client.gui.widgets.IconButton;
import ae2.client.gui.widgets.ServerSettingToggleButton;
import ae2.client.gui.widgets.SettingToggleButton;
import ae2.container.SlotSemantics;
import ae2.core.definitions.AEItems;
import ae2.core.localization.ButtonToolTips;
import ydream_additional.api.settings.YDreamSettingAppearances;
import ydream_additional.api.settings.YDreamSettings;
import ydream_additional.api.settings.BlackListMode;
import ydream_additional.api.settings.ShowRangeMode;
import ydream_additional.client.gui.icon.YDreamIcon;
import ydream_additional.client.gui.widgets.YDreamSettingToggleButton;
import ydream_additional.client.gui.widgets.BlitterIconButton;
import ydream_additional.container.ContainerEnderInterface;
import ydream_additional.me.logic.EnderInterfaceHost;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

import java.util.ArrayList;
import java.util.List;

public class GuiEnderInterface extends GuiAdaptiveUpgradeable<ContainerEnderInterface> {

    private static final String STYLE_PATH = "/screens/ender_interface_menu.json";
    private static final String EXTENDED_STYLE_PATH = "/screens/extended_ender_interface_menu.json";

    private final SettingToggleButton<FuzzyMode> fuzzyMode;
    private final YDreamSettingToggleButton<BlackListMode> blackListModeButton;
    private final YDreamSettingToggleButton<ShowRangeMode> showRangeButton;
    private final BlitterIconButton addRangeButton;
    private final BlitterIconButton reduceRangeButton;

    private final List<SetAmountButton> amountButtons = new ArrayList<>();

    public GuiEnderInterface(InventoryPlayer playerInv, EnderInterfaceHost host) {
        super(new ContainerEnderInterface(playerInv, host), playerInv,
            host.isExtended() ? EXTENDED_STYLE_PATH : STYLE_PATH, true);
        ContainerEnderInterface menu = getContainer();
        if (menu.extended) {
            compactLabel(SlotSemantics.CONFIG, "interface_config");
            compactLabel(SlotSemantics.STORAGE, "interface_stored_items");
        }

        this.fuzzyMode = new ServerSettingToggleButton<>(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);
        addToLeftToolbar(this.fuzzyMode);

        this.blackListModeButton = new YDreamSettingToggleButton<>(
            YDreamSettings.BLACK_LIST_MODE, BlackListMode.WHITELIST,
            value -> value == BlackListMode.BLACKLIST
                ? YDreamIcon.BLACK_LIST_MODE.getBlitter()
                : YDreamIcon.WHITE_LIST_MODE.getBlitter(),
            value -> tooltipLines(YDreamSettings.BLACK_LIST_MODE, value));
        addToLeftToolbar(this.blackListModeButton);

        this.showRangeButton = new YDreamSettingToggleButton<>(
            YDreamSettings.SHOW_RANGE_MODE, ShowRangeMode.HIDE_RANGE,
            value -> value == ShowRangeMode.SHOW_RANGE
                ? Icon.OVERLAY_ON.getBlitter()
                : Icon.OVERLAY_OFF.getBlitter(),
            value -> tooltipLines(YDreamSettings.SHOW_RANGE_MODE, value));
        addToLeftToolbar(this.showRangeButton);

        this.addRangeButton = new BlitterIconButton(() -> menu.sendChangeAbsorbRange(1),
            () -> YDreamIcon.ADDITION_SIGN.getBlitter());
        widgets.add("add_range_button", addRangeButton);

        this.reduceRangeButton = new BlitterIconButton(() -> menu.sendChangeAbsorbRange(-1),
            () -> YDreamIcon.SUBTRACTION_SIGN.getBlitter());
        widgets.add("reduce_range_button", reduceRangeButton);

        widgets.addOpenPriorityButton();

        List<Slot> configSlots = menu.getSlots(SlotSemantics.CONFIG);
        for (int i = 0; i < configSlots.size(); i++) {
            int slotIndex = i;
            SetAmountButton button = new SetAmountButton(() -> menu.openSetAmountMenu(slotIndex));
            button.setDisableBackground(true);
            button.setMessage(ButtonToolTips.InterfaceSetStockAmount.text());
            widgets.add("amtButton" + (1 + i), button);
            amountButtons.add(button);
        }
        MachinePanel.addTo(this, buttonList);
    }

    @Override
    public void initGui() {
        super.initGui();
        // 扩展版的窄调节栏已在底图上画好，AE2 默认 20px 按钮背景会遮住下一行槽位。
        boolean inset = getContainer().extended && isCompact();
        addRangeButton.setDisableBackground(inset);
        reduceRangeButton.setDisableBackground(inset);
    }

    private static <T extends Enum<T>> List<ITextComponent> tooltipLines(ae2.api.config.Setting<T> setting,
                                                                         T value) {
        var appearance = YDreamSettingAppearances.getOrNull(setting, value);
        return appearance != null ? appearance.getTooltipLines() : List.of();
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        ContainerEnderInterface menu = getContainer();

        this.fuzzyMode.set(menu.getFuzzyMode());
        this.fuzzyMode.setVisibility(menu.hasUpgrade(AEItems.FUZZY_CARD.item()));
        this.blackListModeButton.set(menu.blackListMode);
        this.showRangeButton.set(menu.showRange);

        setTextContent("absorb_range", new TextComponentString(String.valueOf(menu.absorbRange)));

        var configSlots = menu.getSlots(SlotSemantics.CONFIG);
        for (int i = 0; i < amountButtons.size(); i++) {
            var button = amountButtons.get(i);
            button.setVisibility(!configSlots.get(i).getStack().isEmpty());
        }
    }

    private static class SetAmountButton extends IconButton {

        public SetAmountButton(Runnable onPress) {
            super(onPress);
        }

        @Override
        protected Icon getIcon() {
            return this.hovered ? Icon.COG : Icon.COG_DISABLED;
        }
    }
}
