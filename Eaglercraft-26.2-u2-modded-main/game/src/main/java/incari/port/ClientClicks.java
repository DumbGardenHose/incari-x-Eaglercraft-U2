package incari.port;

/** Counts physical mouse presses in a rolling one-second window. */
public final class ClientClicks {
    private static final int CAPACITY=64;
    private static final long[][] times=new long[2][CAPACITY];
    private static final int[] head=new int[2], size=new int[2];
    private ClientClicks() {}
    public static void record(int button) {
        if (button<0 || button>1 || !ClientSettings.on(ClientSettings.Toggle.CPS)) return;
        long now=net.minecraft.util.Util.getMillis();
        expire(button,now);
        if (size[button]==CAPACITY) { head[button]=(head[button]+1)%CAPACITY; size[button]--; }
        times[button][(head[button]+size[button])%CAPACITY]=now;
        size[button]++;
    }
    private static void expire(int button,long now) {
        while (size[button]>0 && now-times[button][head[button]]>=1000) {
            head[button]=(head[button]+1)%CAPACITY; size[button]--;
        }
    }
    public static int count(int button,long now) { expire(button,now); return size[button]; }
}
