package me.PirotKiller.customspawn.mixin;

import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IronGolem.class)
public class IronGolemAttributesMixin {

    @Inject(method = "createAttributes", at = @At("HEAD"), cancellable = true)
    private static void onCreateAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        // Iron Golem default: maxHealth 100, movementSpeed 0.25, knockbackResistance
        // 1.0, attackDamage 15
        // We want maxHealth 120 (20% increase)
        cir.setReturnValue(Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 15.0D));
    }
}
