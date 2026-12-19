/*
 * 维度使用整数 ID。
 */
package ydream_additional.api.util;

import net.minecraft.util.math.BlockPos;

import java.util.Objects;

public final class GlobalPos {

    private final int dimension;
    private final BlockPos pos;

    public GlobalPos(int dimension, BlockPos pos) {
        this.dimension = dimension;
        this.pos = Objects.requireNonNull(pos, "pos");
    }

    public int getDimension() {
        return dimension;
    }

    public BlockPos getPos() {
        return pos;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GlobalPos that)) return false;
        return dimension == that.dimension && pos.equals(that.pos);
    }

    @Override
    public int hashCode() {
        return 31 * dimension + pos.hashCode();
    }

    @Override
    public String toString() {
        return "GlobalPos{dim=" + dimension + ", " + pos + "}";
    }

    /**
     * Create a GlobalPos from dimension and block position.
     */
    public static GlobalPos of(int dimension, BlockPos pos) {
        return new GlobalPos(dimension, pos);
    }
}
