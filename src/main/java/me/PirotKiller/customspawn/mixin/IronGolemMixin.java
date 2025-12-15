package me.PirotKiller.customspawn.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.util.List;

@Mixin(IronGolem.class)
public abstract class IronGolemMixin extends LivingEntity {

    private static final Logger LOGGER = LogUtils.getLogger();

    static {
        LOGGER.info("IronGolemMixin loaded!");
    }

    protected IronGolemMixin(EntityType<? extends LivingEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Inject(method = "doHurtTarget", at = @At("RETURN"))
    private void onDoHurtTarget(Entity pEntity, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            LOGGER.info("Iron Golem attacked successfully! Checking for AoE targets...");
            // Attack was successful, perform AoE
            double radius = 3.0;
            List<LivingEntity> nearbyEntities = this.level().getEntitiesOfClass(LivingEntity.class,
                    this.getBoundingBox().inflate(radius));
            LOGGER.info("Found {} nearby entities.", nearbyEntities.size());

            for (LivingEntity nearby : nearbyEntities) {
                if (nearby != this && nearby != pEntity && nearby instanceof Enemy) {
                    LOGGER.info("AoE hitting: {}", nearby.getName().getString());
                    // Apply damage
                    // Use the same damage source as the main attack?
                    // Iron Golem attack damage is an attribute.
                    float damage = (float) this
                            .getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
                    nearby.hurt(this.damageSources().mobAttack(this), damage);
                    // Optional: Apply knockback
                    nearby.knockback(0.5, this.getX() - nearby.getX(), this.getZ() - nearby.getZ());
                }
            }
        }
    }
}
