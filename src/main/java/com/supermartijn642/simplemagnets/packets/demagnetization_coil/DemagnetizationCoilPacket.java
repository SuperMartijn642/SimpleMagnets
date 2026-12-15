package com.supermartijn642.simplemagnets.packets.demagnetization_coil;

import com.supermartijn642.core.network.BlockEntityBasePacket;
import com.supermartijn642.core.network.PacketContext;
import com.supermartijn642.simplemagnets.DemagnetizationCoilBlockEntity;
import com.supermartijn642.simplemagnets.gui.BaseDemagnetizationCoilContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public abstract class DemagnetizationCoilPacket extends BlockEntityBasePacket<DemagnetizationCoilBlockEntity> {

    public DemagnetizationCoilPacket(BlockPos pos){
        super(pos);
    }

    public DemagnetizationCoilPacket(){
    }

    @Override
    protected void handle(BlockPos pos, PacketContext context){
        Player player = context.getSendingPlayer();
        if(player == null)
            return;
        if(this.dimension != null && this.dimension != player.level().dimension())
            return;
        // Only accept packets for the coil the player has opened
        if(!(player.containerMenu instanceof BaseDemagnetizationCoilContainer container)
            || !container.getBlockEntityPos().equals(pos)
            || container.level != player.level())
            return;
        super.handle(pos, context);
    }
}
