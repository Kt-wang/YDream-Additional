/*
 * 两个数值输入（脉冲间隔/脉冲宽度）+ 音效开关 + 红石模式（需红石卡）。
 */
package ydream_additional.client.gui;

import ae2.api.config.RedstoneMode;
import ae2.client.gui.widgets.NumberEntryWidget;
import ae2.core.definitions.AEItems;
import ydream_additional.api.settings.YDreamSettingAppearances;
import ydream_additional.api.settings.YDreamSettings;
import ydream_additional.api.settings.SoundMode;
import ydream_additional.client.gui.icon.YDreamIcon;
import ydream_additional.client.gui.widgets.YDreamSettingToggleButton;
import ydream_additional.container.ContainerMERedstoneClock;
import ydream_additional.me.logic.MERedstoneClockHost;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.text.ITextComponent;

import java.util.List;

public class GuiMERedstoneClock extends GuiAdaptiveUpgradeable<ContainerMERedstoneClock> {

    private static final String STYLE_PATH = "/screens/me_redstone_clock_menu.json";

    private final YDreamSettingToggleButton<SoundMode> soundModeButton;
    private final YDreamSettingToggleButton<RedstoneMode> redstoneModeButton;
    private final NumberEntryWidget levelCountHold;
    private final NumberEntryWidget levelPulseWidth;

    public GuiMERedstoneClock(InventoryPlayer playerInv, MERedstoneClockHost host) {
        super(new ContainerMERedstoneClock(playerInv, host), playerInv, STYLE_PATH, false);

        this.soundModeButton = new YDreamSettingToggleButton<>(
            YDreamSettings.SOUND_MODE, SoundMode.UNMUTE,
            value -> value == SoundMode.UNMUTE
                ? YDreamIcon.SOUND_UNMUTE.getBlitter()
                : YDreamIcon.SOUND_MUTE.getBlitter(),
            value -> tooltipLines(YDreamSettings.SOUND_MODE, value));
        this.addToLeftToolbar(this.soundModeButton);

        this.redstoneModeButton = new YDreamSettingToggleButton<>(
            YDreamSettings.REDSTONE_CONTROLLED_NO_PULSE, RedstoneMode.HIGH_SIGNAL,
            GuiMERedstoneClock::redstoneIcon,
            value -> tooltipLines(YDreamSettings.REDSTONE_CONTROLLED_NO_PULSE, value));
        this.addToLeftToolbar(this.redstoneModeButton);

        this.levelCountHold = new MachineNumberEntry(style);
        widgets.add("level_count_hold", this.levelCountHold);
        this.levelCountHold.setOnChange(this::onCountDownChange);
        this.levelCountHold.setOnConfirm(this::onClose);

        this.levelPulseWidth = new MachineNumberEntry(style);
        widgets.add("level_pulse_width", this.levelPulseWidth);
        this.levelPulseWidth.setOnChange(this::onPulseWidthChange);
        this.levelPulseWidth.setOnConfirm(this::onClose);
        MachinePanel.addTo(this, buttonList);
    }

    @Override
    public void initGui() {
        super.initGui();
        // NumberEntryWidget 的输入框使用独立于加减按钮的绝对布局，切换样式后必须重定位。
        levelCountHold.setTextFieldStyle(style.getWidget("level_count_hold_input"));
        levelPulseWidth.setTextFieldStyle(style.getWidget("level_pulse_width_input"));
    }

    private static ae2.client.gui.style.Blitter redstoneIcon(RedstoneMode value) {
        var icon = switch (value) {
            case IGNORE -> ae2.client.gui.Icon.REDSTONE_IGNORE;
            case HIGH_SIGNAL -> ae2.client.gui.Icon.REDSTONE_HIGH;
            case LOW_SIGNAL -> ae2.client.gui.Icon.REDSTONE_LOW;
            default -> ae2.client.gui.Icon.REDSTONE_IGNORE;
        };
        return icon.getBlitter();
    }

    private static <T extends Enum<T>> List<ITextComponent> tooltipLines(ae2.api.config.Setting<T> setting,
                                                                         T value) {
        var appearance = YDreamSettingAppearances.getOrNull(setting, value);
        return appearance != null ? appearance.getTooltipLines() : List.of();
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        ContainerMERedstoneClock menu = getContainer();

        this.soundModeButton.set(menu.soundMode);

        boolean hasRedstoneCard = menu.hasUpgrade(AEItems.REDSTONE_CARD.item());
        this.redstoneModeButton.setVisibility(hasRedstoneCard);
        this.redstoneModeButton.set(menu.getRedStoneMode());

        this.levelCountHold.setLongValue(menu.pulseCountHold);
        this.levelPulseWidth.setLongValue(menu.pulseWidthTicks);
    }

    private void onCountDownChange() {
        this.levelCountHold.getIntValue().ifPresent(value -> {
            if (value != getContainer().pulseCountHold) {
                getContainer().sendChangePulseCountHold(value);
            }
        });
    }

    private void onPulseWidthChange() {
        this.levelPulseWidth.getIntValue().ifPresent(value -> {
            if (value != getContainer().pulseWidthTicks) {
                getContainer().sendChangePulseWidthTicks(value);
            }
        });
    }

    private void onClose() {
        if (this.mc.player != null) {
            this.mc.player.closeScreen();
        }
    }
}
