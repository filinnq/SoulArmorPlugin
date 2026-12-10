package ru.custom.soularmor;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class SoulArmorPlugin extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {

    private NamespacedKey armorTypeKey;

    @Override
    public void onEnable() {
        this.armorTypeKey = new NamespacedKey(this, "custom_armor_type");
        Bukkit.getPluginManager().registerEvents(this, this);

        if (getCommand("giveskyarmor") != null) {
            getCommand("giveskyarmor").setExecutor(this);
            getCommand("giveskyarmor").setTabCompleter(this);
        }
        if (getCommand("givesoularmor") != null) {
            getCommand("givesoularmor").setExecutor(this);
            getCommand("givesoularmor").setTabCompleter(this);
        }
        getLogger().info("SoulArmorPlugin enabled!");
    }

    private ItemStack createSkyArmor(Material material) {
        String name = switch (material) {
            case NETHERITE_HELMET -> "Небесный шлем";
            case NETHERITE_CHESTPLATE -> "Небесный нагрудник";
            case NETHERITE_LEGGINGS -> "Небесные поножи";
            case NETHERITE_BOOTS -> "Небесные ботинки";
            default -> "Небесная броня";
        };

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        meta.displayName(Component.text(name)
                .color(NamedTextColor.GOLD)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));

        meta.lore(List.of(
                Component.text("Реликвия небес", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        meta.getPersistentDataContainer().set(armorTypeKey, PersistentDataType.STRING, "SKY");
        item.setItemMeta(meta);
        applyFourProtections(item);
        return item;
    }

        private ItemStack createSoulArmor(Material material) {
        String name = switch (material) {
            case NETHERITE_HELMET -> "Шлем души";
            case NETHERITE_CHESTPLATE -> "Нагрудник души";
            case NETHERITE_LEGGINGS -> "Поножи души";
            case NETHERITE_BOOTS -> "Ботинки души";
            default -> "Броня души";
        };

        EquipmentSlotGroup slotGroup = switch (material) {
            case NETHERITE_HELMET -> EquipmentSlotGroup.HEAD;
            case NETHERITE_CHESTPLATE -> EquipmentSlotGroup.CHEST;
            case NETHERITE_LEGGINGS -> EquipmentSlotGroup.LEGS;
            case NETHERITE_BOOTS -> EquipmentSlotGroup.FEET;
            default -> EquipmentSlotGroup.ARMOR;
        };

        double armorPoints = switch (material) {
            case NETHERITE_HELMET -> 3.0;
            case NETHERITE_CHESTPLATE -> 8.0;
            case NETHERITE_LEGGINGS -> 6.0;
            case NETHERITE_BOOTS -> 3.0;
            default -> 0.0;
        };

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        meta.displayName(Component.text(name)
                .color(NamedTextColor.BLUE)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));

        meta.lore(List.of(
                Component.text("✦ Привязано к душе (не выпадает при смерти)", NamedTextColor.AQUA)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("❤ +1 сердце при ношении", NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        meta.getPersistentDataContainer().set(armorTypeKey, PersistentDataType.STRING, "SOUL");

        String partKey = material.name().toLowerCase();

        meta.addAttributeModifier(Attribute.ARMOR, new AttributeModifier(
                new NamespacedKey(this, "soul_armor_" + partKey),
                armorPoints,
                AttributeModifier.Operation.ADD_NUMBER,
                slotGroup
        ));

        meta.addAttributeModifier(Attribute.ARMOR_TOUGHNESS, new AttributeModifier(
                new NamespacedKey(this, "soul_toughness_" + partKey),
                3.0,
                AttributeModifier.Operation.ADD_NUMBER,
                slotGroup
        ));

        meta.addAttributeModifier(Attribute.KNOCKBACK_RESISTANCE, new AttributeModifier(
                new NamespacedKey(this, "soul_kb_" + partKey),
                0.1,
                AttributeModifier.Operation.ADD_NUMBER,
                slotGroup
        ));

        meta.addAttributeModifier(Attribute.MAX_HEALTH, new AttributeModifier(
                new NamespacedKey(this, "soul_hp_" + partKey),
                2.0,
                AttributeModifier.Operation.ADD_NUMBER,
                slotGroup
        ));

        item.setItemMeta(meta);
        applyFourProtections(item);
        return item;
    }

    private void applyFourProtections(ItemStack item) {
        item.addUnsafeEnchantment(Enchantment.PROTECTION, 4);
        item.addUnsafeEnchantment(Enchantment.FIRE_PROTECTION, 4);
        item.addUnsafeEnchantment(Enchantment.BLAST_PROTECTION, 4);
        item.addUnsafeEnchantment(Enchantment.PROJECTILE_PROTECTION, 4);
    }

    private boolean isSkyArmor(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        return "SKY".equals(pdc.get(armorTypeKey, PersistentDataType.STRING));
    }

    private boolean isSoulArmor(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        return "SOUL".equals(pdc.get(armorTypeKey, PersistentDataType.STRING));
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        CraftingInventory inv = event.getInventory();
        ItemStack[] matrix = inv.getMatrix();
        if (matrix.length != 9) return;

        if (!isMaterial(matrix[0], Material.NETHERITE_INGOT) ||
            !isMaterial(matrix[2], Material.NETHERITE_INGOT) ||
            !isMaterial(matrix[6], Material.NETHERITE_INGOT) ||
            !isMaterial(matrix[8], Material.NETHERITE_INGOT)) {
            return;
        }

        if (!isMaterial(matrix[1], Material.NETHER_STAR)) return;

        if (!isMaterial(matrix[3], Material.ENCHANTED_GOLDEN_APPLE) ||
            !isMaterial(matrix[5], Material.ENCHANTED_GOLDEN_APPLE) ||
            !isMaterial(matrix[7], Material.ENCHANTED_GOLDEN_APPLE)) {
            return;
        }

        ItemStack center = matrix[4];
        if (!isSkyArmor(center)) return;

        Material centerType = center.getType();
        if (centerType == Material.NETHERITE_HELMET ||
            centerType == Material.NETHERITE_CHESTPLATE ||
            centerType == Material.NETHERITE_LEGGINGS ||
            centerType == Material.NETHERITE_BOOTS) {
            inv.setResult(createSoulArmor(centerType));
        }
    }

    private boolean isMaterial(ItemStack item, Material expected) {
        return item != null && item.getType() == expected && item.getAmount() >= 1;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (event.getKeepInventory()) return;

        Iterator<ItemStack> iterator = event.getDrops().iterator();
        while (iterator.hasNext()) {
            ItemStack drop = iterator.next();
            if (isSoulArmor(drop)) {
                iterator.remove();
                event.getItemsToKeep().add(drop);
            }
        }
    }

    @EventHandler
    public void onGrindstone(PrepareGrindstoneEvent event) {
        ItemStack first = event.getInventory().getUpperItem();
        ItemStack second = event.getInventory().getLowerItem();
        if (isSkyArmor(first) || isSkyArmor(second) || isSoulArmor(first) || isSoulArmor(second)) {
            event.setResult(null);
        }
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length < 1) {
            sender.sendMessage(Component.text("Использование: /" + label + " <игрок> [all|helmet|chestplate|leggings|boots]", NamedTextColor.RED));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            sender.sendMessage(Component.text("Игрок не найден в сети!", NamedTextColor.RED));
            return true;
        }

        String part = args.length >= 2 ? args[1].toLowerCase() : "all";
        boolean isSoul = command.getName().equalsIgnoreCase("givesoularmor");

        List<Material> materials = switch (part) {
            case "helmet" -> List.of(Material.NETHERITE_HELMET);
            case "chestplate" -> List.of(Material.NETHERITE_CHESTPLATE);
            case "leggings" -> List.of(Material.NETHERITE_LEGGINGS);
            case "boots" -> List.of(Material.NETHERITE_BOOTS);
            case "all" -> List.of(
                    Material.NETHERITE_HELMET,
                    Material.NETHERITE_CHESTPLATE,
                    Material.NETHERITE_LEGGINGS,
                    Material.NETHERITE_BOOTS
            );
            default -> null;
        };

        if (materials == null) {
            sender.sendMessage(Component.text("Неверная часть брони! Используй: all, helmet, chestplate, leggings, boots", NamedTextColor.RED));
            return true;
        }

        for (Material mat : materials) {
            ItemStack armorPiece = isSoul ? createSoulArmor(mat) : createSkyArmor(mat);
            target.getInventory().addItem(armorPiece).values()
                    .forEach(leftover -> target.getWorld().dropItemNaturally(target.getLocation(), leftover));
        }

        String setName = isSoul ? "Броню души" : "Небесную броню";
        sender.sendMessage(Component.text("Вы выдали " + setName + " игроку " + target.getName(), NamedTextColor.GREEN));
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> players = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                players.add(p.getName());
            }
            return players;
        }
        if (args.length == 2) {
            return Arrays.asList("all", "helmet", "chestplate", "leggings", "boots");
        }
        return List.of();
    }
}
