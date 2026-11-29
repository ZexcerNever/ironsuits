package com.ironsuits;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public enum Suit implements ArmorMaterial {
    //        id           dur  defense[helm,chest,legs,boots] ench tough kb   flight repDmg repCd repRange specCd
    MARK3("mark3",         36, new int[]{3, 8, 6, 3}, 15, 2.0f, 0.05f, 1.0, 7f,  12, 40, 100),
    MARK85("mark85",       50, new int[]{4, 9, 7, 4}, 20, 3.5f, 0.10f, 1.7, 11f,  8, 60, 120),
    WARMACHINE("warmachine", 45, new int[]{4, 9, 7, 4}, 12, 3.0f, 0.20f, 0.8, 9f,  5, 50, 160);

    private static final int[] BASE_DUR = {11, 16, 15, 13};

    public final String id;
    private final int durMult;
    private final int[] defense;
    private final int ench;
    private final float toughness, knockback;
    public final double flightSpeed;
    public final float repDmg;
    public final int repCd, repRange, specCd;

    Suit(String id, int durMult, int[] defense, int ench, float toughness, float knockback,
         double flightSpeed, float repDmg, int repCd, int repRange, int specCd) {
        this.id = id; this.durMult = durMult; this.defense = defense; this.ench = ench;
        this.toughness = toughness; this.knockback = knockback; this.flightSpeed = flightSpeed;
        this.repDmg = repDmg; this.repCd = repCd; this.repRange = repRange; this.specCd = specCd;
    }

    @Override public int getDurabilityForType(ArmorItem.Type t) { return BASE_DUR[t.ordinal()] * durMult; }
    @Override public int getDefenseForType(ArmorItem.Type t) { return defense[t.ordinal()]; }
    @Override public int getEnchantmentValue() { return ench; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
    @Override public Ingredient getRepairIngredient() {
        return Ingredient.of(this == MARK85 ? Items.NETHERITE_INGOT : Items.IRON_INGOT);
    }
    @Override public String getName() { return IronMod.MODID + ":" + id; }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return knockback; }

    /** Возвращает костюм, если на entity надет ПОЛНЫЙ комплект одного типа. */
    public static Suit worn(LivingEntity e) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Suit found = null;
        for (EquipmentSlot slot : slots) {
            ItemStack st = e.getItemBySlot(slot);
            if (!(st.getItem() instanceof SuitArmorItem a)) return null;
            if (found == null) found = a.suit;
            else if (found != a.suit) return null;
        }
        return found;
    }
}
