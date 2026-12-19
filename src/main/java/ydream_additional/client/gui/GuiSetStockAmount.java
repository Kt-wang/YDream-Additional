/*
 * 基于 AE2-Supergiant 的 GuiSetStockAmount，使用本模组的 ContainerSetStockAmount。
 */
package ydream_additional.client.gui;

import ae2.client.gui.AEBaseGui;
import ae2.client.gui.NumberEntryType;
import ae2.client.gui.implementations.AESubGui;
import ae2.client.gui.style.GuiStyleManager;
import ae2.client.gui.widgets.NumberEntryWidget;
import ae2.core.localization.GuiText;
import ydream_additional.container.ContainerSetStockAmount;

import net.minecraft.entity.player.InventoryPlayer;

public class GuiSetStockAmount extends AEBaseGui<ContainerSetStockAmount> {

    private static final String STYLE_PATH = "/screens/ydream_additional_util/stock_amount.json";

    private final NumberEntryWidget amount;
    private boolean amountInitialized;

    public GuiSetStockAmount(ContainerSetStockAmount container, InventoryPlayer playerInventory) {
        super(container, playerInventory, GuiStyleManager.loadStyleDoc(STYLE_PATH));

        widgets.add("save", new MachineNumberEntry.Key(GuiText.Set.text(), this::confirm));
        AESubGui.addBackButton(container, "back", widgets);

        this.amount = new MachineNumberEntry(style);
        widgets.add("amountToStock", this.amount);
        this.amount.setLongValue(1);
        this.amount.setTextFieldStyle(this.style.getWidget("amountToStockInput"));
        this.amount.setPreviewFieldStyle(this.style.getWidget("amountToStockPreview"));
        this.amount.setMinValue(0);
        this.amount.setOnConfirm(this::confirm);
        MachinePanel.addTo(this, buttonList);
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        if (!this.amountInitialized) {
            var whatToStock = getContainer().getWhatToStock();
            if (whatToStock != null) {
                this.amount.setType(NumberEntryType.of(whatToStock));
                this.amount.setLongValue(getContainer().getInitialAmount());
                this.amount.setMaxValue(getContainer().getMaxAmount());
                this.amountInitialized = true;
            }
        }
    }

    private void confirm() {
        this.amount.getIntValue().ifPresent(getContainer()::confirm);
    }
}
