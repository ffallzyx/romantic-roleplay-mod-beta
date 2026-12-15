package com.roleplay.romantic.mixin;

import com.roleplay.romantic.RomanticStateExt;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements RomanticStateExt {
    @Unique
    private String romanticPose = "";

    @Unique
    private float romanticElapsed = 0f;

    @Override
    public void romantic$setPose(String pose, float elapsed) {
        this.romanticPose = pose;
        this.romanticElapsed = elapsed;
    }

    @Override
    public String romantic$getPose() {
        return this.romanticPose;
    }

    @Override
    public float romantic$getElapsed() {
        return this.romanticElapsed;
    }
}
