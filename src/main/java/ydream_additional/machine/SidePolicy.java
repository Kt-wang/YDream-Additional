/*
 * 侧面策略：
 * 控制自动化（漏斗/管道）能力暴露与主动搬运方向。
 */
package ydream_additional.machine;

public enum SidePolicy {

    ALL(true, true),
    INSERT(true, false),
    EXTRACT(false, true),
    NONE(false, false);

    private final boolean allowInsert;
    private final boolean allowExtract;

    SidePolicy(boolean allowInsert, boolean allowExtract) {
        this.allowInsert = allowInsert;
        this.allowExtract = allowExtract;
    }

    public boolean allowInsert() { return allowInsert; }
    public boolean allowExtract() { return allowExtract; }

    /** 点击时按 ALL → INSERT → EXTRACT → NONE 循环。 */
    public SidePolicy next() {
        return values()[(ordinal() + 1) & 3];
    }
}
