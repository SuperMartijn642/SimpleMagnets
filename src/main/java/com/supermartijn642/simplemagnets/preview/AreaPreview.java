package com.supermartijn642.simplemagnets.preview;

import com.supermartijn642.papyrus.api.Message;
import com.supermartijn642.papyrus.api.screen.*;
import com.supermartijn642.papyrus.api.screen.preview.PreviewContext;
import com.supermartijn642.papyrus.api.screen.preview.PreviewPainter;
import com.supermartijn642.papyrus.api.value.IntRangeWithDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

abstract class AreaPreview implements PreviewPainter {

    private static final long SEED = 52;
    private static final ResourceLocation PLAYER_SKIN = ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png");
    private static final int ITEM_COUNT = 4;
    private static final int CYCLE_DURATION = 4800;
    private static final int RESIZE_DURATION = 300;
    private static final int LANDED = 300, PICKUP = 2000, TUGGED = 2600, PICKED_UP = 2700, FADE = 4000, FADED = 4400;
    private static final int MAX_HEAD_SIZE = 16;
    private static final int MIN_SQUARE_SIDE = 70;

    protected final PreviewContext context;
    private final ItemStack magnet;
    private final Supplier<IntRangeWithDefault> rangeValue;
    private final int largestPossibleSize;
    private final float smallestPossibleRoot, largestPossibleRoot;

    private IntRangeWithDefault ranges;
    private final AnimatedValue smallestAreaSize = new AnimatedValue(0, RESIZE_DURATION, false);
    private final AnimatedValue defaultAreaSize = new AnimatedValue(0, RESIZE_DURATION, false);
    private final AnimatedValue largestAreaSize = new AnimatedValue(0, RESIZE_DURATION, false);

    private final Random random = new Random(SEED);
    private final float[] itemDistanceFractions = new float[ITEM_COUNT], itemOffsetFractions = new float[ITEM_COUNT];
    private final boolean[] itemVertical = new boolean[ITEM_COUNT];
    private final int[] itemIndices = new int[ITEM_COUNT];
    private final int[] itemCycles = new int[ITEM_COUNT];
    private long startTime = -1;
    protected final List<ItemStack> items = new ArrayList<>();
    protected final List<ItemStack> filteredItems = new ArrayList<>();

    protected float centerX, centerY;
    protected float halfWidth, halfHeight;
    protected boolean low;
    protected int headSize;
    protected float smallestSideX, smallestSideY, largestSideX, largestSideY;
    protected float halfAreaX, halfAreaY;
    protected float playerX;
    protected float itemX, itemY;

    public AreaPreview(PreviewContext context, ItemLike magnet, Supplier<IntRangeWithDefault> range){
        this.context = context;
        this.magnet = new ItemStack(magnet);
        this.rangeValue = range;
        this.largestPossibleSize = this.getAreaSize(this.getLargestPossibleRange());
        this.smallestPossibleRoot = Mth.sqrt(this.getAreaSize(1));
        this.largestPossibleRoot = Mth.sqrt(this.largestPossibleSize);
        Arrays.fill(this.itemCycles, -1);
    }

    protected abstract int getLargestPossibleRange();

    protected abstract int getAreaSize(int range);

    protected abstract void updateItems();

    protected abstract boolean isFiltered(int index, int cycle);

    protected abstract boolean isPickedUp(boolean inside, boolean filtered);

    protected abstract boolean isMarked(boolean inside, boolean filtered);

    protected abstract void updateHorizontalSides(int width, int maxSide);

    protected abstract int getTugDistance();

    protected abstract float getPlayerX();

    protected abstract float getMagnetOffsetX();

    protected abstract float getMagnetOffsetY();

    protected abstract void positionItem(int index, boolean inside, float distanceFraction, float offsetFraction, boolean vertical);

    protected abstract void drawExtras(DrawContext graphics, Rect area);

    protected int getCenterIconSize(){
        return SimpleMagnetsPreviews.ICON_SIZE;
    }

