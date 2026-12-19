package ydream_additional.client.gui;

import ydream_additional.api.linker.broadcast.networking.BroadcastBandsField;
import ydream_additional.client.gui.widgets.YDreamTextField;
import ydream_additional.network.FrequencyBandActionPacket;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.tileentity.TileEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 两台设备共享可见频段快照，但进入链接页的动作由各自的菜单处理。 */
abstract class GuiBandList extends GuiBroadcastSubMenu {
    private final Rows rows = new Rows(10, 45, 176, 10, 16);
    private final List<BroadcastBandsField.Entry> filtered = new ArrayList<>();
    private List<BroadcastBandsField.Entry> bands = List.of();
    private YDreamTextField search;
    private boolean loaded;

    GuiBandList(Container container, TileEntity tile) {
        super(container, tile, "frequency_band", "frequency_bands", 196, 215);
    }

    protected abstract void select(String name);

    @Override
    public void initGui() {
        super.initGui();
        search = input(0, 13, 26, 120, "ydream_additional.gui.ender.search", false);
        requestData(FrequencyBandActionPacket.REQUEST_BANDS_LIST);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (tick % 20 == 0) requestData(FrequencyBandActionPacket.REQUEST_BANDS_LIST);
    }

    public final void acceptBands(BroadcastBandsField field) {
        loaded = true;
        bands = field == null ? List.of() : field.getBands();
        filter();
    }

    @Override
    protected void inputChanged() {
        filter();
        rows.scroll(0);
    }

    private void filter() {
        filtered.clear();
        String query = search == null ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
        for (var band : bands) {
            if (band.getName().toLowerCase(Locale.ROOT).contains(query)) filtered.add(band);
        }
        rows.size(filtered.size());
    }

    @Override
    protected boolean clickControl(int x, int y) {
        int index = rows.index(x, y);
        if (index < 0) return false;
        select(filtered.get(index).getName());
        return true;
    }

    @Override
    protected void drawPanel() {
        centered(filtered.size() + " / " + bands.size(), new Area(135, 23, 50, 18), PURPLE);
        rows.draw(caption(!loaded ? "loading" : bands.isEmpty() ? "empty" : "no_match"), this::drawBand);
    }

    private void drawBand(int index, Area row) {
        var band = filtered.get(index);
        boolean linked = band.getName().equals(currentBand());
        int y = row.y() + 4;
        int right = row.x() + row.w() - 14;
        fit(">", right + 4, y, 9, hovered(row) ? TEXT : MUTED);
        if (band.isEncrypted()) {
            right -= 12;
            drawRect(right + 2, y, right + 7, y + 5, 0xffd9ae78);
            drawRect(right + 3, y + 1, right + 6, y + 4, 0xff191923);
            drawRect(right + 1, y + 4, right + 8, y + 9, 0xffd9ae78);
            drawRect(right + 4, y + 5, right + 5, y + 8, 0xff191923);
        }
        String visibility = I18n.format("ydream_additional.menu.frequency_band.private");
        if (!band.isPublic()) {
            int w = Math.min(44, fontRenderer.getStringWidth(visibility));
            right -= w + 3;
            fit(visibility, right, y, w, PURPLE);
        }
        if (linked) drawRect(row.x(), row.y() + 2, row.x() + 2, row.y() + 14, 0xff66bba8);
        fit(band.getName(), row.x() + 5, y, right - row.x() - 8, linked ? TEAL : TEXT);
        if (hovered(row)) {
            hint(band.getName() + (linked ? "\n" + caption("linked") : "")
                    + "\n" + (band.isPublic() ? caption("public") : visibility)
                    + (band.isEncrypted() ? "\n" + I18n.format("ydream_additional.menu.frequency_band.encrypted") : ""));
        }
    }
}
