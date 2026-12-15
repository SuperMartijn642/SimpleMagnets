package com.supermartijn642.simplemagnets.packets.magnet;

import com.supermartijn642.core.network.BasePacket;
import com.supermartijn642.core.network.PacketContext;
import com.supermartijn642.simplemagnets.AdvancedMagnet;
import com.supermartijn642.simplemagnets.SMConfig;
import com.supermartijn642.simplemagnets.gui.MagnetContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;

/**
 * Created 7/8/2020 by SuperMartijn642
 */
public class PacketIncreaseItemRange implements BasePacket {

    @Override
    public void write(PacketBuffer buffer){
    }

    @Override
    public void read(PacketBuffer buffer){
    }

    @Override
    public void handle(PacketContext context){
        EntityPlayer player = context.getSendingPlayer();
        if(player != null){
            if(player.openContainer instanceof MagnetContainer){
                ItemStack stack = player.inventory.getStackInSlot(((MagnetContainer)player.openContainer).slot);
                if(stack.getItem() instanceof AdvancedMagnet){
                    NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
                    tag.setInteger("itemRange", Math.min(SMConfig.advancedMagnetMaxRange.get(), (tag.hasKey("itemRange") ? tag.getInteger("itemRange") : SMConfig.advancedMagnetRange.get()) + 1));
                    stack.setTagCompound(tag);
                    player.inventory.setInventorySlotContents(((MagnetContainer)player.openContainer).slot, stack);
                }
            }
        }
    }
}
