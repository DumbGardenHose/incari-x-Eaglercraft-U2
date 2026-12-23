package incari.port;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Details and related controls for a module. */
public final class ModuleDetailScreen extends Screen {
    private final Screen parent;
    private final ClientSettings.Toggle toggle;
    public ModuleDetailScreen(Screen parent,ClientSettings.Toggle toggle) {
        super(Component.literal(toggle.label)); this.parent=parent; this.toggle=toggle;
    }
    private void button(String label,int y,net.minecraft.client.gui.components.Button.OnPress action) {
        addRenderableWidget(new ThemeButton(width/2-102,y,204,20,ClientSettings.text(label),action));
    }
    @Override protected void init() {
        int y=Math.max(52,height/2-36);
        button(toggle.label+": "+(ClientSettings.on(toggle)?"On":"Off"),y,b -> {
            ClientSettings.toggle(toggle);
            b.setMessage(ClientSettings.text(toggle.label+": "+(ClientSettings.on(toggle)?"On":"Off")));
        }); y+=24;
        button("Related settings...",y,b -> {
            Screen next=switch(toggle) {
                case BLOCK_OUTLINE,SKY_TINT,HIDE_PARTICLES,CONTAINER_PREVIEW -> new VisualDetailsScreen(this);
                case MOVE_SIDEBAR -> new ScoreboardScreen(this);
                case ZOOM -> new ZoomScreen(this);
                case MOTION_BLUR -> new MotionBlurScreen(this);
                case MINIMAP -> new MinimapScreen(this);
                case WEATHER -> new WeatherScreen(this);
                case GLINT_COLOR -> new GlintScreen(this);
                case FREELOOK -> new FreelookScreen(this);
                case CROSSHAIR -> new ClientHudScreen(this,2);
                case FPS,COORDINATES,DIRECTION,CLOCK,EFFECTS,KEYS,ARMOR,SATURATION,CPS -> new HudEditorScreen(this);
                case CLEAR_CHAT -> new ChatToolsScreen(this);
                default -> new ClientHudScreen(this,2);
            };
            minecraft.gui.setScreen(next);
        }); y+=24;
        button("Back",y,b -> onClose());
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float tick) {
        ClientTheme.header(g,font,toggle.label,width,18);
        super.extractRenderState(g,mx,my,tick);
    }
}
