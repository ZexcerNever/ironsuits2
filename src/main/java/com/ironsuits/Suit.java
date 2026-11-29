package com.ironsuits;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.joml.Vector3f;

public enum Suit implements ArmorMaterial {
    //          id            dur  defense[helm,chest,legs,boots] ench tough kb    flight repDmg repCd repRange specCd hudColor
    MARK3("mark3",            36, new int[]{3, 8, 6, 3}, 15, 2.0f, 0.05f, 1.0, 7f,  12,  40, 100, 0xFFFFD25A),
    MARK85("mark85",          50, new int[]{4, 9, 7, 4}, 20, 3.5f, 0.10f, 1.7, 11f,  8,  60, 120, 0xFF5FE0FF),
    WARMACHINE("warmachine",  45, new int[]{4, 9, 7, 4}, 12, 3.0f, 0.20f, 0.8, 9f,   6,  50, 160, 0xFFFF8040),
    STEALTH("stealth",        30, new int[]{3, 7, 5, 3}, 18, 1.5f, 0.00f, 1.3, 14f, 16, 100, 200, 0xFFB45AFF),
    ARCTIC("arctic",          38, new int[]{3, 8, 6, 3}, 15, 2.5f, 0.10f, 1.1, 6f,  10,  50, 140, 0xFFBFEFFF),
    INFERNO("inferno",        40, new int[]{4, 8, 6, 4}, 14, 2.5f, 0.10f, 1.2, 6f,   8,  45, 140, 0xFFFFA020);

    private static final int[] BASE_DUR = {11, 16, 15, 13};

    public final String id;
    private final int durMult;
    private final int[] defense;
    private final int ench;
    private final float toughness, knockback;
    public final double flightSpeed;
    public final float repDmg;
    public final int repCd, repRange, specCd, hud;

    Suit(String id, int durMult, int[] defense, int ench, float toughness, float knockback,
         double flightSpeed, float repDmg, int repCd, int repRange, int specCd, int hud) {
        this.id = id; this.durMult = durMult; this.defense = defense; this.ench = ench;
        this.toughness = toughness; this.knockback = knockback; this.flightSpeed = flightSpeed;
        this.repDmg = repDmg; this.repCd = repCd; this.repRange = repRange; this.specCd = specCd;
        this.hud = hud;
    }

    public DustParticleOptions dust() {
        return new DustParticleOptions(new Vector3f(((hud >> 16) & 255) / 255f,
                ((hud >> 8) & 255) / 255f, (hud & 255) / 255f), 1.3f);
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
