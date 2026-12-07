    package ashlib.data.plugins.ui.models.resizable.map;

    import ashlib.data.plugins.ui.models.resizable.ResizableComponent;
    import com.fs.starfarer.api.Global;
    import com.fs.starfarer.api.campaign.CampaignTerrainAPI;
    import com.fs.starfarer.api.graphics.SpriteAPI;
    import com.fs.starfarer.api.ui.PositionAPI;
    import org.lwjgl.opengl.GL11;
    import org.lwjgl.util.vector.Vector2f;

    import java.awt.*;

    public class TerrainRenderV2 extends MapEntityComponent {
        private Color color = new Color(129, 122, 99, 255); // default, can be set from ring.getColor()
        private  final MapZoomableComponent zoom;
        private final SpriteAPI mapIcon;
        public TerrainRenderV2(CampaignTerrainAPI ring,MapZoomableComponent zoom) {
            super(ring);
            this.zoom = zoom;
            String icon = ring.getPlugin().hasMapIcon() ? ring.getPlugin().getIconSpriteName() : null;
            mapIcon = icon == null || icon.isEmpty() ? null : Global.getSettings().getSprite(icon);
            this.componentPanel = Global.getSettings().createCustom(1, 1, this);

        }

        public void setColor(Color c) { if (c != null) color = c; }

        @Override
        public void render(float alphaMult) {
            // panel geometry
            PositionAPI pos   = zoom.getPluginPanel().getPosition();
            float pTLX = pos.getX(), pTLY = pos.getY(), pW = pos.getWidth(), pH = pos.getHeight()+10;
            float screenH = Global.getSettings().getScreenHeight();
            float pBLX = pTLX, pBLY = screenH - (pTLY + pH);
            CampaignTerrainAPI terrain = (CampaignTerrainAPI) getToken();
            // terrain world center
            float wx = terrain.getLocation().x;
            float wy = terrain.getLocation().y;

            // world -> panel-local TL
            Vector2f ui = zoom.calculateUICords(wx, wy);
            // panel-local TL -> screen BL
            float sx = pBLX + ui.x;
            float sy = pBLY + (pH - ui.y);

            // pixels-per-world
            float factor = Math.max(1e-6f, zoom.getData().scale);

            // clip to panel (optional)

            // ---- place the tiled terrain so its world center appears at (sx, sy) ----
            GL11.glPushMatrix();
            // renderOnMap multiplies *factor* into all vertices; cancel the world origin
            // and align entity center to (sx, sy):
            GL11.glTranslatef(componentPanel.getPosition().getCenterX(), componentPanel.getPosition().getCenterY(), 0f);
            // draw whole terrain in UI
            terrain.getPlugin().renderOnMap(factor, alphaMult);
            if (mapIcon != null) {
                mapIcon.setAlphaMult(alphaMult);
                float size = Math.max(8f, Math.min(20f, terrain.getRadius() * 1.5f * factor));
                float scale = size / Math.max(1f, Math.max(mapIcon.getWidth(), mapIcon.getHeight()));
                GL11.glTranslatef(wx * factor, wy * factor, 0f);
                GL11.glScalef(scale, scale, 1f);
                mapIcon.renderAtCenter(0f, 0f);
            }

            GL11.glPopMatrix();
        }

    }
