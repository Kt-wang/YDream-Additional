/*
 * Implemented by GUIs that render an YDreamUpgradePanel, exposes its
 * screen-space bounds (used for JEI exclusion areas).
 */
package ydream_additional.client.gui;

import java.awt.Rectangle;

public interface IUpgradePanelGui {

    /** @return screen-space bounds of the upgrade panel. */
    Rectangle getUpgradePanelArea();
}
