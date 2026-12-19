package ydream_additional.container;

import ae2.api.util.IConfigManager;
import ae2.container.guisync.GuiSync;
import ae2.container.implementations.UpgradeableContainer;
import ydream_additional.api.settings.YDreamSettings;
import ydream_additional.api.settings.SoundMode;
import ydream_additional.me.logic.MERedstoneClockHost;

import net.minecraft.entity.player.InventoryPlayer;

public class ContainerMERedstoneClock extends UpgradeableContainer<MERedstoneClockHost> {

    private static final String ACTION_CHANGE_PULSE_HOLD = "change_pulse_count_hold";
    private static final String ACTION_CHANGE_PULSE_WIDTH = "change_pulse_width_ticks";

    @GuiSync(10)
    public int pulseCountHold = 10;

    @GuiSync(11)
    public int pulseWidthTicks = 1;

    @GuiSync(12)
    public SoundMode soundMode = SoundMode.UNMUTE;

    public ContainerMERedstoneClock(InventoryPlayer ip, MERedstoneClockHost host) {
        super(ip, host);

        registerClientAction(ACTION_CHANGE_PULSE_HOLD, Integer.class, this::onChangePulseCountHold);
        registerClientAction(ACTION_CHANGE_PULSE_WIDTH, Integer.class, this::onChangePulseWidthTicks);
    }

    public void sendChangePulseCountHold(int newValue) {
        sendClientAction(ACTION_CHANGE_PULSE_HOLD, newValue);
    }

    public void sendChangePulseWidthTicks(int newValue) {
        sendClientAction(ACTION_CHANGE_PULSE_WIDTH, newValue);
    }

    private void onChangePulseCountHold(int newValue) {
        getHost().getLogic().setCurrentHold(newValue);
    }

    private void onChangePulseWidthTicks(int newValue) {
        getHost().getLogic().setPulseWidthTicks(newValue);
    }

    @Override
    protected int getPlayerInventoryTop() {
        return 198;
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) {
            pulseCountHold = getHost().getLogic().getCurrentHold();
            pulseWidthTicks = getHost().getLogic().getPulseWidthTicks();
        }
        super.broadcastChanges();
    }

    @Override
    protected void loadSettingsFromHost(IConfigManager cm) {
        if (cm.hasSetting(YDreamSettings.REDSTONE_CONTROLLED_NO_PULSE)) {
            this.setRedStoneMode(cm.getSetting(YDreamSettings.REDSTONE_CONTROLLED_NO_PULSE));
        }
        if (cm.hasSetting(YDreamSettings.SOUND_MODE)) {
            this.soundMode = cm.getSetting(YDreamSettings.SOUND_MODE);
        }
    }
}
