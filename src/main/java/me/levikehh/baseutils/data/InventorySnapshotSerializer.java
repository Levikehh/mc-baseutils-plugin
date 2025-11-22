package me.levikehh.baseutils.data;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import hu.nomindz.devkit.data.DataSerializer;

public final class InventorySnapshotSerializer implements DataSerializer<InventorySnapshot> {
    @Override
    public void serialize(InventorySnapshot snapshot, OutputStream out) throws IOException {
        try (BukkitObjectOutputStream bout = new BukkitObjectOutputStream(out)) {
            this.writeItems(bout, snapshot.storage());
            this.writeItems(bout, snapshot.armor());
            this.writeItems(bout, snapshot.extra());
            bout.flush();
        } catch (IOException exception) {
            throw new IOException("Failed to serialize InventorySnapshot", exception);
        }
    }

    @Override
    public InventorySnapshot deserialize(InputStream in) throws IOException {
        try (BukkitObjectInputStream bin = new BukkitObjectInputStream(in)) {
            ItemStack[] storage = this.readItems(bin);
            ItemStack[] armor = this.readItems(bin);
            ItemStack[] extra = this.readItems(bin);
            return new InventorySnapshot(storage, armor, extra);
        } catch (IOException | ClassNotFoundException e) {
            throw new IOException("Failed to deserialize InventorySnapshot", e);
        }
    }

    private void writeItems(BukkitObjectOutputStream out, ItemStack[] items) throws IOException {
        out.writeInt(items.length);
        for (ItemStack itemStack : items) {
            out.writeObject(itemStack);
        }
    }

    private ItemStack[] readItems(BukkitObjectInputStream in) throws IOException, ClassNotFoundException {
        int length = in.readInt();
        ItemStack[] items = new ItemStack[length];
        for (int i = 0; i < length; i++) {
            Object itemStack = in.readObject();
            items[i] = (ItemStack) itemStack;
        }
        return items;
    }
}