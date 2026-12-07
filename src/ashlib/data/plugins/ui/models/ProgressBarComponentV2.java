package ashlib.data.plugins.ui.models;

import ashlib.data.plugins.misc.AshMisc;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.impl.campaign.intel.events.BaseEventIntel;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import org.lwjgl.input.Keyboard;

import java.awt.*;
import java.util.List;

//Inspired by grandeur alex design
public class ProgressBarComponentV2 implements ExtendedUIPanelPlugin {
    public static final int PROGRESS_STEPS = 1000;
    CustomPanelAPI mainPanel,componentPanel;
    LabelAPI progressLabel;
    Color barBrackets,barColor;
    boolean haveMovedToAnotherSegment = true;
    public int currentSection;
    float progress;
    public int sections;
    private final transient BaseEventIntel influencer;
    String barTextFont;
    EventProgressBarAPI progressBar;
    public float getProgress() {
        return progress;
    }
    transient SpriteAPI arrows = Global.getSettings().getSprite("ui","sortIcon");
    boolean sliderMode = false;
    int minSection;
    String barText;
    public void setProgress(float progress) {
        this.progress = progress;
        createUI();
    }
    boolean pressingMouse = false;
    public void setBarBrackets(Color barBrackets) {
        this.barBrackets = barBrackets;
    }

    public void setBarColor(Color barColor) {
        this.barColor = barColor;
    }

    public LabelAPI getProgressLabel() {
        return progressLabel;
    }


    public ProgressBarComponentV2(float width, float height, String barText,String barTextFont, Color barColor, Color barBrackets, float currProgress){
        mainPanel = Global.getSettings().createCustom(width,height,this);
        if(!AshMisc.isStringValid(barTextFont)){
            this.barTextFont = Fonts.DEFAULT_SMALL;
        }
        else{
            this.barTextFont = barTextFont;
        }
        this.barText = barText;
        influencer = new BaseEventIntel(){
            @Override
            public float getBarWidth() {
                return width-15;
            }

            @Override
            public float getBarHeight() {
                return height-4;
            }

            @Override
            public Color getBarBracketColor() {
               return barBrackets;
            }

            @Override
            public Color getBarColor() {
                Color color = barColor;
                color = Misc.interpolateColor(color, Color.black, 0.25f);
                return color;
            }
            public float getBarProgressIndicatorHeight() {
                return 10f;
            }
            public float getBarProgressIndicatorWidth() {
                return 10f;
            }
            public Color getBarProgressIndicatorLabelColor() {
                return Misc.getHighlightColor();
            }
            public Color getBarProgressIndicatorColor() {
                return getBarColor();
            }
        };
        Global.getSector().removeScript(influencer);
        Global.getSector().getListenerManager().removeListener(influencer);
        influencer.setMaxProgress(PROGRESS_STEPS);
        this.progress = currProgress;

        createUI();

    }
    public ProgressBarComponentV2(float width, float height, String barText,String barTextFont, Color barColor, Color barBrackets,int currSegment,int maxSegments,int minSegments){
        mainPanel = Global.getSettings().createCustom(width+10,height,this);
        if(!AshMisc.isStringValid(barTextFont)){
            this.barTextFont = Fonts.DEFAULT_SMALL;
        }
        else{
            this.barTextFont = barTextFont;
        }
        
        this.barText = barText;
        influencer = new BaseEventIntel(){
            @Override
            public float getBarWidth() {
                return width-15;
            }

            @Override
            public float getBarHeight() {
                return height-4;
            }

            @Override
            public Color getBarBracketColor() {
                return barBrackets;
            }

            @Override
            public Color getBarColor() {
                Color color = barColor;
                color = Misc.interpolateColor(color, Color.black, 0.25f);
                return color;
            }
            public float getBarProgressIndicatorHeight() {
                return 10f;
            }
            public float getBarProgressIndicatorWidth() {
                return 10f;
            }
            public Color getBarProgressIndicatorLabelColor() {
                return Misc.getHighlightColor();
            }
            public Color getBarProgressIndicatorColor() {
                return getBarColor();
            }
        };
        this.minSection = minSegments;
        influencer.setMaxProgress(maxSegments);
        sliderMode = true;
        this.currentSection = currSegment;
        this.sections = maxSegments;
        Global.getSector().removeScript(influencer);
        Global.getSector().getListenerManager().removeListener(influencer);
        createUI();

    }
    public CustomPanelAPI getRenderingPanel(){
        return getMainPanel();
    }
    public ProgressBarComponentV2(float width, float height, float currProgress,Color barColor){
        this(width, height, null, null, Misc.getDarkPlayerColor().brighter(), Misc.getBasePlayerColor(), currProgress);
    }

