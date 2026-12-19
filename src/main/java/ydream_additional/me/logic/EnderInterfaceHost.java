package ydream_additional.me.logic;

import ydream_additional.api.render.ICustomRenderBounding;

public interface EnderInterfaceHost extends IntegratedInterfaceHost, ICustomRenderBounding {

    EnderInterfaceLogic getEnderInterfaceLogic();

    void markForLogicClientUpdate();

    /**
     * 末影接口不是样板容器，不在样板访问终端显示
     */
    @Override
    default boolean isVisibleInTerminal() {
        return false;
    }

    @Override
    default boolean enableCustomRenderBounding() {
        return getEnderInterfaceLogic().isRenderRangeInClient();
    }

    @Override
    default int getRange() {
        return getEnderInterfaceLogic().getRange();
    }

    @Override
    boolean isExtended();
}
