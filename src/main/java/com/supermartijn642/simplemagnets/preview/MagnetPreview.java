package com.supermartijn642.simplemagnets.preview;

import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.papyrus.api.Message;
import com.supermartijn642.papyrus.api.screen.DrawContext;
import com.supermartijn642.papyrus.api.screen.Rect;
import com.supermartijn642.papyrus.api.screen.preview.PreviewContext;
import com.supermartijn642.papyrus.api.value.Filter;
import com.supermartijn642.papyrus.api.value.IntRangeWithDefault;
import com.supermartijn642.simplemagnets.MagnetItem;
import com.supermartijn642.simplemagnets.SMConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.function.Supplier;

class MagnetPreview extends AreaPreview {

    private static final Message TAGS_CAPTION = SimpleMagnetsPreviews.message("simplemagnets.config_preview.tags");

    private final boolean showRestrictions;
    private Filter<Item> restrictions;
    private boolean hasUnknownTags;

    public MagnetPreview(PreviewContext context, ItemLike magnet, Supplier<IntRangeWithDefault> range, boolean showRestrictions){
        super(context, magnet, range);
        this.showRestrictions = showRestrictions;
        if(!showRestrictions){
            for(Item item : SimpleMagnetsPreviews.SHOWN_ITEMS)
                this.items.add(SimpleMagnetsPreviews.createStack(item));
        }
    }

    @Override
    protected int getLargestPossibleRange(){
        return SMConfig.MAX_MAGNET_RANGE;
    }

    @Override
    protected int getAreaSize(int range){
        return MagnetItem.getAreaSize(range);
    }

    @Override
    protected Message getCaption(){
        return this.showRestrictions && this.hasUnknownTags(this.context.get(SMConfig.itemRestrictions)) ? TAGS_CAPTION : super.getCaption();
    }

    // Tags can't be looked up without a world
    private boolean hasUnknownTags(Filter<Item> restrictions){
        return !restrictions.getTags().isEmpty() && !this.context.isWorldLoaded();
    }

    @Override
    protected void updateItems(){
        if(!this.showRestrictions)
            return;
        Filter<Item> restrictions = this.context.get(SMConfig.itemRestrictions);
        if(this.restrictions == restrictions)
            return;

        this.restrictions = restrictions;
        this.hasUnknownTags = this.hasUnknownTags(restrictions);
        this.items.clear();
        this.filteredItems.clear();
        for(Item item : SimpleMagnetsPreviews.SHOWN_ITEMS)
            this.addItem(item);
        // The restrictions may treat all of those the same
        for(Item item : BuiltInRegistries.ITEM){
            if(this.items.size() >= SimpleMagnetsPreviews.SHOWN_ITEMS.size() && this.filteredItems.size() >= SimpleMagnetsPreviews.SHOWN_ITEMS.size())
                break;
            if(item != Items.AIR && !SimpleMagnetsPreviews.SHOWN_ITEMS.contains(item))
                this.addItem(item);
        }
    }

    private void addItem(Item item){
        boolean allowed;
        if(this.hasUnknownTags){
            Identifier identifier = Registries.ITEMS.getIdentifier(item);
            if(!this.restrictions.getIds().contains(identifier) && !this.restrictions.getModids().contains(identifier.getNamespace()))
                return;
            allowed = this.restrictions.isWhitelist();
        }else
            allowed = this.restrictions.test(BuiltInRegistries.ITEM.wrapAsHolder(item));
        List<ItemStack> stacks = allowed ? this.items : this.filteredItems;
        if(stacks.size() < SimpleMagnetsPreviews.SHOWN_ITEMS.size())
            stacks.add(SimpleMagnetsPreviews.createStack(item));
    }

    @Override
    protected boolean isFiltered(int index, int cycle){
        return (cycle + index / 2) % 2 == 0;
    }

    @Override
    protected boolean isPickedUp(boolean inside, boolean filtered){
        return inside && !filtered;
    }

    @Override
    protected boolean isMarked(boolean inside, boolean filtered){
        return inside && filtered;
    }

    @Override
    protected void updateHorizontalSides(int width, int maxSide){
        this.smallestSideX = this.low ? 56 : this.headSize + 20;
        this.largestSideX = this.low ? Math.min(130, width - 44) : Math.min(maxSide, width - 4);
    }

    @Override
    protected int getTugDistance(){
        return 0;
    }

    @Override
    protected float getPlayerX(){
        return 0;
    }

    @Override
    protected float getMagnetOffsetX(){
        return -this.headSize / 2f - (this.low ? SimpleMagnetsPreviews.ICON_SIZE / 2f : 2);
    }

    @Override
    protected float getMagnetOffsetY(){
        return this.low ? 0 : this.headSize / 2f + 2;
    }

    @Override
    protected void positionItem(int index, boolean inside, float distanceFraction, float offsetFraction, boolean vertical){
        // Give each item its own corner or side, so they don't overlap
        int side = index < 2 ? -1 : 1;
        float halfIcon = SimpleMagnetsPreviews.ICON_SIZE / 2f;
        if(inside){
            float clearance = this.headSize / 2f + halfIcon;
            float edgeX = this.halfAreaX - halfIcon - 1, edgeY = this.halfAreaY - halfIcon - 1;
            if(this.low){
                // The magnet is to the left of the player
                if(side < 0)
                    clearance += SimpleMagnetsPreviews.ICON_SIZE;
                this.itemX = side * Mth.lerp(distanceFraction, clearance, Math.max(clearance, edgeX));
                this.itemY = side * offsetFraction * Math.max(0, edgeY);
                return;
            }
            float itemDistance = side * Mth.lerp(distanceFraction, clearance, Math.max(clearance, edgeX));
            float itemOffset = side * Mth.lerp(offsetFraction, 6, Math.max(6, edgeX));
            this.itemX = vertical ? itemOffset : itemDistance;
            this.itemY = vertical ? itemDistance : itemOffset;
            return;
        }
        float insideReach = Math.max(this.halfAreaX, this.headSize / 2f + (this.low ? 2 : 1) * SimpleMagnetsPreviews.ICON_SIZE);
        float maxX = this.halfWidth - halfIcon - 1, maxY = Math.max(0, this.halfHeight - halfIcon - 1);
        this.itemX = side * Mth.lerp(distanceFraction, Math.min(insideReach + halfIcon + 2, maxX), maxX);
        this.itemY = -side * offsetFraction * maxY;
    }

    @Override
    protected void drawExtras(DrawContext graphics, Rect area){
    }
}
