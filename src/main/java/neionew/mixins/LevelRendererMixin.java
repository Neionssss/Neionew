package neionew.mixins;

import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import neionew.features.ESP;
import neionew.features.PestESP;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void var077(GraphicsResourceAllocator resourceAllocator, boolean renderOutline, CameraRenderState cameraState, com.mojang.renderpearl.api.buffers.GpuBufferSlice fogBuffer, boolean consistentDepthRequired, CallbackInfo ci) {
        PestESP.render();
        ESP.render();
    }

}