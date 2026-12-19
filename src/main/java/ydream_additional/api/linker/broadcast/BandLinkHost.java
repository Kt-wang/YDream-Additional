package ydream_additional.api.linker.broadcast;

public interface BandLinkHost {

    /** 同一坐标可能被新设备复用，断开前要核对当前归属。 */
    default String getBandName() { return ""; }

    void cleanConnectionPermanent();
}
