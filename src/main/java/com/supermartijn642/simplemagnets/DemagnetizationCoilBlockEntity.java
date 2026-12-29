package com.supermartijn642.simplemagnets;

import com.supermartijn642.core.CommonUtils;
import com.supermartijn642.core.block.BaseBlockEntity;
import com.supermartijn642.core.block.BaseBlockEntityType;
import com.supermartijn642.core.block.TickableBlockEntity;
import com.supermartijn642.papyrus.api.value.IntRangeWithDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.*;
import java.util.function.Supplier;

/**
 * Created 2/19/2021 by SuperMartijn642
 */
public class DemagnetizationCoilBlockEntity extends BaseBlockEntity implements TickableBlockEntity {

    public static class BasicDemagnetizationCoilBlockEntity extends DemagnetizationCoilBlockEntity {

        public BasicDemagnetizationCoilBlockEntity(BlockPos pos, BlockState state){
            super(SimpleMagnets.basic_demagnetization_coil_tile, pos, state, SMConfig.basicCoilRange, SMConfig.basicCoilFilter);
        }
    }

    public static class AdvancedDemagnetizationCoilBlockEntity extends DemagnetizationCoilBlockEntity {

        public AdvancedDemagnetizationCoilBlockEntity(BlockPos pos, BlockState state){
            super(SimpleMagnets.advanced_demagnetization_coil_tile, pos, state, SMConfig.advancedCoilRange, SMConfig.advancedCoilFilter);
        }
    }

    private final Supplier<IntRangeWithDefault> rangeLimits;
    private final Supplier<Boolean> hasFilter;

    // These may be outside the limits, so they come back when the limits are widened again
    private int rangeX, rangeY, rangeZ;
    private final List<ItemStack> filter = new ArrayList<>(9), filterView = Collections.unmodifiableList(this.filter);
    private boolean filterWhitelist;
    private boolean filterDurability = true; // nbt in 1.14+
    private boolean showRange;
    private Set<ItemEntity> markedItems = new HashSet<>(), previousMarkedItems = new HashSet<>();

    public DemagnetizationCoilBlockEntity(BaseBlockEntityType<?> blockEntityType, BlockPos pos, BlockState state, Supplier<IntRangeWithDefault> rangeLimits, Supplier<Boolean> hasFilter){
        super(blockEntityType, pos, state);
        this.rangeLimits = rangeLimits;
        this.rangeX = this.rangeY = this.rangeZ = rangeLimits.get().defaultValue();
        this.hasFilter = hasFilter;
        for(int i = 0; i < 9; i++)
            this.filter.add(ItemStack.EMPTY);
    }

    @Override
    public void update(){
        AABB area = this.getArea();

        List<ItemEntity> affectedItems = this.level.getEntities(EntityType.ITEM, area,
            item -> item.isAlive() && this.shouldEffectItem(item.getItem())
        );

        Set<ItemEntity> markedItems = this.previousMarkedItems;
        markedItems.clear();
        for(ItemEntity item : affectedItems){
            if(ItemSpawnHandler.markItem(item))
                markedItems.add(item);
        }

        // Remove the tags from items which are no longer in the area of any coil
        for(ItemEntity item : this.markedItems){
            if(!markedItems.contains(item) && item.isAlive() && !ItemSpawnHandler.isInCoilArea(item))
                ItemSpawnHandler.unmarkItem(item);
        }
        this.previousMarkedItems = this.markedItems;
        this.markedItems = markedItems;
    }

    @Override
    public void setRemoved(){
        super.setRemoved();
        for(ItemEntity item : this.markedItems){
            if(item.isAlive() && !ItemSpawnHandler.isInCoilArea(item))
                ItemSpawnHandler.unmarkItem(item);
        }
        this.markedItems.clear();
    }

    public AABB getArea(){
        return createArea(this.worldPosition, this.getRangeX(), this.getRangeY(), this.getRangeZ());
    }

