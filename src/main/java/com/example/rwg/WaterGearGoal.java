package com.example.rwg;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/**
 * recruit ที่สวมชุดดำน้ำของ Create ครบ และอยู่ในน้ำ
 *  - หายใจใต้น้ำได้ (เติมอากาศ)
 *  - SWIM  (ทองแดง): ว่ายแบบผู้เล่น ลอย/ดำตามเส้นทาง วิ่งว่าย (sprint) ให้ท่าว่ายน้ำและความเร็วแบบผู้เล่น
 *  - SEABED (เนเธอไรต์): จมลงพื้น แล้วเดินตามเส้นทางด้วยความเร็วแบบบนบก
 * goal นี้ priority -1 ล็อกแฟล็ก JUMP เพื่อบล็อก RecruitFloatGoal (priority 0 ที่ดันตัวให้ลอยขึ้นผิวน้ำ)
 * ไม่มีอุปกรณ์/ไม่อยู่ในน้ำ: canUse คืนค่าเท็จทันที ไม่มีภาระ
 */
public class WaterGearGoal extends Goal {

    private final PathfinderMob mob;
    private Gear.Tier tier = Gear.Tier.NONE;
    private int refreshTimer;
    private boolean sprintedByUs;

    public WaterGearGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.JUMP));
    }

    /** ตรวจชุดทุก 20 tick */
    private void refreshGear() {
        if (--refreshTimer > 0) return;
        refreshTimer = 20;
        Gear.Tier t = Gear.tierOf(mob);
        if (t == Gear.Tier.SWIM && !Config.swim()) t = Gear.Tier.NONE;
        if (t == Gear.Tier.SEABED && !Config.seabed()) t = Gear.Tier.NONE;
        if (t != tier) {
            tier = t;
            Tracker.set(mob, t);
        }
    }

    @Override
    public boolean canUse() {
        refreshGear();
        return tier != Gear.Tier.NONE && mob.isInWater();
    }

    @Override
    public boolean canContinueToUse() {
        refreshGear();
        return tier != Gear.Tier.NONE && mob.isInWater();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        if (sprintedByUs) {
            mob.setSprinting(false);
            sprintedByUs = false;
        }
    }

    @Override
    public void tick() {
        if (Config.breathe() && mob.isEyeInFluid(FluidTags.WATER)) {
            mob.setAirSupply(mob.getMaxAirSupply());
        }

        Path path = mob.getNavigation().getPath();
        boolean moving = path != null && !path.isDone();

        if (tier == Gear.Tier.SWIM) {
            swim(path, moving);
        } else if (tier == Gear.Tier.SEABED) {
            seabed(path, moving);
        }
    }

    private void swim(Path path, boolean moving) {
        if (!moving) {
            if (sprintedByUs && mob.isSprinting()) {
                mob.setSprinting(false);
                sprintedByUs = false;
            }
            return;
        }
        // วิ่งว่าย: ท่าว่ายน้ำ และแรงต้านน้ำน้อยลงเหมือนผู้เล่น
        if (!mob.isSprinting()) {
            mob.setSprinting(true);
            sprintedByUs = true;
        }
        // ลอยขึ้น/ดำลงตามโหนดถัดไปของเส้นทาง
        BlockPos next = path.getNextNodePos();
        double dy = (next.getY() + 0.5) - mob.getY();
        if (Math.abs(dy) > 0.4) {
            Vec3 dm = mob.getDeltaMovement();
            mob.setDeltaMovement(dm.x, dm.y + Mth.clamp(dy * 0.1, -0.03, 0.03), dm.z);
        }
    }

    private void seabed(Path path, boolean moving) {
        if (sprintedByUs && mob.isSprinting()) {
            mob.setSprinting(false);
            sprintedByUs = false;
        }
        Vec3 dm = mob.getDeltaMovement();
        double nx = dm.x;
        double ny = dm.y;
        double nz = dm.z;

        // จมลงพื้น (ยกเว้นตอนต้องก้าวขึ้นที่สูง)
        boolean needsUp = moving && path.getNextNodePos().getY() > mob.getY() + 0.6;
        if (!mob.onGround() && !needsUp) {
            ny = Math.max(ny - Config.sinkSpeed(), -0.3);
        }

        // เดินตามจุดหมายของ MoveControl ด้วยความเร็วแบบบนบก (น้ำจะหน่วงช้ากว่านี้มาก)
        MoveControl mc = mob.getMoveControl();
        if (mc.hasWanted()) {
            double dx = mc.getWantedX() - mob.getX();
            double dz = mc.getWantedZ() - mob.getZ();
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len > 0.2) {
                double v = mob.getAttributeValue(Attributes.MOVEMENT_SPEED) * mc.getSpeedModifier() * Config.walkFactor();
                v = Math.min(v, len); // ไม่พุ่งเกินจุดหมายใน tick เดียว
                nx += (dx / len * v - nx) * 0.5;
                nz += (dz / len * v - nz) * 0.5;
            }
        }
        mob.setDeltaMovement(nx, ny, nz);
    }
}
