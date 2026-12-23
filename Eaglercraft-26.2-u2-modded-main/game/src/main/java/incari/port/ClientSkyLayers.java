package incari.port;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** OptiFine/MCPatcher overworld sky cubes. The texture manager owns the textures. */
public final class ClientSkyLayers implements AutoCloseable {
    private record Layer(SkyLayer settings,AbstractTexture texture) {}
    private final List<Layer> layers;
    private GpuBuffer cube;
    private final Matrix4f pose=new Matrix4f();
    private final Vector4f color=new Vector4f();
    public ClientSkyLayers(TextureManager textures) {
        List<Layer> found=new ArrayList<>();
        try {
            var resources=Minecraft.getInstance().getResourceManager();
            for (String folder:new String[]{"optifine/sky/world0","mcpatcher/sky/world0"}) {
                Map<Identifier,Resource> files=resources.listResources(folder,
                    id -> id.getNamespace().equals("minecraft") && id.getPath().endsWith(".properties"));
                List<Identifier> ordered=new ArrayList<>(files.keySet());
                ordered.removeIf(id -> id.getPath().lastIndexOf('/')!=folder.length()
                    || SkyLayer.order(id.getPath())==Integer.MAX_VALUE);
                ordered.sort(Comparator.comparingInt((Identifier id) -> SkyLayer.order(id.getPath()))
                    .thenComparing(Identifier::getPath));
                for (Identifier id:ordered) {
                    if (found.size()>=64) break;
                    try (InputStream in=files.get(id).open()) {
                        byte[] data=in.readNBytes(65537);
                        if (data.length>65536) continue;
                        SkyLayer layer=SkyLayer.parse(new String(data,StandardCharsets.UTF_8),id.getPath());
                        if (layer==null) continue;
                        Identifier source=Identifier.tryParse(layer.source());
                        if (source!=null && resources.getResource(source).isPresent())
                            found.add(new Layer(layer,textures.getTexture(source)));
                    } catch (Exception ignored) {}
                }
                if (!found.isEmpty()) break;
            }
        } catch (RuntimeException ignored) {}
        layers=List.copyOf(found);
    }
    private static void face(BufferBuilder b,Matrix4f pose,int side) {
        float u=side%3/3F,v=side/3*.5F,u1=u+1/3F,v1=v+.5F;
        b.addVertex(pose,-100,-100,-100).setUv(u,v).setColor(-1);
        b.addVertex(pose,-100,-100,100).setUv(u,v1).setColor(-1);
        b.addVertex(pose,100,-100,100).setUv(u1,v1).setColor(-1);
        b.addVertex(pose,100,-100,-100).setUv(u1,v).setColor(-1);
    }
    private GpuBuffer cube() {
        if (cube!=null) return cube;
        try (ByteBufferBuilder bytes=ByteBufferBuilder.exactlySized(24*DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize())) {
            BufferBuilder b=new BufferBuilder(bytes,PrimitiveTopology.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            float q=(float)(Math.PI/2);
            Matrix4f p=new Matrix4f();
            face(b,p.rotationX(q),4);
            face(b,p.rotationX(q).rotateX(q),1);
            face(b,p.rotationX(q).rotateX(-q),0);
            face(b,p.rotationX(q).rotateZ(q),5);
            face(b,p.rotationX(q).rotateZ((float)Math.PI),2);
            face(b,p.rotationX(q).rotateZ(3*q),3);
            try (MeshData mesh=b.buildOrThrow()) {
                cube=RenderSystem.getDevice().createBuffer(() -> "Incari sky cube",40,mesh.vertexBuffer());
            }
        }
        return cube;
    }
    public void render(RenderTarget target,float sunAngle) {
        if (layers.isEmpty()) return;
        Level level=Minecraft.getInstance().level;
        if (level==null || !level.dimension().equals(Level.OVERWORLD)) return;
        long time=ClientEnvironment.visualTime(level);
        float rain=ClientWeather.rain(level,1), thunder=ClientWeather.thunder(level,1);
        for (Layer layer:layers) {
            SkyLayer s=layer.settings();
            float alpha=s.brightness(time,rain,thunder);
            if (alpha<=.0001F) continue;
            pose.set(RenderSystem.getModelViewStack());
            float angle=s.angle(sunAngle);
            if (angle!=0) pose.rotate(angle,s.axisX(),s.axisY(),s.axisZ());
            switch (s.blend()) {
                case ALPHA, ADD, REPLACE -> color.set(1,1,1,alpha);
                case MULTIPLY -> color.set(alpha,alpha,alpha,alpha);
                default -> color.set(alpha,alpha,alpha,1);
            }
            GpuBufferSlice transform=RenderSystem.getDynamicUniforms().writeTransform(pose,color);
            var indices=RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
            try (RenderPass pass=RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "Incari sky layer",target.getColorTextureView(),Optional.empty(),
                target.getDepthTextureView(),OptionalDouble.empty())) {
                pass.setPipeline(RenderPipelines.skyLayer(s.blend().ordinal()));
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms",transform);
                pass.bindTexture("Sampler0",layer.texture().getTextureView(),layer.texture().getSampler());
                pass.setVertexBuffer(0,cube().slice());
                pass.setIndexBuffer(indices.getBuffer(36),indices.type());
                pass.drawIndexed(36,1,0,0,0);
            }
        }
    }
    @Override public void close() { if (cube!=null) { cube.close(); cube=null; } }
}
