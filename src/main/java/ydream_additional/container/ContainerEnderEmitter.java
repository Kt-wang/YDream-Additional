/*
 * Player inventory slots only; the emitter has no upgrade slots.
 */
package ydream_additional.container;

import ae2.container.AEBaseContainer;
import ae2.container.SlotSemantics;
import ydream_additional.tile.ender.TileEnderEmitter;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

public class ContainerEnderEmitter extends AEBaseContainer {
    private final TileEnderEmitter tile;

    public ContainerEnderEmitter(InventoryPlayer pi, TileEnderEmitter t) {
        super(pi, t);
        this.tile = t;

        // 与广播装置主屏对齐，只移动背包显示位置，槽位顺序不变。
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlot(new Slot(pi, c + r * 9 + 9, 8 + c * 18, 131 + r * 18), SlotSemantics.PLAYER_INVENTORY);
        for (int c = 0; c < 9; c++)
            addSlot(new Slot(pi, c, 8 + c * 18, 189), SlotSemantics.PLAYER_HOTBAR);
    }

    public TileEnderEmitter getTile() { return tile; }

    @Override
    public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer p) { return true; }
}
