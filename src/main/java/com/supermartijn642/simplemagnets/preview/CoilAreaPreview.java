package com.supermartijn642.simplemagnets.preview;

import com.supermartijn642.papyrus.api.screen.DrawContext;
import com.supermartijn642.papyrus.api.screen.Rect;
import com.supermartijn642.papyrus.api.screen.ThemeColour;
import com.supermartijn642.papyrus.api.screen.preview.PreviewContext;
import com.supermartijn642.papyrus.api.screen.preview.TimedPainter;
import com.supermartijn642.simplemagnets.DemagnetizationCoilBlockEntity;
import com.supermartijn642.simplemagnets.SMConfig;
import com.supermartijn642.simplemagnets.SimpleMagnets;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

class CoilAreaPreview implements TimedPainter {

    private static final int CROSSHAIR_ARRIVED = 800, CROSSHAIR_LEAVE = 2800, CROSSHAIR_LEFT = 3600;
    static final int CYCLE_DURATION = 4400;
    static final int STILL_MOMENT = (CROSSHAIR_ARRIVED + CROSSHAIR_LEAVE) / 2;
    private static final Identifier CROSSHAIR = Identifier.withDefaultNamespace("hud/crosshair");
    private static final int CROSSHAIR_SIZE = 15;
    private static final int MAX_COIL_SIZE = 32;
    private static final int AREA_SIZE = DemagnetizationCoilBlockEntity.getAreaSize(2);
    // Seen from the same angle as an icon of 16 pixels, in which a block is 10 pixels
    private static final float HALF_WIDTH = AREA_SIZE * 7.07f, HALF_DEPTH = AREA_SIZE * 3.54f, HALF_HEIGHT = AREA_SIZE * 4.33f;

    private final PreviewContext context;
    private final ItemStack coil = SimpleMagnetsPreviews.createStack(SimpleMagnets.basic_demagnetization_coil);

    public CoilAreaPreview(PreviewContext context){
        this.context = context;
    }

    @Override
    public void draw(DrawContext graphics, Rect area, long time){
        if(area.width() <= 0 || area.height() <= 0)
            return;

        float maxScale = (area.height() - 4) / (2 * (HALF_DEPTH + HALF_HEIGHT));
        int coilSize = Mth.clamp((int)(maxScale * SimpleMagnetsPreviews.ICON_SIZE), SimpleMagnetsPreviews.ICON_SIZE, MAX_COIL_SIZE);
        float scale = Math.min((float)coilSize / SimpleMagnetsPreviews.ICON_SIZE, maxScale);

        float distanceFraction = getCrosshairDistanceFraction((int)time);
        float crosshairX = -distanceFraction * Math.max(0, Math.min(60, area.width() / 2f - 10));
        float crosshairY = distanceFraction * Math.max(0, Math.min(16, area.height() / 2f - 10));
        boolean lookingAtCoil = Math.abs(crosshairX) < coilSize / 2f && Math.abs(crosshairY) < coilSize / 2f;
        boolean showArea = lookingAtCoil && this.context.get(SMConfig.showDemagnetizationArea);

        int centerX = area.x() + area.width() / 2, centerY = area.y() + area.height() / 2;
        graphics.pushClip(area);
        if(showArea)
            drawAreaBack(graphics, centerX, centerY, HALF_WIDTH * scale, HALF_DEPTH * scale, HALF_HEIGHT * scale);
        graphics.item(this.coil, centerX - coilSize / 2, centerY - coilSize / 2, coilSize);
        if(showArea)
            drawAreaFront(graphics, centerX, centerY, HALF_WIDTH * scale, HALF_DEPTH * scale, HALF_HEIGHT * scale);
        graphics.pushTransform();
        graphics.translate(centerX + crosshairX - CROSSHAIR_SIZE / 2f, centerY + crosshairY - CROSSHAIR_SIZE / 2f);
        graphics.sprite(CROSSHAIR, 0, 0, CROSSHAIR_SIZE, CROSSHAIR_SIZE);
        graphics.popTransform();
        graphics.popClip();
    }

    private static float getCrosshairDistanceFraction(int moment){
        float progress = moment < CROSSHAIR_ARRIVED ? 1 - (float)moment / CROSSHAIR_ARRIVED : Mth.clamp((float)(moment - CROSSHAIR_LEAVE) / (CROSSHAIR_LEFT - CROSSHAIR_LEAVE), 0, 1);
        return progress * progress * (3 - 2 * progress);
    }

    private static void drawAreaBack(DrawContext graphics, int x, int y, float halfWidth, float halfDepth, float halfHeight){
        int fillColor = SimpleMagnetsPreviews.translucent(ThemeColour.ACCENT, 0x40);
        int columns = Math.round(halfWidth);
        for(int column = -columns; column < columns; column++){
            float halfColumn = halfHeight + halfDepth * (1 - Math.abs(column + 0.5f) / columns);
            int top = Math.round(y - halfColumn);
            graphics.fill(x + column, top, 1, Math.round(y + halfColumn) - top, fillColor);
        }
        float bottom = y + halfHeight;
        drawEdge(graphics, x - halfWidth, bottom, x, bottom - halfDepth);
        drawEdge(graphics, x, bottom - halfDepth, x + halfWidth, bottom);
        drawEdge(graphics, x, bottom - halfDepth, x, y - halfHeight - halfDepth);
    }

    private static void drawAreaFront(DrawContext graphics, int x, int y, float halfWidth, float halfDepth, float halfHeight){
        float top = y - halfHeight, bottom = y + halfHeight;
        drawEdge(graphics, x - halfWidth, top, x, top - halfDepth);
        drawEdge(graphics, x, top - halfDepth, x + halfWidth, top);
        drawEdge(graphics, x + halfWidth, top, x, top + halfDepth);
        drawEdge(graphics, x, top + halfDepth, x - halfWidth, top);
        drawEdge(graphics, x + halfWidth, bottom, x, bottom + halfDepth);
        drawEdge(graphics, x, bottom + halfDepth, x - halfWidth, bottom);
        drawEdge(graphics, x - halfWidth, top, x - halfWidth, bottom);
        drawEdge(graphics, x, top + halfDepth, x, bottom + halfDepth);
        drawEdge(graphics, x + halfWidth, top, x + halfWidth, bottom);
    }

    private static void drawEdge(DrawContext graphics, float x1, float y1, float x2, float y2){
        graphics.line(x1, y1, x2, y2, 1, ThemeColour.ACCENT.argb());
    }
}