    protected boolean isInside(int index){
        return index % 2 == 0;
    }

    protected boolean isShown(int index, boolean animate){
        return true;
    }

    protected Message getCaption(){
        IntRangeWithDefault ranges = this.rangeValue.get();
        int smallest = this.getAreaSize(ranges.min()), largest = this.getAreaSize(ranges.max());
        if(smallest == largest)
            return SimpleMagnetsPreviews.message("simplemagnets.config_preview.size", largest);
        return SimpleMagnetsPreviews.message("simplemagnets.config_preview.sizes", smallest, this.getAreaSize(ranges.defaultValue()), largest);
    }

    protected float getStillPickupProgress(boolean inside){
        float clearance = MAX_HEAD_SIZE / 2f + 2 + SimpleMagnetsPreviews.ICON_SIZE;
        return Mth.clamp(1 - clearance / Math.max(Math.abs(this.playerX - this.itemX), Math.abs(this.itemY)), 0, 0.25f);
    }

    @Override
    public void draw(DrawContext graphics, Rect area){
        AnimationClock clock = graphics.getClock();
        this.updateSizes(clock);
        this.updateItems();
        if(area.width() <= 0 || area.height() <= 0)
            return;
        this.updateSpace(area);

        float progress = this.getSideProgress(this.defaultAreaSize, clock);
        this.halfAreaX = Mth.lerp(progress, this.smallestSideX, this.largestSideX) / 2;
        this.halfAreaY = Mth.lerp(progress, this.smallestSideY, this.largestSideY) / 2;
        this.playerX = this.getPlayerX();

        graphics.pushClip(area);
        this.drawGrid(graphics, area, this.halfAreaX * 2 / this.defaultAreaSize.get(clock), this.halfAreaY * 2 / this.defaultAreaSize.get(clock));
        int limitColor = SimpleMagnetsPreviews.translucent(ThemeColour.TEXT_MUTED, 0x80);
        this.drawArea(graphics, this.smallestAreaSize, clock, 0, limitColor);
        this.drawArea(graphics, this.largestAreaSize, clock, 0, limitColor);
        this.drawArea(graphics, this.defaultAreaSize, clock, SimpleMagnetsPreviews.translucent(ThemeColour.ACCENT, 0x40), ThemeColour.ACCENT.argb());
        this.drawItems(graphics, clock);
        this.drawExtras(graphics, area);
        this.drawPlayer(graphics);
        graphics.popClip();
    }

    private void updateSizes(AnimationClock clock){
        IntRangeWithDefault ranges = this.rangeValue.get();
        if(ranges.equals(this.ranges))
            return;

        this.updateSize(this.smallestAreaSize, this.getAreaSize(ranges.min()), clock);
        this.updateSize(this.defaultAreaSize, this.getAreaSize(ranges.defaultValue()), clock);
        this.updateSize(this.largestAreaSize, this.getAreaSize(ranges.max()), clock);
        this.ranges = ranges;
    }

    private void updateSize(AnimatedValue size, int newSize, AnimationClock clock){
        if(this.ranges == null)
            size.jump(newSize);
        else
            size.set(newSize, clock);
    }

    private void updateSpace(Rect area){
        this.centerX = area.x() + area.width() / 2f;
        this.centerY = area.y() + area.height() / 2f;
        this.halfWidth = area.width() / 2f;
        this.halfHeight = area.height() / 2f;
        int maxSide = area.height() - 4;
        this.low = maxSide < MIN_SQUARE_SIDE;
        this.headSize = Mth.clamp(maxSide / 3, MAX_HEAD_SIZE / 2, MAX_HEAD_SIZE);
        this.updateHorizontalSides(area.width(), maxSide);
        this.largestSideX = Math.max(this.largestSideX, this.smallestSideX);
        float lowSide = Math.max(maxSide * 0.6f, Math.min(this.getCenterIconSize() + 4, maxSide));
        this.smallestSideY = this.low ? Math.min(this.smallestSideX, lowSide) : this.smallestSideX;
        this.largestSideY = this.low ? maxSide : this.largestSideX;
    }

