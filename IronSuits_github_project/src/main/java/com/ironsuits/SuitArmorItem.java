package com.ironsuits;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

public class SuitArmorItem extends ArmorItem {
    public final Suit suit;

    public SuitArmorItem(Suit suit, ArmorItem.Type type) {
        super(suit, type, new Item.Properties().fireResistant());
        this.suit = suit;
    }
}
