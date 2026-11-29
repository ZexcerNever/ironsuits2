package com.ironsuits;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class SuitArmorItem extends ArmorItem {
    public final Suit suit;

    public SuitArmorItem(Suit suit, ArmorItem.Type type) {
        super(suit, type, new Item.Properties().fireResistant());
        this.suit = suit;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("tooltip.ironmod.fullset").withStyle(ChatFormatting.GRAY));
        tips.add(Component.literal("[R] ").withStyle(ChatFormatting.AQUA)
                .append(Component.translatable("ability.ironmod." + suit.id + ".r").withStyle(ChatFormatting.WHITE)));
        tips.add(Component.literal("[G] ").withStyle(ChatFormatting.GOLD)
                .append(Component.translatable("ability.ironmod." + suit.id + ".g").withStyle(ChatFormatting.WHITE)));
    }
}
