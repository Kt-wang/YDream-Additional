/*
 * Receiver end of a broadcast device should implement this.
 */
package ydream_additional.api.linker.broadcast;

public interface BroadcastReceiverHost extends BandLinkHost {

    /**
     * How many channels this receiver expects to be assigned.
     */
    int getExpectedChannels();

    /** 空闲中继仍需要网络供电，才能在下游接入设备时触发重新寻路。 */
    default boolean requiresIdleConnection() {
        return false;
    }
}
