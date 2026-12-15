package com.supermartijn642.simplemagnets.packets.magnet;

import com.supermartijn642.core.network.BasePacket;
import com.supermartijn642.core.network.PacketContext;
import com.supermartijn642.simplemagnets.AdvancedMagnet;
import com.supermartijn642.simplemagnets.SMConfig;
import com.supermartijn642.simplemagnets.gui.MagnetContainer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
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
        PlayerEntity player = context.getSendingPlayer();
        if(player != null){
            if(player.containerMenu instanceof MagnetContainer){
                ItemStack stack = player.inventory.getItem(((MagnetContainer)player.containerMenu).slot);
                if(stack.getItem() instanceof AdvancedMagnet){
                    stack.getOrCreateTag().putInt("itemRange", Math.min(SMConfig.advancedMagnetMaxRange.get(), (stack.getOrCreateTag().contains("itemRange") ? stack.getOrCreateTag().getInt("itemRange") : SMConfig.advancedMagnetRange.get()) + 1));
                    player.inventory.setItem(((MagnetContainer)player.containerMenu).slot, stack);
                }
            }
        }
    }
}
