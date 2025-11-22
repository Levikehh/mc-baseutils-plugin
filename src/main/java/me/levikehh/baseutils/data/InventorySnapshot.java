package me.levikehh.baseutils.data;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public record InventorySnapshot(ItemStack[] storage, ItemStack[] armor, ItemStack[] extra) {
    public static InventorySnapshot emptyFor(Player player) {
        PlayerInventory inv = player.getInventory();

        return new InventorySnapshot(
                new ItemStack[inv.getStorageContents().length],
                new ItemStack[inv.getArmorContents().length],
                emptyExtra(inv));
    }

    private static ItemStack[] emptyExtra(PlayerInventory inv) {
        try {
            return new ItemStack[inv.getExtraContents().length];
        } catch (NoSuchMethodError e) {
            return new ItemStack[] { null };
        }
    }
}