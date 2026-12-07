package com.pregnancymod.entity;

import java.util.EnumSet;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

public class FollowPlayerGoal extends Goal {
    private static final double START_DIST_SQ = 3.0D * 3.0D;
    private static final double STOP_DIST_SQ = 2.0D * 2.0D;
    private static final double TELEPORT_DIST_SQ = 24.0D * 24.0D;

    private final ChildEntity child;
    private final double speed;
    private Player target;
    private int recalcDelay;

    public FollowPlayerGoal(ChildEntity child, double speed) {
        this.child = child;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!child.isFollowing()) {
            return false;
        }
        Player player = child.getFollowTarget();
        if (player == null || player.isSpectator() || !player.isAlive()) {
            return false;
        }
        if (child.distanceToSqr(player) < START_DIST_SQ) {
            return false;
        }
        this.target = player;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return child.isFollowing()
                && target != null
                && target.isAlive()
                && !target.isSpectator()
                && target.level() == child.level()
                && child.distanceToSqr(target) > STOP_DIST_SQ;
    }

    @Override
    public void start() {
        this.recalcDelay = 0;
    }

    @Override
    public void stop() {
        this.target = null;
        child.getNavigation().stop();
    }

    @Override
    public void tick() {
        child.getLookControl().setLookAt(target, 10.0F, (float) child.getMaxHeadXRot());
        if (--this.recalcDelay <= 0) {
            this.recalcDelay = this.adjustedTickDelay(10);
            if (child.distanceToSqr(target) >= TELEPORT_DIST_SQ) {
                child.moveTo(target.getX(), target.getY(), target.getZ(), child.getYRot(), child.getXRot());
                child.getNavigation().stop();
            } else {
                child.getNavigation().moveTo(target, this.speed);
            }
        }
    }
}
