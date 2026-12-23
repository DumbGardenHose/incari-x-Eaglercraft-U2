package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import org.jspecify.annotations.Nullable;

/** Allocation metadata for one uploaded section mesh. Access while holding the dispatcher's copy lock. */
public final class TerrainDrawCache {
    public record Layer(GpuBuffer vertexBuffer,@Nullable GpuBuffer indexBuffer,@Nullable IndexType indexType,
                        int firstIndex,int indexCount,int baseVertex,int groupHash) {}
    private final Layer[] layers=new Layer[ChunkSectionLayer.values().length];
    private TerrainDrawCache() {}
    public static TerrainDrawCache build(SectionMesh mesh,SectionRenderDispatcher dispatcher) {
        TerrainDrawCache cache=new TerrainDrawCache();
        for (ChunkSectionLayer layer:ChunkSectionLayer.values()) {
            SectionMesh.SectionDraw draw=mesh.getSectionDraw(layer);
            if (draw==null) continue;
            SectionRenderDispatcher.RenderSectionBufferSlice slice=dispatcher.getRenderSectionSlice(mesh,layer);
            if (slice==null || (draw.hasCustomIndexBuffer() && slice.indexBuffer()==null)) continue;
            GpuBuffer vertex=slice.vertexBuffer(), index=draw.hasCustomIndexBuffer()?slice.indexBuffer():null;
            IndexType type=draw.hasCustomIndexBuffer()?draw.indexType():null;
            int hash=173;
            if (layer!=ChunkSectionLayer.TRANSLUCENT) {
                hash=31*hash+vertex.hashCode();
                if (index!=null) { hash=31*hash+index.hashCode(); hash=31*hash+type.hashCode(); }
            }
            int first=type==null?0:(int)(slice.indexBufferOffset()/type.bytes);
            int base=(int)(slice.vertexBufferOffset()/layer.pipeline().getVertexFormatBinding(0).getVertexSize());
            cache.layers[layer.ordinal()]=new Layer(vertex,index,type,first,draw.indexCount(),base,hash);
        }
        return cache;
    }
    public @Nullable Layer layer(ChunkSectionLayer layer) { return layers[layer.ordinal()]; }
}
