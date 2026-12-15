package com.supermartijn642.simplemagnets;

import com.supermartijn642.core.block.BaseBlockEntity;
import com.supermartijn642.core.block.BaseBlockEntityType;
import com.supermartijn642.core.block.TickableBlockEntity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;

import java.util.*;

/**
 * Created 2/19/2021 by SuperMartijn642
 */
public class DemagnetizationCoilBlockEntity extends BaseBlockEntity implements TickableBlockEntity {

    public static class BasicDemagnetizationCoilBlockEntity extends DemagnetizationCoilBlockEntity {

        public BasicDemagnetizationCoilBlockEntity(){
            super(SimpleMagnets.basic_demagnetization_coil_tile, SMConfig.basicCoilMinRange.get(), SMConfig.basicCoilMaxRange.get(), SMConfig.basicCoilRange.get(), SMConfig.basicCoilFilter.get());
        }
    }

    public static class AdvancedDemagnetizationCoilBlockEntity extends DemagnetizationCoilBlockEntity {

        public AdvancedDemagnetizationCoilBlockEntity(){
            super(SimpleMagnets.advanced_demagnetization_coil_tile, SMConfig.advancedCoilMinRange.get(), SMConfig.advancedCoilMaxRange.get(), SMConfig.advancedCoilRange.get(), SMConfig.advancedCoilFilter.get());
        }
    }

    private final int minRange;
    private final int maxRange;
    private final boolean hasFilter;

    private int rangeX, rangeY, rangeZ;
    private final List<ItemStack> filter = new ArrayList<>(9), filterView = Collections.unmodifiableList(this.filter);
    private boolean filterWhitelist;
    private boolean filterDurability = true; // nbt in 1.14+
    private boolean showRange;
    private Set<EntityItem> markedItems = new HashSet<>(), previousMarkedItems = new HashSet<>();

    public DemagnetizationCoilBlockEntity(BaseBlockEntityType<?> blockEntityType, int minRange, int maxRange, int range, boolean hasFilter){
        super(blockEntityType);
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.rangeX = this.rangeY = this.rangeZ = range;
        this.hasFilter = hasFilter;
        for(int i = 0; i < 9; i++)
            this.filter.add(ItemStack.EMPTY);
    }

    @Override
    public void update(){
        AxisAlignedBB area = this.getArea();

        List<EntityItem> affectedItems = this.world.getEntitiesWithinAABB(EntityItem.class, area,
            item -> item.isEntityAlive() && this.shouldEffectItem(item.getItem())
        );

        Set<EntityItem> markedItems = this.previousMarkedItems;
        markedItems.clear();
        for(EntityItem item : affectedItems){
            if(ItemSpawnHandler.markItem(item))
                markedItems.add(item);
        }

        // Remove the tags from items which are no longer in the area of any coil
        for(EntityItem item : this.markedItems){
            if(!markedItems.contains(item) && item.isEntityAlive() && !ItemSpawnHandler.isInCoilArea(item, null))
                ItemSpawnHandler.unmarkItem(item);
        }
        this.previousMarkedItems = this.markedItems;
        this.markedItems = markedItems;
    }

    private void unmarkItems(){
        for(EntityItem item : this.markedItems){
            if(item.isEntityAlive() && !ItemSpawnHandler.isInCoilArea(item, this))
                ItemSpawnHandler.unmarkItem(item);
        }
        this.markedItems.clear();
    }

    public AxisAlignedBB getArea(){
        return new AxisAlignedBB(this.pos).grow(this.rangeX - 1, this.rangeY - 1, this.rangeZ - 1);
    }

    public boolean shouldEffectItem(ItemStack stack){
        if(!this.hasFilter)
            return true;

        if(stack.isEmpty())
            return false;
        for(int i = 0; i < 9; i++){
            ItemStack filter = this.filter.get(i);
            boolean equal = this.filterDurability ?
                ItemStack.areItemsEqual(filter, stack) && ItemStack.areItemStackTagsEqual(filter, stack) :
                ItemStack.areItemsEqualIgnoreDurability(filter, stack);
            if(equal)
                return this.filterWhitelist;
        }
        return !this.filterWhitelist;
    }

