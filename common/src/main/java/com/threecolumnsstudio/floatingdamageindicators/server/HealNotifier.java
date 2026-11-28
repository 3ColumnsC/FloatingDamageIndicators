package com.threecolumnsstudio.floatingdamageindicators.server;

import com.threecolumnsstudio.floatingdamageindicators.DamageType;
import com.threecolumnsstudio.floatingdamageindicators.FloatingDamageIndicators;
import com.threecolumnsstudio.floatingdamageindicators.HealTargets;
import com.threecolumnsstudio.floatingdamageindicators.ModConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class HealNotifier {

    private static final double NEARBY_RADIUS = 32.0;
    private static final double NEARBY_RADIUS_SQR = NEARBY_RADIUS * NEARBY_RADIUS;

    private HealNotifier() {}

    public static void onEntityHeal(LivingEntity target, float healed) {
        ModConfig config = ModConfig.get();
        if (!config.showHealing) {
            return;
        }
        if (healed < ModConfig.sanitizeMinHeal(config.minHealAmount)) {
            return;
        }
        if (FloatingDamageIndicators.DAMAGE_PACKET_SENDER == null) {
            return;
        }
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }

        boolean targetIsPlayer = target instanceof ServerPlayer;
        HealTargets mode = config.healTargets == null ? ModConfig.DEFAULT_HEAL_TARGETS : config.healTargets;
        if (mode != HealTargets.ALL && !targetIsPlayer) {
            return;
        }

        Vec3 pos = target.position().add(0, target.getBbHeight() * 0.85, 0);

        if (mode == HealTargets.SELF) {
            FloatingDamageIndicators.DAMAGE_PACKET_SENDER.send((ServerPlayer) target, pos, healed, DamageType.HEAL, "");
            return;
        }

        for (ServerPlayer player : level.players()) {
            if (player.position().distanceToSqr(pos) <= NEARBY_RADIUS_SQR) {
                FloatingDamageIndicators.DAMAGE_PACKET_SENDER.send(player, pos, healed, DamageType.HEAL, "");
            }
        }
    }
}
