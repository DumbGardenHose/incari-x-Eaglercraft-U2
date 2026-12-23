package incari.port;

import java.util.Arrays;

/** Stable descending float-key sort for translucent quads. Adapted from Incari QuadSort (GPL-3.0). */
public final class QuadSort {
    private QuadSort() {}
    public static void descending(float[] keys,int[] indices) {
        int n=indices.length;
        if (n<2) return;
        if (!ClientPerformance.radix()) {
            it.unimi.dsi.fastutil.ints.IntArrays.mergeSort(indices,(a,b) -> Float.compare(keys[b],keys[a]));
            return;
        }
        int[] order=new int[n];
        for (int i=0;i<n;i++) {
            int bits=Float.floatToIntBits(keys[indices[i]]);
            order[i]=~(bits ^ ((bits>>31)|0x80000000));
        }
        if (n<32) {
            for (int i=1;i<n;i++) {
                int key=order[i], index=indices[i], j=i-1;
                while (j>=0 && Integer.compareUnsigned(order[j],key)>0) {
                    order[j+1]=order[j]; indices[j+1]=indices[j]; j--;
                }
                order[j+1]=key; indices[j+1]=index;
            }
            return;
        }
        int[] otherKeys=new int[n], otherIndices=new int[n], counts=new int[256];
        int[] in=order, ix=indices, out=otherKeys, ox=otherIndices;
        for (int shift=0;shift<32;shift+=8) {
            Arrays.fill(counts,0);
            for (int i=0;i<n;i++) counts[(in[i]>>>shift)&255]++;
            if (counts[(in[0]>>>shift)&255]==n) continue;
            int sum=0;
            for (int b=0;b<256;b++) { int count=counts[b]; counts[b]=sum; sum+=count; }
            for (int i=0;i<n;i++) {
                int slot=counts[(in[i]>>>shift)&255]++;
                out[slot]=in[i]; ox[slot]=ix[i];
            }
            int[] swap=in; in=out; out=swap;
            swap=ix; ix=ox; ox=swap;
        }
        if (ix!=indices) System.arraycopy(ix,0,indices,0,n);
    }
}
