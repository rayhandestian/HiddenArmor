package me.kteq.hiddenarmor.handler;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Equippable;
import me.kteq.hiddenarmor.HiddenArmor;
import me.kteq.hiddenarmor.util.ConfigHolder;
import me.kteq.hiddenarmor.util.ItemUtil;
import me.kteq.hiddenarmor.util.StrUtil;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ArmorPlaceholderHandler implements ConfigHolder {
    private boolean ignoreLeatherArmor;
    private boolean ignoreTurtleHelmet;

    public ArmorPlaceholderHandler(HiddenArmor plugin) {
        plugin.addConfigHolder(this);
    }

    public ItemStack buildItemPlaceholder(ItemStack itemStack) {
        if (itemStack.getType().equals(Material.AIR)) return itemStack;

        Material placeholderMaterial = getPlaceholderMaterial(itemStack);
        if (placeholderMaterial == null) return itemStack;
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) return itemStack;

        List<String> lore = new ArrayList<>();
        String durability = buildDurabilityText(itemStack);
        if (durability != null) lore.add(durability);
        itemMeta.setLore(lore);
        itemMeta.setDisplayName(buildName(itemStack));
        itemStack.setItemMeta(itemMeta);

        // Keep the real item type: anti-cheats such as GrimAC compare slot types with the server and
        // resend the whole inventory on a mismatch, which this plugin would then rewrite again, forever.
        // The button look comes from item_model; an equippable without an asset is not drawn on the body.
        itemStack.setData(DataComponentTypes.ITEM_MODEL, placeholderMaterial.getKey());
        Equippable equippable = itemStack.getData(DataComponentTypes.EQUIPPABLE);
        if (equippable != null)
            itemStack.setData(DataComponentTypes.EQUIPPABLE, equippable.toBuilder().assetId(null).build());

        return itemStack;
    }

    // COPPER_BUTTON is not in the 1.21.11 API this compiles against, so resolve it at runtime
    private static final Material COPPER_PLACEHOLDER = resolveMaterial("COPPER_BUTTON", Material.SPRUCE_BUTTON);

    private static Material resolveMaterial(String name, Material fallback) {
        Material material = Material.matchMaterial(name);
        return material != null ? material : fallback;
    }

    private Material getPlaceholderMaterial(ItemStack armor) {
        if(!ItemUtil.isArmor(armor)) return null;

        String m = armor.getType().toString();
        if(m.startsWith("NETHERITE_"))
            return Material.POLISHED_BLACKSTONE_BUTTON;
        if(m.startsWith("DIAMOND_"))
            return Material.WARPED_BUTTON;
        if(m.startsWith("GOLDEN_"))
            return Material.BIRCH_BUTTON;
        if(m.startsWith("IRON_"))
            return Material.STONE_BUTTON;
        if(m.startsWith("COPPER_"))
            return COPPER_PLACEHOLDER;
        if(m.startsWith("LEATHER_"))
            return ignoreLeatherArmor ? null : Material.ACACIA_BUTTON;
        if(m.startsWith("CHAINMAIL_"))
            return Material.JUNGLE_BUTTON;
        if(m.startsWith("TURTLE_"))
            return ignoreTurtleHelmet ? null : Material.CRIMSON_BUTTON;
        // unknown/future armor tiers still get hidden instead of leaking through
        return Material.OAK_BUTTON;
    }

    private String buildDurabilityText(ItemStack itemStack){
        int percentage = ItemUtil.getDurabilityPercentage(itemStack);
        if(percentage != -1){
            String color = "&e";
            if(percentage>=70) color = "&a";
            if(percentage<30) color = "&c";
            return StrUtil.color("&fDurability: "+ color + percentage +"%");
        }
        return null;
    }

    private String buildName(ItemStack itemStack){
        String name = itemStack.getType().toString();
        name = name.replaceAll("_", " ");
        name = StrUtil.capitalizeFully(name);

        ItemMeta itemMeta = itemStack.getItemMeta();
        if(itemMeta != null && itemMeta.hasDisplayName())
            name = itemStack.getItemMeta().getDisplayName() + StrUtil.color(" &r&8(") + name + ")";
        else
            name = StrUtil.color("&r") + name;
        return name;
    }

    @Override
    public void loadConfig(FileConfiguration config) {
        this.ignoreLeatherArmor = config.getBoolean("ignore.leather-armor");
        this.ignoreTurtleHelmet = config.getBoolean("ignore.turtle-helmet");
    }
}
