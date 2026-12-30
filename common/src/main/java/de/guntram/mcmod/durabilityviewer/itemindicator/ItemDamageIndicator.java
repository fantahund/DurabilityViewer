package de.guntram.mcmod.durabilityviewer.itemindicator;

import de.guntram.mcmod.durabilityviewer.config.Configs;
import net.minecraft.world.item.ItemStack;

public class ItemDamageIndicator implements ItemIndicator {

    final ItemStack stack;
    boolean alwaysAssumeDamageable;

    public ItemDamageIndicator(ItemStack stack) {
        this(stack, false);
    }

    public ItemDamageIndicator(ItemStack stack, boolean alwaysDamageable) {
        this.stack = stack;
        this.alwaysAssumeDamageable = alwaysDamageable;
    }

    @Override
    public String getDisplayValue() {
        if (!(stack.isDamageableItem())) {
            return "";
        }
        return calculateDisplayValue(stack.getMaxDamage(), stack.getDamageValue());
    }

    public static String calculateDisplayValue(int max, int dam) {
        int cur = max - dam;

        int shown;
        if (cur > max * Configs.Settings.percentToShowDamage / 100) {
            shown = -dam;
        } else {
            shown = cur;
        }
        if (Configs.Settings.percentages) {
            return String.format("%.1f%%", shown * 100.0 / max);
        }
        return String.valueOf(shown);
    }

    @Override
    public int getDisplayColor() {
        int max = stack.getMaxDamage();
        int dam = stack.getDamageValue();
        return calculateDisplayColor(max, dam);
    }

    public static int calculateDisplayColor(int max, int dam) {
        if (isBelow(max, dam, Configs.Settings.criticalDurabilityPercent, Configs.DEFAULT_CRITICAL_PERCENT, 100))
            return Configs.Settings.criticalDurabilityColor;
        if (isBelow(max, dam, Configs.Settings.lowDurabilityPercent, Configs.DEFAULT_LOW_PERCENT, 200))
            return Configs.Settings.lowDurabilityColor;
        // An undamaged item always counts, so 100% means "only when fully repaired"
        if (dam == 0 || dam < damageAt(max, Configs.Settings.highDurabilityPercent))
            return Configs.Settings.highDurabilityColor;
        return Configs.Settings.normalDurabilityColor;
    }

    /** The default percentage additionally needs less than {@code points} left, a percentage chosen by the user applies as it is. */
    private static boolean isBelow(int max, int dam, int percent, int defaultPercent, int points) {
        return dam > damageAt(max, percent) && (percent != defaultPercent || dam > max - points);
    }

    /** Damage of an item that has this percentage of its durability left */
    private static long damageAt(int max, int percent) {
        return (long) max * (100 - percent) / 100;
    }

    @Override
    public boolean isEmpty() {
        return stack.isEmpty() || (stack.getMaxDamage() - stack.getDamageValue() > stack.getMaxDamage() * Configs.Settings.hideDamageOverPercent / 100);
    }

    @Override
    public boolean isItemStackDamageable() {
        return alwaysAssumeDamageable || stack.isDamageableItem();
    }

    @Override
    public ItemStack getItemStack() {
        return stack;
    }
}
