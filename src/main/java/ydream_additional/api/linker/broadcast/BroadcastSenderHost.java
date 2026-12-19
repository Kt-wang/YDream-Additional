/*
 * Objects implementing this can act as broadcast senders.
 */
package ydream_additional.api.linker.broadcast;

public interface BroadcastSenderHost extends BandLinkHost {

    /**
     * How many channels this sender can provide to the band.
     */
    int getCouldSendChannels();
}