    private float getSideProgress(AnimatedValue size, AnimationClock clock){
        // Use the square root, so both small and large areas are clear
        return (Mth.sqrt(size.get(clock)) - this.smallestPossibleRoot) / (this.largestPossibleRoot - this.smallestPossibleRoot);
    }

    private void drawGrid(DrawContext graphics, Rect area, float blockWidth, float blockHeight){
        int color = SimpleMagnetsPreviews.translucent(ThemeColour.TEXT, 0x14);
        int blocksPerLine = blockHeight >= 6 ? 1 : 5;
        float spacingX = blockWidth * blocksPerLine, spacingY = blockHeight * blocksPerLine;
        // Areas with an odd size have a block in the center rather than a line
        float start = this.largestPossibleSize % 2 == 0 ? 0 : 0.5f;
        for(float offset = start * spacingX; offset < this.halfWidth; offset += spacingX){
            graphics.fill(Math.round(this.centerX + offset), area.y(), 1, area.height(), color);
            if(offset != 0)
                graphics.fill(Math.round(this.centerX - offset), area.y(), 1, area.height(), color);
        }
        for(float offset = start * spacingY; offset < this.halfHeight; offset += spacingY){
            graphics.fill(area.x(), Math.round(this.centerY + offset), area.width(), 1, color);
            if(offset != 0)
                graphics.fill(area.x(), Math.round(this.centerY - offset), area.width(), 1, color);
        }
    }

    private void drawArea(DrawContext graphics, AnimatedValue size, AnimationClock clock, int fillColor, int outlineColor){
        float progress = this.getSideProgress(size, clock);
        float halfSideX = Mth.lerp(progress, this.smallestSideX, this.largestSideX) / 2, halfSideY = Mth.lerp(progress, this.smallestSideY, this.largestSideY) / 2;
        int x = Math.round(this.centerX - halfSideX), y = Math.round(this.centerY - halfSideY);
        int width = Math.round(this.centerX + halfSideX) - x + 1, height = Math.round(this.centerY + halfSideY) - y + 1;
        if(fillColor != 0)
            graphics.fill(x, y, width, height, fillColor);
        graphics.outline(x, y, width, height, outlineColor);
    }

    private void drawPlayer(DrawContext graphics){
        int size = this.headSize;
        int x = Math.round(this.centerX + this.playerX - size / 2f), y = Math.round(this.centerY - size / 2f);
        graphics.texture(PLAYER_SKIN, x, y, size, size, 8, 8, 8, 8, 64, 64);
        graphics.texture(PLAYER_SKIN, x, y, size, size, 40, 8, 8, 8, 64, 64);
        int magnetX = Math.round(x + size / 2f + this.getMagnetOffsetX()), magnetY = Math.round(y + size / 2f + this.getMagnetOffsetY());
        graphics.item(this.magnet, magnetX - SimpleMagnetsPreviews.ICON_SIZE / 2, magnetY - SimpleMagnetsPreviews.ICON_SIZE / 2, SimpleMagnetsPreviews.ICON_SIZE);
    }

    private void drawItems(DrawContext graphics, AnimationClock clock){
        boolean animate = clock.getMode() == AnimationMode.ON;
        long time = clock.getMillis();
        if(this.startTime < 0)
            this.startTime = time;

        for(int i = 0; i < ITEM_COUNT; i++){
            if(!this.isShown(i, animate))
                continue;

            int cycle = 0, moment = PICKUP;
            if(animate){
                long itemTime = time - this.startTime - (long)i * CYCLE_DURATION / ITEM_COUNT;
                if(itemTime < 0)
                    continue;
                cycle = (int)(itemTime / CYCLE_DURATION);
                moment = (int)(itemTime % CYCLE_DURATION);
            }
            if(this.itemCycles[i] != cycle)
                this.placeItem(i, cycle);

            boolean filtered = !this.filteredItems.isEmpty() && (this.items.isEmpty() || this.isFiltered(i, cycle));
            List<ItemStack> stacks = filtered ? this.filteredItems : this.items;
            if(stacks.isEmpty())
                continue;
            this.drawItem(graphics, i, stacks.get(this.itemIndices[i] % stacks.size()), filtered, animate, moment);
        }
    }

