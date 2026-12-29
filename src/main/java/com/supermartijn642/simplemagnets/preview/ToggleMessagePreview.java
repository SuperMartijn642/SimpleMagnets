package com.supermartijn642.simplemagnets.preview;

import com.supermartijn642.papyrus.api.Message;
import com.supermartijn642.papyrus.api.screen.*;
import com.supermartijn642.papyrus.api.screen.preview.PreviewContext;
import com.supermartijn642.papyrus.api.screen.preview.PreviewPainter;
import com.supermartijn642.simplemagnets.MagnetItem;
import com.supermartijn642.simplemagnets.SMConfig;
import com.supermartijn642.simplemagnets.SimpleMagnets;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

class ToggleMessagePreview implements PreviewPainter {

    static final int PREFERRED_HEIGHT = 56;
    private static final int TOGGLE_DURATION = 2000;
    private static final Identifier HOTBAR = Identifier.withDefaultNamespace("hud/hotbar"), HOTBAR_SELECTION = Identifier.withDefaultNamespace("hud/hotbar_selection");
    private static final Message MESSAGE = SimpleMagnetsPreviews.message("simplemagnets.magnets.toggle_message");
    private static final int MESSAGE_COLOR = 0xffffff55, ON_COLOR = 0xff55ff55, OFF_COLOR = 0xffff5555;

    private final PreviewContext context;
    private final ItemStack activeMagnet = SimpleMagnetsPreviews.createStack(SimpleMagnets.simple_magnet), inactiveMagnet = SimpleMagnetsPreviews.createStack(SimpleMagnets.simple_magnet);
    private long startTime = -1;

    public ToggleMessagePreview(PreviewContext context){
        this.context = context;
        this.activeMagnet.set(MagnetItem.ACTIVE, true);
    }

    @Override
    public void draw(DrawContext graphics, Rect area){
        AnimationClock clock = graphics.getClock();
        if(this.startTime < 0)
            this.startTime = clock.getMillis();
        boolean on = clock.getMode() != AnimationMode.ON || (clock.getMillis() - this.startTime) / TOGGLE_DURATION % 2 == 0;

        TextMetrics text = graphics.getText();
        int gap = Mth.clamp(area.height() - text.lineHeight() - 24, 1, 8);
        int centerX = area.x() + area.width() / 2, y = area.y() + (area.height() - text.lineHeight() - gap - 23) / 2;
        int hotbarY = y + text.lineHeight() + gap + 1;
        graphics.pushClip(area);
        graphics.sprite(HOTBAR, centerX - 91, hotbarY, 182, 22);
        graphics.sprite(HOTBAR_SELECTION, centerX - 12, hotbarY - 1, 24, 23);
        graphics.item(on ? this.activeMagnet : this.inactiveMagnet, centerX - SimpleMagnetsPreviews.ICON_SIZE / 2, hotbarY + 3, SimpleMagnetsPreviews.ICON_SIZE);
        if(this.context.get(SMConfig.showToggleMessage)){
            Message state = on ? SimpleMagnetsPreviews.ON_TEXT : SimpleMagnetsPreviews.OFF_TEXT;
            int messageWidth = text.width(MESSAGE) + text.width(" ");
            int x = centerX - (messageWidth + text.width(state)) / 2;
            graphics.text(MESSAGE, x, y, MESSAGE_COLOR, true);
            graphics.text(state, x + messageWidth, y, on ? ON_COLOR : OFF_COLOR, true);
        }
        graphics.popClip();
    }
}