    public ProgressBarComponentV2(float width, float height,int currentSegment, int maxSegments,Color progressionColor,int minSection) {
        mainPanel = Global.getSettings().createCustom(width,height,this);
        if(!AshMisc.isStringValid(barTextFont)){
            this.barTextFont = Fonts.DEFAULT_SMALL;
        }
        else{
            this.barTextFont = barTextFont;
        }
        this.barText = barText;
        influencer = new BaseEventIntel(){
            @Override
            public float getBarWidth() {
                return width-15;
            }

            @Override
            public float getBarHeight() {
                return height-4;
            }

            @Override
            public Color getBarBracketColor() {
                return Misc.getBasePlayerColor();
            }

            @Override
            public Color getBarColor() {
                Color color = progressionColor;
                color = Misc.interpolateColor(color, Color.black, 0.25f);
                return color;
            }
            public float getBarProgressIndicatorHeight() {
                return 10f;
            }
            public float getBarProgressIndicatorWidth() {
                return 10f;
            }
            public Color getBarProgressIndicatorLabelColor() {
                return Misc.getHighlightColor();
            }
            public Color getBarProgressIndicatorColor() {
                return getBarColor();
            }
        };
        this.minSection = minSection;
        influencer.setMaxProgress(maxSegments);
        sliderMode = true;
        this.currentSection = currentSegment;
        this.sections = maxSegments;
        Global.getSector().removeScript(influencer);
        Global.getSector().getListenerManager().removeListener(influencer);
        createUI();

    }
    @Override
    public CustomPanelAPI getMainPanel() {
        return mainPanel;
    }

    @Override
    public void createUI() {

        if(sliderMode){
            influencer.setProgress(currentSection);
        }
        else{
            influencer.setProgress(Math.round(progress * PROGRESS_STEPS));
        }

        CustomPanelAPI componentPanel = Global.getSettings().createCustom(mainPanel.getPosition().getWidth(),mainPanel.getPosition().getHeight(),null);
        TooltipMakerAPI tooltip = componentPanel.createUIElement(componentPanel.getPosition().getWidth(),componentPanel.getPosition().getHeight(),false);
        progressBar = tooltip.addEventProgressBar(influencer,0f);
        tooltip.setParaFont(barTextFont);
        if(barText!=null){
            progressLabel = tooltip.createLabel(barText,Misc.getTextColor());
            influenceLabel();
            float y = progressBar.getPosition().getHeight();
            float middle = y/2;
            progressBar.addComponent((UIComponentAPI) progressLabel).inMid();
        }

        componentPanel.addUIElement(tooltip).inTL(0,0);
        mainPanel.addComponent(componentPanel).inTL(0,0);
        if(this.componentPanel!=null){
            mainPanel.removeComponent(this.componentPanel);
        }
        this.componentPanel = componentPanel;


    }

    public void setBarText(String barText) {
        this.barText = barText;
    }

    public void influenceLabel(){

    }

    @Override
    public void clearUI() {

    }

    @Override
    public void positionChanged(PositionAPI position) {

    }

    @Override
    public void renderBelow(float alphaMult) {
        if(sliderMode){
            float x =progressBar.getXCoordinateForProgress(currentSection);
            arrows.setColor(Misc.getBasePlayerColor());
            arrows.setAngle(0);
            arrows.renderAtCenter(x,progressBar.getPosition().getY()+progressBar.getPosition().getHeight()+5);
            arrows.setAngle(180);
            arrows.renderAtCenter(x,progressBar.getPosition().getY()-5);
        }

    }
    public boolean haveMovedToAnotherSegment(){
        return haveMovedToAnotherSegment;
    }

    public void setHaveMovedToAnotherSegment(boolean haveMovedToAnotherSegment) {
        this.haveMovedToAnotherSegment = haveMovedToAnotherSegment;
    }

    @Override
    public void render(float alphaMult) {

    }

    @Override
    public void advance(float amount) {

    }

    @Override
    public void processInput(List<InputEventAPI> events) {
        if (!sliderMode) return;
        for (InputEventAPI event : events) {
            if (event.isConsumed()) {
                if (event.isLMBUpEvent()) pressingMouse = false;
                continue;
            }
            boolean inside = mainPanel.getPosition().containsEvent(event);
            if (event.isLMBDownEvent()) pressingMouse = inside;
            int next = currentSection;
            if (pressingMouse && (event.isLMBDownEvent() || event.isMouseMoveEvent() || event.isLMBUpEvent())) {
                if (sections > 0) {
                    float start = progressBar.getXCoordinateForProgress(0);
                    float width = progressBar.getXCoordinateForProgress(sections) - start;
                    if (width > 0f) next = Math.round((event.getX() - start) / width * sections);
                }
                if (event.isLMBUpEvent()) pressingMouse = false;
            } else if (inside && event.isKeyDownEvent()) {
                if (event.getEventValue() == Keyboard.KEY_LEFT) next--;
                else if (event.getEventValue() == Keyboard.KEY_RIGHT) next++;
                else continue;
            } else continue;

            next = Math.max(minSection, Math.min(sections, next));
            if (next != currentSection) {
                currentSection = next;
                haveMovedToAnotherSegment = true;
                createUI();
            }
            event.consume();
        }
    }

    @Override
    public void buttonPressed(Object buttonId) {

    }
}
