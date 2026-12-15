package com.roleplay.romantic.mixin;

import com.roleplay.romantic.RomanticStateExt;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin extends HumanoidModel<AvatarRenderState> {
    private PlayerModelMixin(ModelPart root) {
        super(root);
        throw new AssertionError();
    }

    @Inject(
            method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
            at = @At("TAIL")
    )
    private void romantic$applyPose(AvatarRenderState state, CallbackInfo ci) {
        RomanticStateExt ext = (RomanticStateExt) state;
        String pose = ext.romantic$getPose();
        if (pose == null || pose.isEmpty()) {
            return;
        }
        float t = ext.romantic$getElapsed();

        switch (pose) {
            case "HOLD_RIGHT" -> {
                this.rightArm.xRot = -0.55f;
                this.rightArm.zRot = 0.25f;
            }
            case "HOLD_LEFT" -> {
                this.leftArm.xRot = -0.55f;
                this.leftArm.zRot = -0.25f;
            }
            case "HUG", "BACK_HUG" -> {
                this.rightArm.xRot = -1.18f;
                this.rightArm.yRot = -0.42f;
                this.leftArm.xRot = -1.18f;
                this.leftArm.yRot = 0.42f;
                this.head.xRot = 0.15f;
            }
            case "PIGGYBACK_CARRIER" -> {
                this.rightArm.xRot = 0.55f;
                this.rightArm.zRot = 0.22f;
                this.leftArm.xRot = 0.55f;
                this.leftArm.zRot = -0.22f;
            }
            case "PIGGYBACK_RIDER" -> {
                this.rightArm.xRot = -0.95f;
                this.rightArm.yRot = -0.25f;
                this.leftArm.xRot = -0.95f;
                this.leftArm.yRot = 0.25f;
            }
            case "KISS" -> {
                this.head.xRot = 0.24f;
                this.head.zRot = 0.16f;
                this.rightArm.xRot = -0.65f;
                this.rightArm.yRot = -0.25f;
                this.leftArm.xRot = -0.65f;
                this.leftArm.yRot = 0.25f;
            }
            case "HEADPAT" -> {
                float wave = (float) Math.sin(t * 0.45f) * 0.18f;
                this.rightArm.xRot = -1.35f + wave;
                this.rightArm.yRot = -0.15f;
            }
            case "BLUSH_IDLE" -> {
                this.head.xRot = 0.12f;
            }
            default -> {}
        }
    }
}
