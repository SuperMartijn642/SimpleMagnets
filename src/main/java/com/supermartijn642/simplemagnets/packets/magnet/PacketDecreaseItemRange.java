package com.supermartijn642.simplemagnets.packets.magnet;

import com.supermartijn642.core.network.BasePacket;
import com.supermartijn642.core.network.PacketContext;
import com.supermartijn642.simplemagnets.AdvancedMagnet;
import com.supermartijn642.simplemagnets.gui.MagnetContainer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Created 7/8/2020 by SuperMartijn642
 */
public class PacketDecreaseItemRange implements BasePacket {

    @Override
    public void write(FriendlyByteBuf buffer){
    }

    @Override
    public void read(FriendlyByteBuf buffer){
    }

    @Override
    public void handle(PacketContext context){
        Player player = context.getSendingPlayer();
        if(player != null){
            if(player.containerMenu instanceof MagnetContainer){
                ItemStack stack = player.getInventory().getItem(((MagnetContainer)player.containerMenu).slot);
                if(stack.getItem() instanceof AdvancedMagnet){
                    AdvancedMagnet.Settings settings = stack.get(AdvancedMagnet.SETTINGS);
                    if(settings == null)
                        settings = AdvancedMagnet.Settings.defaultSettings();
                    int oldRange = AdvancedMagnet.clampRange(settings.itemRange()), newRange = AdvancedMagnet.clampRange(oldRange - 1);
                    if(newRange != oldRange)
                        stack.set(AdvancedMagnet.SETTINGS, settings.itemRange(newRange));
                }
            }
        }
    }
}
