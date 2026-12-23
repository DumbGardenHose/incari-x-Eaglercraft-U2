package incari.port;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;

public final class ParticleInstanceSmoke {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        QuadParticleRenderState state=new QuadParticleRenderState();
        state.add(null,1,2,3,0,0,0,1,1,0.1F,0.2F,0.3F,0.4F,0xA1123456,0x1234ABCD);
        ByteBuffer data=ByteBuffer.allocate(112).order(ByteOrder.LITTLE_ENDIAN);
        state.writeInstances(null,data);
        check(data.position()==56 && state.countLayer(null)==1);
        data.flip();
        check(data.getFloat()==1 && data.getFloat()==2 && data.getFloat()==3);
        check(data.getFloat()==0 && data.getFloat()==0 && data.getFloat()==0 && data.getFloat()==1);
        check(data.getFloat()==1 && data.getFloat()==0.1F && data.getFloat()==0.2F);
        check(data.getFloat()==0.3F && data.getFloat()==0.4F);
        check((data.get()&255)==0x12 && (data.get()&255)==0x34 &&
              (data.get()&255)==0x56 && (data.get()&255)==0xA1);
        check((data.getShort()&65535)==0xABCD && (data.getShort()&65535)==0x1234);
        state.clear(); check(state.countLayer(null)==0);
        System.out.println("Particle instance layout checks passed");
    }
}
