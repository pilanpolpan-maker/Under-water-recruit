package com.example.rwg;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** ตรวจชุดดำน้ำของ Create ที่ recruit สวมอยู่ (อ้างด้วย ID ไอเทม ไม่ต้องมี jar ของ Create ตอน build) */
public final class Gear {

    /** NONE = ไม่มีผล | SWIM = ว่ายน้ำแบบผู้เล่น | SEABED = เดินบนพื้นใต้น้ำ */
    public enum Tier { NONE, SWIM, SEABED }

    private static final ResourceLocation COPPER_BACKTANK = ResourceLocation.parse("create:copper_backtank");
    private static final ResourceLocation NETHERITE_BACKTANK = ResourceLocation.parse("create:netherite_backtank");
    private static final ResourceLocation COPPER_HELMET = ResourceLocation.parse("create:copper_diving_helmet");
    private static final ResourceLocation COPPER_BOOTS = ResourceLocation.parse("create:copper_diving_boots");
    private static final ResourceLocation NETHERITE_HELMET = ResourceLocation.parse("create:netherite_diving_helmet");
    private static final ResourceLocation NETHERITE_BOOTS = ResourceLocation.parse("create:netherite_diving_boots");

    private Gear() {}

    private static ResourceLocation id(ItemStack stack) {
        return stack.isEmpty() ? null : BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    /**
     * ถังอากาศ (ทองแดงหรือเนเธอไรต์) ที่อกเสมอ แล้วดูหมวก+รองเท้า:
     *  - ทองแดงทั้งคู่   -> SWIM
     *  - เนเธอไรต์ทั้งคู่ -> SEABED
     *  - อย่างอื่น       -> NONE
     */
    public static Tier tierOf(LivingEntity e) {
        ResourceLocation chest = id(e.getItemBySlot(EquipmentSlot.CHEST));
        if (!COPPER_BACKTANK.equals(chest) && !NETHERITE_BACKTANK.equals(chest)) return Tier.NONE;

        ResourceLocation head = id(e.getItemBySlot(EquipmentSlot.HEAD));
        ResourceLocation feet = id(e.getItemBySlot(EquipmentSlot.FEET));
        if (NETHERITE_HELMET.equals(head) && NETHERITE_BOOTS.equals(feet)) return Tier.SEABED;
        if (COPPER_HELMET.equals(head) && COPPER_BOOTS.equals(feet)) return Tier.SWIM;
        return Tier.NONE;
    }
}
