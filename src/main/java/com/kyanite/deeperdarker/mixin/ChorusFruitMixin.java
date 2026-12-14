package com.kyanite.deeperdarker.mixin;

import com.kyanite.deeperdarker.world.otherside.OthersideDimension;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ChorusFruitItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(ChorusFruitItem.class)
public class ChorusFruitMixin {
    @Inject(method = "finishUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;randomTeleport(DDDZ)Z"), locals = LocalCapture.CAPTURE_FAILHARD, cancellable = true)
    private void deeperdarker$chorusFruitExplode(ItemStack itemStack, Level level, LivingEntity livingEntity, CallbackInfoReturnable<ItemStack> cir, ItemStack itemStack2, double d, double e, double f, int i, double g, double h, double j, Vec3 vec3) {
        if (livingEntity.level().dimension() == OthersideDimension.OTHERSIDE_LEVEL) {
            level.explode(null, level.damageSources().badRespawnPointExplosion(livingEntity.position()), null, vec3, 5.0f, true, Level.ExplosionInteraction.BLOCK);
            cir.setReturnValue(itemStack2);
        }
    }
}
