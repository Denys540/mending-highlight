package dev.mendinghighlight;

import dev.mendinghighlight.mixin.AbstractContainerScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class MendingHighlightClient implements ClientModInitializer {

    private static final int HIGHLIGHT_COLOR = 0x6600FF55; // ARGB translucent green
    private static final int MIN_PROTECTION = 5;
    private static final int MIN_UNBREAKING = 3;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof AbstractContainerScreen<?> containerScreen) {
                ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) ->
                        renderHighlights(containerScreen, graphics));
            }
        });
    }

    private static void renderHighlights(AbstractContainerScreen<?> screen, GuiGraphics graphics) {
        AbstractContainerScreenAccessor acc = (AbstractContainerScreenAccessor) screen;
        int left = acc.mendinghighlight$getLeftPos();
        int top = acc.mendinghighlight$getTopPos();

        for (Slot slot : screen.getMenu().slots) {
            if (!slot.isActive()) continue;
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) continue;

            if (isTargetArmor(stack) || containerHasTargetArmor(stack)) {
                int x = left + slot.x;
                int y = top + slot.y;
                graphics.fill(x, y, x + 16, y + 16, HIGHLIGHT_COLOR);
            }
        }
    }

    private static boolean isNetheriteArmor(ItemStack stack) {
        return stack.is(Items.NETHERITE_HELMET)
                || stack.is(Items.NETHERITE_CHESTPLATE)
                || stack.is(Items.NETHERITE_LEGGINGS)
                || stack.is(Items.NETHERITE_BOOTS);
    }

    private static boolean isTargetArmor(ItemStack stack) {
        if (!isNetheriteArmor(stack)) return false;

        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        boolean mending = false;
        int protection = 0;
        int unbreaking = 0;

        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            int level = enchantments.getLevel(enchantment);
            if (enchantment.is(Enchantments.MENDING)) {
                mending = true;
            } else if (enchantment.is(Enchantments.PROTECTION)) {
                protection = level;
            } else if (enchantment.is(Enchantments.UNBREAKING)) {
                unbreaking = level;
            }
        }

        return mending && protection >= MIN_PROTECTION && unbreaking >= MIN_UNBREAKING;
    }

    private static boolean containerHasTargetArmor(ItemStack stack) {
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null) return false;

        for (ItemStack inner : contents.nonEmptyItems()) {
            if (isTargetArmor(inner)) return true;
        }
        return false;
    }
}
