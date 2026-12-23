package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class WeatherScreen extends Screen {
    private final Screen parent;
    public WeatherScreen(Screen parent) { super(Component.literal("Weather preview")); this.parent=parent; }
    @Override protected void init() {
        int x=width/2-102,y=height/2-48;
        addRenderableWidget(new ThemeButton(x,y,204,20,ClientSettings.text("Weather: "+ClientWeather.selected()),b -> {
            ClientWeather.next(); b.setMessage(ClientSettings.text("Weather: "+ClientWeather.selected()));
        }));
        addRenderableWidget(new ThemeButton(x,y+24,204,20,ClientSettings.text("Hold time: "+(ClientEnvironment.hold()?"On":"Off")),b -> {
            ClientEnvironment.toggleHold();
            b.setMessage(ClientSettings.text("Hold time: "+(ClientEnvironment.hold()?"On":"Off")));
        }));
        addRenderableWidget(new ThemeButton(x,y+48,204,20,ClientSettings.text("Hour: "+ClientEnvironment.hour()+":00"),b -> {
            ClientEnvironment.nextHour(); b.setMessage(ClientSettings.text("Hour: "+ClientEnvironment.hour()+":00"));
        }));
        addRenderableWidget(Button.builder(Component.literal("Back"),b -> onClose()).bounds(x,y+76,204,20).build());
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,"Local weather preview",width,Math.max(12,height/2-48));
        super.extractRenderState(g,mx,my,tick);
    }
}
