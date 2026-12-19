/*
 * Provides a Blitter that describes how to render a button icon.
 */
package ydream_additional.client.gui.icon;

import ae2.client.gui.style.Blitter;

@FunctionalInterface
public interface IButtonIcon {
    Blitter getBlitter();
}
