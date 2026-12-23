package incari.port;

public final class SkyLayerSmoke {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        SkyLayer s=SkyLayer.parse("source=./sky1.png\nblend=alpha\nrotate=false\nweather=clear\n",
            "optifine/sky/world0/sky1.properties");
        check(s!=null && s.source().equals("minecraft:optifine/sky/world0/sky1.png"));
        check(s.blend()==SkyLayer.Blend.ALPHA && s.angle(2)==0);
        check(s.brightness(0,0,0)==1 && s.brightness(0,1,0)==0);
        check(SkyLayer.time("06:00")==0 && SkyLayer.time("18:00")==12000);
        check(SkyLayer.time("25:00")==-1);
        check(SkyLayer.resolve("../../bad.png","optifine/sky/world0")==null);
        check(SkyLayer.order("optifine/sky/world0/sky12.properties")==12);
        check(SkyLayer.parse("startFadeIn=bad","sky1.properties")==null);
        System.out.println("Sky layer parsing and weather checks passed");
    }
}
