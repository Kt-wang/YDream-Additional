/*
 * 把 AE2 fork 内建图标（ae2.client.gui.Icon，如 CLEAR/BACK）适配为 IButtonIcon。
 */
package ydream_additional.client.gui.icon;

import ae2.client.gui.Icon;
import ae2.client.gui.style.Blitter;

public class AdaptedAE2Icon implements IButtonIcon {

    public static final AdaptedAE2Icon CLEAR = new AdaptedAE2Icon(Icon.CLEAR);
    public static final AdaptedAE2Icon BACK = new AdaptedAE2Icon(Icon.BACK);

    private final Icon icon;

    public AdaptedAE2Icon(Icon icon) {
        this.icon = icon;
    }

    @Override
    public Blitter getBlitter() {
        return icon.getBlitter();
    }
}
