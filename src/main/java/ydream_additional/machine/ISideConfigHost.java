/*
 * 拥有侧面配置的机器 Tile。
 */
package ydream_additional.machine;

public interface ISideConfigHost {

    SideConfigData getSideConfig();

    /** 机器自身 GUI 在 GuiHandler 中的 ID（侧配界面"返回"按钮用；编译期常量内联，服务端不会加载 GuiHandler） */
    int getMachineGuiId();
}