    public int getRangeX(){
        return this.rangeX;
    }

    public void setRangeX(int range){
        int old = this.rangeX;
        this.rangeX = Math.min(Math.max(range, this.minRange), this.maxRange);
        if(this.rangeX != old)
            this.dataChanged();
    }

    public int getRangeY(){
        return this.rangeY;
    }

    public void setRangeY(int range){
        int old = this.rangeY;
        this.rangeY = Math.min(Math.max(range, this.minRange), this.maxRange);
        if(this.rangeY != old)
            this.dataChanged();
    }

    public int getRangeZ(){
        return this.rangeZ;
    }

    public void setRangeZ(int range){
        int old = this.rangeZ;
        this.rangeZ = Math.min(Math.max(range, this.minRange), this.maxRange);
        if(this.rangeZ != old)
            this.dataChanged();
    }

    public List<ItemStack> getFilter(){
        return this.filterView;
    }

    public void updateFilter(int index, ItemStack stack){
        this.filter.set(index, stack);
        this.dataChanged();
    }

    public boolean getFilterWhitelist(){
        return this.filterWhitelist;
    }

    public void toggleFilterWhitelist(){
        this.filterWhitelist = !this.filterWhitelist;
        this.dataChanged();
    }

    public boolean getFilterDurability(){
        return this.filterDurability;
    }

    public void toggleFilterDurability(){
        this.filterDurability = !this.filterDurability;
        this.dataChanged();
    }

    public boolean getShowRange(){
        return this.showRange;
    }

    public void toggleShowRange(){
        this.showRange = !this.showRange;
        this.dataChanged();
    }

    @Override
    protected NBTTagCompound writeData(){
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("rangeX", this.rangeX);
        tag.setInteger("rangeY", this.rangeY);
        tag.setInteger("rangeZ", this.rangeZ);
        if(this.hasFilter){
            for(int i = 0; i < 9; i++){
                if(!this.filter.get(i).isEmpty())
                    tag.setTag("filter" + i, this.filter.get(i).writeToNBT(new NBTTagCompound()));
            }
            tag.setBoolean("filterWhitelist", this.filterWhitelist);
            tag.setBoolean("filterDurability", this.filterDurability);
        }
        tag.setBoolean("showRange", this.showRange);
        return tag;
    }

    @Override
    protected void readData(NBTTagCompound tag){
        if(tag.hasKey("rangeX"))
            this.rangeX = Math.min(Math.max(tag.getInteger("rangeX"), this.minRange), this.maxRange);
        if(tag.hasKey("rangeY"))
            this.rangeY = Math.min(Math.max(tag.getInteger("rangeY"), this.minRange), this.maxRange);
        if(tag.hasKey("rangeZ"))
            this.rangeZ = Math.min(Math.max(tag.getInteger("rangeZ"), this.minRange), this.maxRange);
        if(this.hasFilter){
            for(int i = 0; i < 9; i++)
                this.filter.set(i, tag.hasKey("filter" + i) ? new ItemStack(tag.getCompoundTag("filter" + i)) : ItemStack.EMPTY);
            this.filterWhitelist = tag.hasKey("filterWhitelist") && tag.getBoolean("filterWhitelist");
            this.filterDurability = tag.hasKey("filterDurability") && tag.getBoolean("filterDurability");
        }
        this.showRange = tag.getBoolean("showRange");
    }

    @Override
    public void onLoad(){
        ItemSpawnHandler.add(this);
    }

    @Override
    public void onChunkUnload(){
        super.onChunkUnload();
        this.unmarkItems();
        ItemSpawnHandler.remove(this);
    }

    @Override
    public void invalidate(){
        super.invalidate();
        this.unmarkItems();
        ItemSpawnHandler.remove(this);
    }
}