    public static AABB createArea(BlockPos pos, int rangeX, int rangeY, int rangeZ){
        return new AABB(pos).inflate(rangeX - 1, rangeY - 1, rangeZ - 1);
    }

    // The size in blocks of the area
    public static int getAreaSize(int range){
        return (range - 1) * 2 + 1;
    }

    private int clampRange(int range){
        return this.rangeLimits.get().clamp(range);
    }

    public boolean hasFilter(){
        return this.hasFilter.get();
    }

    public boolean shouldEffectItem(ItemStack stack){
        if(!this.hasFilter())
            return true;

        if(stack.isEmpty())
            return false;
        for(int i = 0; i < 9; i++){
            ItemStack filter = this.filter.get(i);
            if(ItemStack.isSameItem(filter, stack) &&
                (!this.filterDurability || ItemStack.isSameItemSameComponents(filter, stack)))
                return this.filterWhitelist;
        }
        return !this.filterWhitelist;
    }

    public int getRangeX(){
        return this.clampRange(this.rangeX);
    }

    public void setRangeX(int range){
        range = this.clampRange(range);
        if(range == this.getRangeX())
            return;
        this.rangeX = range;
        this.dataChanged();
    }

    public int getRangeY(){
        return this.clampRange(this.rangeY);
    }

    public void setRangeY(int range){
        range = this.clampRange(range);
        if(range == this.getRangeY())
            return;
        this.rangeY = range;
        this.dataChanged();
    }

    public int getRangeZ(){
        return this.clampRange(this.rangeZ);
    }

    public void setRangeZ(int range){
        range = this.clampRange(range);
        if(range == this.getRangeZ())
            return;
        this.rangeZ = range;
        this.dataChanged();
    }

    public List<ItemStack> getFilter(){
        return this.filterView;
    }

    public void updateFilter(int index, ItemStack stack){
        if(!this.hasFilter())
            return;
        this.filter.set(index, stack);
        this.dataChanged();
    }

    public boolean getFilterWhitelist(){
        return this.filterWhitelist;
    }

    public void toggleFilterWhitelist(){
        if(!this.hasFilter())
            return;
        this.filterWhitelist = !this.filterWhitelist;
        this.dataChanged();
    }

    public boolean getFilterDurability(){
        return this.filterDurability;
    }

    public void toggleFilterDurability(){
        if(!this.hasFilter())
            return;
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
    protected CompoundTag writeData(){
        CompoundTag tag = new CompoundTag();
        tag.putInt("rangeX", this.rangeX);
        tag.putInt("rangeY", this.rangeY);
        tag.putInt("rangeZ", this.rangeZ);
        // Always store the filter, so it comes back when the filter is enabled again
        for(int i = 0; i < 9; i++){
            if(!this.filter.get(i).isEmpty())
                tag.put("filter" + i, this.filter.get(i).save(this.level.registryAccess()));
        }
        tag.putBoolean("filterWhitelist", this.filterWhitelist);
        tag.putBoolean("filterDurability", this.filterDurability);
        tag.putBoolean("showRange", this.showRange);
        return tag;
    }

    @Override
    protected void readData(CompoundTag tag){
        if(tag.contains("rangeX"))
            this.rangeX = tag.getInt("rangeX");
        if(tag.contains("rangeY"))
            this.rangeY = tag.getInt("rangeY");
        if(tag.contains("rangeZ"))
            this.rangeZ = tag.getInt("rangeZ");
        for(int i = 0; i < 9; i++)
            this.filter.set(i, tag.contains("filter" + i) ? ItemStack.parseOptional(CommonUtils.getRegistryAccess(), tag.getCompound("filter" + i)) : ItemStack.EMPTY);
        this.filterWhitelist = tag.contains("filterWhitelist") && tag.getBoolean("filterWhitelist");
        // Coils without a filter didn't use to store this, so use the default for those
        this.filterDurability = !tag.contains("filterDurability") || tag.getBoolean("filterDurability");
        this.showRange = tag.getBoolean("showRange");
    }

    @Override
    public void onLoad(){
        ItemSpawnHandler.add(this);
    }
}
