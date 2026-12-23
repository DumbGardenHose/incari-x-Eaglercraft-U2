package incari.port;

import java.util.Optional;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

/** Temporal world-frame blending. The hand and GUI are rendered after this pass. */
public final class ClientMotionBlur implements AutoCloseable {
    private TextureTarget history;
    private Level level;
    private Vec3 position;
    private float yaw,pitch;
    private long lastTime;
    private final Vector4f tint=new Vector4f(1,1,1,0);
    public void render(RenderTarget target,CameraRenderState camera,Level world) {
        if (!ClientSettings.on(ClientSettings.Toggle.MOTION_BLUR) || world==null || !camera.initialized) {
            close(); return;
        }
        long now=System.currentTimeMillis();
        if (history==null || history.width!=target.width || history.height!=target.height ||
            level!=world || lastTime==0 || now-lastTime>200) {
            close();
            history=new TextureTarget("Incari motion history",target.width,target.height,false,
                target.getColorTexture().getFormat());
            level=world;
        } else {
            double distance=camera.pos.distanceTo(position);
            float turn=Math.abs(Mth.wrapDegrees(camera.yRot-yaw))+Math.abs(camera.xRot-pitch);
            long elapsed=Math.max(1,now-lastTime);
            if (distance<4 && turn<80) {
                float movement=(float)(turn+distance*2);
                float base=MotionBlurScreen.strength()/100F * Math.min(1,movement/4F);
                float alpha=(float)Math.pow(base,Math.min(6,elapsed/16.67));
                if (alpha>.005F) {
                    tint.set(1,1,1,alpha);
                    var transform=RenderSystem.getDynamicUniforms()
                        .writeTransform(RenderSystem.getModelViewMatrixCopy(),tint);
                    try (var pass=RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "Incari motion blur",target.getColorTextureView(),Optional.empty())) {
                        pass.setPipeline(RenderPipelines.INCARI_MOTION_BLUR);
                        RenderSystem.bindDefaultUniforms(pass);
                        pass.setUniform("DynamicTransforms",transform);
                        pass.bindTexture("InSampler",history.getColorTextureView(),
                            RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                        pass.draw(3,1,0,0);
                    }
                }
            }
        }
        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(target.getColorTexture(),
            history.getColorTexture(),0,0,0,0,0,target.width,target.height);
        position=camera.pos; yaw=camera.yRot; pitch=camera.xRot; lastTime=now;
    }
    @Override public void close() {
        if (history!=null) { history.destroyBuffers(); history=null; }
        level=null; position=null; lastTime=0;
    }
}
