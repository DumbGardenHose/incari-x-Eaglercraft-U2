import incari.port.QuadSort;
import incari.port.ClientPerformance;
import java.util.Arrays;
import java.util.Random;

public class QuadSortSmoke {
    private static void check(float[] keys) {
        Integer[] expected=new Integer[keys.length];
        int[] actual=new int[keys.length];
        for (int i=0;i<keys.length;i++) { expected[i]=i; actual[i]=i; }
        Arrays.sort(expected,(a,b) -> Float.compare(keys[b],keys[a]));
        QuadSort.descending(keys,actual);
        for (int i=0;i<keys.length;i++) if (actual[i]!=expected[i])
            throw new AssertionError("Mismatch at "+i+" of "+keys.length);
    }
    public static void main(String[] args) {
        float[] odd={0f,-0f,Float.NaN,Float.POSITIVE_INFINITY,Float.NEGATIVE_INFINITY,
            Float.MIN_VALUE,-Float.MIN_VALUE,Float.MAX_VALUE,-Float.MAX_VALUE};
        Random r=new Random(20261001);
        for (int round=0;round<600;round++) {
            int n=round<100?round:r.nextInt(5000);
            float[] keys=new float[n];
            for (int i=0;i<n;i++) keys[i]=switch(r.nextInt(4)) {
                case 0 -> odd[r.nextInt(odd.length)];
                case 1 -> r.nextInt(8);
                case 2 -> Float.intBitsToFloat(r.nextInt());
                default -> r.nextFloat()*1000-500;
            };
            check(keys);
        }
        ClientPerformance.toggleRadix();
        try { check(new float[]{3,1,2,2,Float.NaN,-0f,0f}); }
        finally { ClientPerformance.toggleRadix(); }
        System.out.println("600 stable radix comparisons and merge fallback passed");
    }
}
