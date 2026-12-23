package incari.port;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.feature.QuadParticleFeatureRenderer;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;

/** Reusable per-group instance buffers. Unsupported particle pipelines use the vanilla path. */
public final class ClientParticleInstances implements AutoCloseable {
    public record Draw(GpuBuffer buffer,int count) {}
    private static final int STRIDE=56;
    private static ByteBuffer allocate(int size) {
        return (net.lax1dude.eaglercraft.v1_8.minecraft.EaglerHosted.isActive()
            ? ByteBuffer.allocate(size) : ByteBuffer.allocateDirect(size)).order(ByteOrder.LITTLE_ENDIAN);
    }
    private static final class Slot {
        GpuBuffer gpu;
        ByteBuffer cpu=allocate(4096);
        void capacity(int bytes) {
            if (cpu.capacity()<bytes) {
                int cap=cpu.capacity();
                while (cap<bytes) cap=Math.multiplyExact(cap,2);
                cpu=allocate(cap);
            }
            if (gpu==null || gpu.size()<bytes) {
                if (gpu!=null) gpu.close();
                gpu=RenderSystem.getDevice().createBuffer(() -> "Particle instances",
                    GpuBuffer.USAGE_VERTEX|GpuBuffer.USAGE_COPY_DST,cpu.capacity());
            }
            cpu.clear();
        }
        void close() { if (gpu!=null) gpu.close(); gpu=null; }
    }
    private final List<Slot> pool=new ArrayList<>();
    private int cursor;
    public Map<SingleQuadParticle.Layer,Draw> prepare(List<QuadParticleFeatureRenderer.Submit> submits) {
        for (var submit:submits) for (var layer:submit.particles().layers()) {
            if (layer.translucent()!=submit.translucent()) continue;
            if (layer.pipeline()!=RenderPipelines.OPAQUE_PARTICLE &&
                layer.pipeline()!=RenderPipelines.TRANSLUCENT_PARTICLE) return null;
        }
        Map<SingleQuadParticle.Layer,Integer> counts=new IdentityHashMap<>();
        for (var submit:submits) for (var layer:submit.particles().layers())
            if (layer.translucent()==submit.translucent())
                counts.merge(layer,submit.particles().countLayer(layer),Integer::sum);
        Map<SingleQuadParticle.Layer,Draw> result=new IdentityHashMap<>();
        for (var entry:counts.entrySet()) {
            int count=entry.getValue();
            if (count==0) continue;
            int bytes=Math.multiplyExact(count,STRIDE);
            if (cursor==pool.size()) pool.add(new Slot());
            Slot slot=pool.get(cursor++);
            slot.capacity(bytes);
            for (var submit:submits)
                if (submit.translucent()==entry.getKey().translucent())
                    submit.particles().writeInstances(entry.getKey(),slot.cpu);
            slot.cpu.flip();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(slot.gpu.slice(0,bytes),slot.cpu);
            result.put(entry.getKey(),new Draw(slot.gpu,count));
        }
        return result;
    }
    public void endFrame() { cursor=0; }
    @Override public void close() {
        for (Slot slot:pool) slot.close();
        pool.clear(); cursor=0;
    }
}