    private void placeItem(int index, int cycle){
        this.itemCycles[index] = cycle;
        this.itemDistanceFractions[index] = this.random.nextFloat();
        this.itemOffsetFractions[index] = this.random.nextFloat();
        this.itemVertical[index] = this.random.nextBoolean();
        this.itemIndices[index] = this.random.nextInt(1000);
    }

    private void drawItem(DrawContext graphics, int index, ItemStack stack, boolean filtered, boolean animate, int moment){
        boolean inside = this.isInside(index);
        this.positionItem(index, inside, this.itemDistanceFractions[index], this.itemOffsetFractions[index], this.itemVertical[index]);
        // Let items lie on whole pixels, so their icons stay sharp
        this.itemX = Math.round(this.centerX + this.itemX) - this.centerX;
        this.itemY = Math.round(this.centerY + this.itemY) - this.centerY;
        float x = this.itemX, y = this.itemY, size = SimpleMagnetsPreviews.ICON_SIZE, alpha = 1;

        if(this.isPickedUp(inside, filtered)){
            float progress;
            if(animate){
                progress = Math.max(0, (float)(moment - PICKUP) / (PICKED_UP - PICKUP));
                if(progress >= 1)
                    return;
                progress *= progress;
            }else
                progress = this.getStillPickupProgress(inside);
            if(progress > 0){
                x += (this.playerX - x) * progress;
                y -= y * progress;
                graphics.line(this.centerX + this.itemX, this.centerY + this.itemY, this.centerX + x, this.centerY + y, 1, SimpleMagnetsPreviews.translucent(ThemeColour.TEXT, 0xa0));
            }
        }else if(moment >= FADED)
            return;
        else if(moment >= FADE)
            alpha = 1 - (float)(moment - FADE) / (FADED - FADE);
        else if(moment > PICKUP && moment < TUGGED) // Only pull sideways, so items don't get pulled onto the coil
            x += this.getTugDistance() * Mth.sin((float)Math.PI * (moment - PICKUP) / (TUGGED - PICKUP));
        if(moment < LANDED){
            float progress = (float)moment / LANDED;
            y -= this.getFallDistance() * (1 - progress * progress);
            size *= Math.min(1, progress * 3);
        }
        if(size < 1)
            return;

        x += this.centerX;
        y += this.centerY;
        graphics.pushAlpha(alpha);
        graphics.item(stack, Math.round(x - size / 2), Math.round(y - size / 2), Math.round(size));
        graphics.popAlpha();
        if(moment >= LANDED && moment < FADE && this.isMarked(inside, filtered))
            drawMark(graphics, x + size / 2 - 2, y + size / 2 - 2);
    }

    private float getFallDistance(){
        // Don't let items below the center fall past the player or coil
        float clearance = (this.getCenterIconSize() + SimpleMagnetsPreviews.ICON_SIZE) / 2f;
        return this.itemY > 0 && Math.abs(this.itemX) < clearance ? Mth.clamp(this.itemY - clearance, 0, 16) : 16;
    }

    private static void drawMark(DrawContext graphics, float x, float y){
        int border = ThemeColour.WELL.argb(), color = ThemeColour.TEXT_INVALID.argb();
        graphics.line(x - 3.5f, y - 3.5f, x + 3.5f, y + 3.5f, 3, border);
        graphics.line(x - 3.5f, y + 3.5f, x + 3.5f, y - 3.5f, 3, border);
        graphics.line(x - 3, y - 3, x + 3, y + 3, 1.5f, color);
        graphics.line(x - 3, y + 3, x + 3, y - 3, 1.5f, color);
    }
}
