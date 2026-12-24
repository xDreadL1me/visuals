package ru.visuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.visuals.Settings;

@Mixin(ItemInHandRenderer.class)
public class HandMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void visuals$before(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand,
                                  float swing, ItemStack stack, float equip, PoseStack pose,
                                  SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.pushPose();
        if (!Settings.VIEW.on()) return;
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float s = Settings.VIEW_SCALE.value;
        pose.translate(side * Settings.VIEW_X.value, Settings.VIEW_Y.value, Settings.VIEW_Z.value);
        // масштаб вокруг самой руки, а не вокруг камеры
        pose.translate(side * 0.56f, -0.52f, -0.72f);
        pose.scale(s, s, s);
        pose.translate(side * -0.56f, 0.52f, 0.72f);
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void visuals$after(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand,
                                 float swing, ItemStack stack, float equip, PoseStack pose,
                                 SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
