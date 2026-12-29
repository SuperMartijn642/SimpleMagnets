package com.supermartijn642.simplemagnets.preview;

import com.supermartijn642.papyrus.api.ConfigValue;
import com.supermartijn642.papyrus.api.screen.DrawContext;
import com.supermartijn642.papyrus.api.screen.Rect;
import com.supermartijn642.papyrus.api.screen.ThemeColour;
import com.supermartijn642.papyrus.api.screen.preview.PreviewContext;
import com.supermartijn642.papyrus.api.value.IntRangeWithDefault;
import com.supermartijn642.simplemagnets.DemagnetizationCoilBlockEntity;
import com.supermartijn642.simplemagnets.SMConfig;
import com.supermartijn642.simplemagnets.SimpleMagnets;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

class CoilPreview extends AreaPreview {

    private static final int FILTER_LONG_SIDE = 2 * SimpleMagnetsPreviews.ICON_SIZE + 5, FILTER_SHORT_SIDE = SimpleMagnetsPreviews.ICON_SIZE + 4;
    private static final int PLAYER_CLEARANCE_X = 28, PLAYER_CLEARANCE_Y = 28;
    private static final int EXIT_PLAYER_GAP = 12;
    private static final int EXIT_TRAIL_LENGTH = 14;
    private static final int TUG_DISTANCE = 4;
    private static final int COIL_SIZE = 32, LOW_COIL_SIZE = 24;

    private final ItemStack coil;
    private final ConfigValue<Boolean> hasFilterValue;
    private final List<ItemStack> allItems = new ArrayList<>();
    private boolean hasFilter;
    private int coilSize = COIL_SIZE;

    public CoilPreview(PreviewContext context, ItemLike coil, Supplier<IntRangeWithDefault> range, ConfigValue<Boolean> hasFilter){
        super(context, SimpleMagnets.simple_magnet, range);
        this.coil = SimpleMagnetsPreviews.createStack(coil);
        this.hasFilterValue = hasFilter;
        for(Item item : SimpleMagnetsPreviews.SHOWN_ITEMS)
            this.allItems.add(SimpleMagnetsPreviews.createStack(item));
        this.items.addAll(this.allItems);
    }

    @Override
    protected int getLargestPossibleRange(){
        return SMConfig.MAX_COIL_RANGE;
    }

    @Override
    protected int getAreaSize(int range){
        return DemagnetizationCoilBlockEntity.getAreaSize(range);
    }

    @Override
    protected int getCenterIconSize(){
        return this.coilSize;
    }

    @Override
    protected void updateHorizontalSides(int width, int maxSide){
        this.coilSize = this.low ? LOW_COIL_SIZE : COIL_SIZE;
        this.smallestSideX = this.coilSize + (this.low ? 40 : 26);
        this.largestSideX = this.low ? Math.min(104, Math.max(width - 106, 80)) : Math.min(maxSide, width - 56);
    }

    @Override
    protected void updateItems(){
        boolean hasFilter = this.context.get(this.hasFilterValue);
        if(this.hasFilter == hasFilter)
            return;

        this.hasFilter = hasFilter;
        this.items.clear();
        this.filteredItems.clear();
        if(hasFilter){
            this.filteredItems.addAll(this.allItems.subList(0, 2));
            this.items.addAll(this.allItems.subList(2, this.allItems.size()));
        }else
            this.items.addAll(this.allItems);
    }

    @Override
    protected boolean isInside(int index){
        // With a filter, the last item is one the coil doesn't hold
        return super.isInside(index) || (this.hasFilter && index == 3);
    }

    @Override
    protected boolean isShown(int index, boolean animate){
        if(!this.hasFilter)
            return true;
        // Low previews only have room for one held item beside the coil
        if(this.low && index == 2)
            return false;
        return animate || this.isInside(index);
    }

    @Override
    protected boolean isFiltered(int index, int cycle){
        return index % 2 == 0;
    }

    @Override
    protected boolean isPickedUp(boolean inside, boolean filtered){
        return !inside || (this.hasFilter && !filtered);
    }

    @Override
    protected boolean isMarked(boolean inside, boolean filtered){
        return false;
    }

    @Override
    protected int getTugDistance(){
        return TUG_DISTANCE;
    }

    private float getCoilClearance(){
        return (this.coilSize + SimpleMagnetsPreviews.ICON_SIZE) / 2f;
    }

    private float getInsideReach(){
        return Math.max(this.halfAreaX, this.getCoilClearance() + SimpleMagnetsPreviews.ICON_SIZE / 2f);
    }

