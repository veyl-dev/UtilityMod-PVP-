package dev.veyl.utilitymodpvp;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.ArrayList;
import java.util.List;

public final class HudRenderer {
    private HudRenderer() {}

    public static void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        ModConfig config = UtilityModClient.CONFIG;
        if (config == null || !config.enabled || client.player == null || client.level == null) return;

        List<String> lines = new ArrayList<>(10);
        if (config.showCps) lines.add("CPS  L " + UtilityModClient.getLeftCps() + "  R " + UtilityModClient.getRightCps());
        if (config.showItems) {
            int[] counts = countCombatItems(client.player.getInventory(), client.player.getOffhandItem());
            lines.add("TOT " + counts[0] + "  CR " + counts[1] + "  PE " + counts[2]);
            lines.add("GAP " + counts[3] + "  OBS " + counts[4]);
        }
        if (config.showArmor) {
            StringBuilder armor = new StringBuilder("ARM ");
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot slot : slots) {
                ItemStack stack = client.player.getItemBySlot(slot);
                if (stack.isEmpty()) armor.append("-- ");
                else if (stack.isDamageableItem()) {
                    int remaining = 100 - Math.round(stack.getDamageValue() * 100.0f / stack.getMaxDamage());
                    armor.append(remaining).append("% ");
                } else armor.append("100% ");
            }
            lines.add(armor.toString().trim());
        }
        if (config.showEffects && !client.player.getActiveEffects().isEmpty()) {
            StringBuilder effects = new StringBuilder("FX ");
            for (MobEffectInstance effect : client.player.getActiveEffects()) {
                effects.append(effect.getEffect().value().getDisplayName().getString()).append("  ");
            }
            lines.add(effects.toString().trim());
        }
        if (config.showCoordinates) lines.add("XYZ  " + client.player.getBlockX() + "  " + client.player.getBlockY() + "  " + client.player.getBlockZ());
        if (config.showFps) lines.add("FPS  " + client.getFps());
        if (config.showPing && client.getConnection() != null) {
            var info = client.getConnection().getPlayerInfo(client.player.getUUID());
            if (info != null) lines.add("PING  " + info.getLatency() + " ms");
        }
        if (config.showKeystrokes) {
            lines.add("KEYS  " + key(client.options.keyUp.isDown(), "W") + " "
                    + key(client.options.keyLeft.isDown(), "A") + " "
                    + key(client.options.keyDown.isDown(), "S") + " "
                    + key(client.options.keyRight.isDown(), "D")
                    + "   " + key(client.options.keyJump.isDown(), "J")
                    + " " + key(client.options.keySprint.isDown(), "SPR")
                    + " " + key(client.options.keyShift.isDown(), "SH"));
        }
        if (lines.isEmpty()) return;
        int x = config.x, y = config.y, lineHeight = 12, width = 0;
        for (String line : lines) width = Math.max(width, client.font.width(line));
        width += 12;
        int height = lines.size() * lineHeight + 8;
        graphics.pose().pushMatrix();
        graphics.pose().scale(config.scale, config.scale);
        graphics.fill(x, y, x + width, y + height, config.backgroundColor);
        graphics.fill(x, y, x + 2, y + height, config.accentColor);
        int textY = y + 5;
        for (String line : lines) {
            graphics.drawString(client.font, line, x + 7, textY, config.textColor, false);
            textY += lineHeight;
        }
        graphics.pose().popMatrix();
    }

    private static String key(boolean down, String label) { return down ? "[" + label + "]" : label; }

    private static int[] countCombatItems(Inventory inventory, ItemStack offhand) {
        int[] counts = new int[5];
        for (ItemStack stack : inventory.getNonEquipmentItems()) addCount(counts, stack);
        addCount(counts, offhand);
        return counts;
    }

    private static void addCount(int[] counts, ItemStack stack) {
        if (stack.is(Items.TOTEM_OF_UNDYING)) counts[0] += stack.getCount();
        else if (stack.is(Items.END_CRYSTAL)) counts[1] += stack.getCount();
        else if (stack.is(Items.ENDER_PEARL)) counts[2] += stack.getCount();
        else if (stack.is(Items.GOLDEN_APPLE)) counts[3] += stack.getCount();
        else if (stack.is(Items.OBSIDIAN)) counts[4] += stack.getCount();
    }
}
