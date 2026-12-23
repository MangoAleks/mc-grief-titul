package local.titlemenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class TitleMenu extends JavaPlugin implements Listener {
    private static final int CLOSE_SLOT = 22;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Открыть меню можно только в игре.");
            return true;
        }
        if (args.length != 0) {
            player.sendMessage(Component.text("Для меню введите /title. Для стандартной команды используйте /minecraft:title.", NamedTextColor.YELLOW));
            return true;
        }
        player.openInventory(new Menu().getInventory());
        return true;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof Menu)) return;
        event.setCancelled(true);
        if (event.getRawSlot() == CLOSE_SLOT && event.getWhoClicked() instanceof Player player) {
            Bukkit.getScheduler().runTask(this, () -> {
                if (player.getOpenInventory().getTopInventory() == top) player.closeInventory();
            });
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Menu) {
            event.setCancelled(true);
        }
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getOpenInventory().getTopInventory().getHolder() instanceof Menu) {
                player.closeInventory();
            }
        }
    }

    private static final class Menu implements InventoryHolder {
        private final Inventory inventory = Bukkit.createInventory(this, 27,
            Component.text("Титулы • Тестовое меню", NamedTextColor.DARK_PURPLE));

        Menu() {
            ItemStack border = item(Material.PURPLE_STAINED_GLASS_PANE, " ", NamedTextColor.WHITE);
            for (int i : new int[]{0, 1, 7, 8, 9, 17, 18, 19, 25, 26}) inventory.setItem(i, border);
            inventory.setItem(13, item(Material.NAME_TAG, "Здесь появятся титулы", NamedTextColor.GOLD));
            inventory.setItem(CLOSE_SLOT, item(Material.BARRIER, "Закрыть", NamedTextColor.RED));
        }

        private static ItemStack item(Material material, String name, NamedTextColor color) {
            ItemStack stack = new ItemStack(material);
            stack.editMeta(meta -> meta.displayName(Component.text(name, color)
                .decoration(TextDecoration.ITALIC, false)));
            return stack;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