    @Override
    protected float getPlayerX(){
        float x = this.getInsideReach() + 16;
        if(this.hasFilter)
            x = Math.max(x, this.getExitX() + SimpleMagnetsPreviews.ICON_SIZE / 2f + EXIT_PLAYER_GAP);
        // The magnet sticks out at the right of the player
        return Math.min(x, this.halfWidth - 19);
    }

    @Override
    protected float getMagnetOffsetX(){
        return this.headSize / 2f + 2;
    }

    @Override
    protected float getMagnetOffsetY(){
        return this.headSize / 2f + 2;
    }

    private float getExitX(){
        return Math.max(this.halfAreaX, this.getCoilClearance() + SimpleMagnetsPreviews.ICON_SIZE / 2f + EXIT_TRAIL_LENGTH);
    }

    private float getStillExitX(){
        return Math.min(this.getExitX(), this.playerX - EXIT_PLAYER_GAP - SimpleMagnetsPreviews.ICON_SIZE / 2f);
    }

    @Override
    protected float getStillPickupProgress(boolean inside){
        if(!inside)
            return super.getStillPickupProgress(false);
        return Math.clamp((this.getStillExitX() - this.itemX) / (this.playerX - this.itemX), 0, 1);
    }

    @Override
    protected void positionItem(int index, boolean inside, float distanceFraction, float offsetFraction, boolean vertical){
        int side = index < 2 ? -1 : 1;
        float halfIcon = SimpleMagnetsPreviews.ICON_SIZE / 2f;
        float clearance = this.getCoilClearance();
        float edgeX = this.halfAreaX - halfIcon - 1, edgeY = this.halfAreaY - halfIcon - 1;
        if(inside && index == 3){
            // Start on the player's side, so the item doesn't cross the coil on its way
            this.itemX = Mth.lerp(distanceFraction, clearance, Math.max(clearance, this.getStillExitX() - halfIcon - EXIT_TRAIL_LENGTH));
            this.itemY = -offsetFraction * Math.max(0, edgeY) / 2;
        }else if(inside && this.low){
            float start = side < 0 ? clearance + TUG_DISTANCE : clearance, end = side < 0 ? edgeX : edgeX - TUG_DISTANCE;
            this.itemX = side * Mth.lerp(distanceFraction, start, Math.max(start, end));
            this.itemY = side * offsetFraction * Math.max(0, edgeY);
        }else if(inside){
            this.itemY = side * Mth.lerp(distanceFraction, clearance, Math.max(clearance, edgeY));
            this.itemX = side * offsetFraction * Math.max(0, edgeX - TUG_DISTANCE);
            // Keep the player's side free for items the coil doesn't hold
            if(this.hasFilter)
                this.itemX = -Math.max(TUG_DISTANCE, Math.abs(this.itemX));
        }else{
            float maxX = this.halfWidth - halfIcon - 1, maxY = Math.max(0, this.halfHeight - halfIcon - 1);
            boolean beyondPlayer = maxY < PLAYER_CLEARANCE_Y;
            float startX = beyondPlayer ? this.playerX + PLAYER_CLEARANCE_X : this.getInsideReach() + halfIcon + 2;
            float startY = beyondPlayer ? 0 : PLAYER_CLEARANCE_Y;
            this.itemX = Mth.lerp(distanceFraction, Math.min(startX, maxX), maxX);
            this.itemY = -side * Mth.lerp(offsetFraction, Math.min(startY, maxY), maxY);
        }
    }

    @Override
    protected void drawExtras(DrawContext graphics, Rect area){
        // The coil's model lies a bit below the middle of the icon
        int x = Math.round(this.centerX) - this.coilSize / 2, y = Math.round(this.centerY) - this.coilSize / 2;
        graphics.item(this.coil, x, y - this.coilSize / 16, this.coilSize);

        if(this.hasFilter){
            int width = this.low ? FILTER_LONG_SIDE : FILTER_SHORT_SIDE, height = this.low ? FILTER_SHORT_SIDE : FILTER_LONG_SIDE;
            int filterX = area.x(), filterY = area.y();
            graphics.fill(filterX, filterY, width, height, ThemeColour.CARD.argb());
            graphics.outline(filterX, filterY, width, height, SimpleMagnetsPreviews.translucent(ThemeColour.TEXT_MUTED, 0x80));
            int itemX = filterX + 2, itemY = filterY + 2;
            graphics.item(this.filteredItems.get(0), itemX, itemY, SimpleMagnetsPreviews.ICON_SIZE);
            graphics.item(this.filteredItems.get(1), this.low ? itemX + SimpleMagnetsPreviews.ICON_SIZE + 1 : itemX, this.low ? itemY : itemY + SimpleMagnetsPreviews.ICON_SIZE + 1, SimpleMagnetsPreviews.ICON_SIZE);
        }
    }
}
