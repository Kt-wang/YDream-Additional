package ydream_additional.client.gui;

import ae2.client.gui.AEBaseGui;
import ae2.client.gui.style.GuiStyleManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.text.TextComponentTranslation;
import ydream_additional.client.gui.icon.MachineSprite;
import ydream_additional.client.gui.widgets.BlitterIconButton;
import ydream_additional.container.ContainerResonatingPatternConverter;

public class GuiResonatingPatternConverter extends AEBaseGui<ContainerResonatingPatternConverter> {

    private static final String STYLE_PATH = "/screens/resonating_pattern_converter_menu.json";

    public GuiResonatingPatternConverter(InventoryPlayer playerInv) {
        super(new ContainerResonatingPatternConverter(playerInv), playerInv,
            GuiStyleManager.loadStyleDoc(STYLE_PATH));

        var convert = new BlitterIconButton(getContainer()::onConverterPattern, MachineSprite.CONVERT::getBlitter);
        convert.setMessage(new TextComponentTranslation("ydream_additional.gui.resonating_pattern_converter.convert"));
        widgets.add("converter", convert);
        MachinePanel.addTo(this, buttonList);
    }
}
