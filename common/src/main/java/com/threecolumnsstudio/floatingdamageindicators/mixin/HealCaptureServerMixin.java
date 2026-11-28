package com.threecolumnsstudio.floatingdamageindicators.mixin;

import com.threecolumnsstudio.floatingdamageindicators.server.HealNotifier;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class HealCaptureServerMixin {

    @Unique
    private float fdi$healthBeforeHeal;

    @Inject(method = "heal(F)V", at = @At("HEAD"))
    private void fdi$recordHealthBeforeHeal(float amount, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()) {
            return;
        }
        this.fdi$healthBeforeHeal = self.getHealth();
    }

    @Inject(method = "heal(F)V", at = @At("RETURN"))
    private void fdi$notifyHeal(float amount, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()) {
            return;
        }
        float healed = self.getHealth() - this.fdi$healthBeforeHeal;
        if (healed <= 0.0f) {
            return;
        }
        HealNotifier.onEntityHeal(self, healed);
    }
}
