/*
 * Ports identify which I/O side a component slot belongs to.
 */
package ydream_additional.machine.component;

public enum InvPort {
    /** Main working input */
    WORK,
    /** Primary input */
    INPUT,
    /** Primary output */
    OUTPUT,
    /** Upgrades */
    UPGRADES,
    /** Configuration */
    CONFIG;

    public boolean canOutput() {
        return this == OUTPUT || this == WORK;
    }

    public boolean canInput() {
        return this == INPUT || this == WORK || this == UPGRADES || this == CONFIG;
    }
}
