package com.supermartijn642.simplemagnets.gui;

import com.supermartijn642.core.CommonUtils;
import com.supermartijn642.core.gui.BaseContainerType;
import com.supermartijn642.core.gui.BlockEntityBaseContainer;
import com.supermartijn642.simplemagnets.DemagnetizationCoilBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

/**
 * Created 7/7/2020 by SuperMartijn642
 */
public abstract class BaseDemagnetizationCoilContainer extends BlockEntityBaseContainer<DemagnetizationCoilBlockEntity> {

    public final int width, height;
    private final boolean showsFilter;

    public BaseDemagnetizationCoilContainer(BaseContainerType<?> type, Player player, BlockPos pos, int width, int height, boolean showsFilter){
        super(type, player, pos);
        this.width = width;
        this.height = height;
        this.showsFilter = showsFilter;

        this.addSlots();
        if(showsFilter)
            this.addPlayerSlots(32, height - 82);
    }

    @Override
    public void broadcastChanges(){
        super.broadcastChanges();
        // Switch to the other screen when the filter gets enabled or disabled while the screen is open
        if(!this.level.isClientSide() && this.validateObjectOrClose() && this.object.hasFilter() != this.showsFilter)
            CommonUtils.openContainer(this.showsFilter ?
                new DemagnetizationCoilContainer(this.player, this.blockEntityPos) :
                new FilteredDemagnetizationCoilContainer(this.player, this.blockEntityPos)
            );
    }

    @Override
    public DemagnetizationCoilBlockEntity getObject(DemagnetizationCoilBlockEntity oldObject){
        return super.getObject(oldObject);
    }

    public BlockPos getBlockEntityPos(){
        return this.blockEntityPos;
    }
}
