package com.supermartijn642.simplemagnets;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * Created 2/21/2021 by SuperMartijn642
 */
@Mod.EventBusSubscriber
public class ItemSpawnHandler {

    private static final String COIL_MARKER = "simplemagnets:coil";

    private static final ItemSpawnHandler SERVER = new ItemSpawnHandler(), CLIENT = new ItemSpawnHandler();

    private static ItemSpawnHandler getInstance(World level){
        return level.isRemote ? CLIENT : SERVER;
    }

    public static void add(DemagnetizationCoilBlockEntity entity){
        if(entity == null || entity.isInvalid() || !entity.hasWorld())
            return;

        ItemSpawnHandler handler = getInstance(entity.getWorld());
        handler.blocks.putIfAbsent(entity.getWorld().provider.getDimension(), new LinkedList<>());
        handler.blocks.get(entity.getWorld().provider.getDimension()).add(new WeakReference<>(entity));
    }

    public static void remove(DemagnetizationCoilBlockEntity entity){
        if(entity == null || !entity.hasWorld())
            return;

        ItemSpawnHandler handler = getInstance(entity.getWorld());
        List<WeakReference<DemagnetizationCoilBlockEntity>> list = handler.blocks.get(entity.getWorld().provider.getDimension());
        if(list != null)
            list.removeIf(reference -> reference.get() == null || reference.get() == entity);
    }

    public static boolean isInCoilArea(EntityItem item, DemagnetizationCoilBlockEntity ignored){
        List<WeakReference<DemagnetizationCoilBlockEntity>> list = getInstance(item.world).blocks.get(item.world.provider.getDimension());
        if(list == null)
            return false;

        boolean inArea = false;
        Iterator<WeakReference<DemagnetizationCoilBlockEntity>> iterator = list.iterator();
        while(iterator.hasNext()){
            DemagnetizationCoilBlockEntity entity = iterator.next().get();
            if(entity == null || entity.isInvalid() || !entity.hasWorld()){
                iterator.remove();
                continue;
            }

            if(!inArea && entity != ignored && entity.getWorld() == item.world && entity.getArea().contains(item.getPositionVector()) && entity.shouldEffectItem(item.getItem()))
                inArea = true;
        }
        return inArea;
    }

    public static boolean markItem(EntityItem item){
        NBTTagCompound data = item.getEntityData();
        if(data.hasKey(COIL_MARKER)){
            // Other mods may have removed the tags, so put them back
            if(!data.hasKey("PreventRemoteMovement"))
                data.setBoolean("PreventRemoteMovement", true);
            if(data.getBoolean(COIL_MARKER) && !data.hasKey("AllowMachineRemoteMovement"))
                data.setBoolean("AllowMachineRemoteMovement", true);
            return true;
        }
        // Don't take over tags set by other mods
        if(data.hasKey("PreventRemoteMovement"))
            return false;

        data.setBoolean("PreventRemoteMovement", true);
        // Remember whether 'AllowMachineRemoteMovement' was set by the coil, so only that gets removed again
        data.setBoolean(COIL_MARKER, !data.hasKey("AllowMachineRemoteMovement"));
        data.setBoolean("AllowMachineRemoteMovement", true);
        return true;
    }

    public static void unmarkItem(EntityItem item){
        NBTTagCompound data = item.getEntityData();
        if(!data.hasKey(COIL_MARKER))
            return;

        data.removeTag("PreventRemoteMovement");
        if(data.getBoolean(COIL_MARKER))
            data.removeTag("AllowMachineRemoteMovement");
        data.removeTag(COIL_MARKER);
    }

    public static void clear(){
        SERVER.blocks.clear();
        CLIENT.blocks.clear();
    }

    private final HashMap<Integer,List<WeakReference<DemagnetizationCoilBlockEntity>>> blocks = new HashMap<>();

    @SubscribeEvent
    public static void onEntitySpawn(EntityJoinWorldEvent e){
        if(!(e.getEntity() instanceof EntityItem))
            return;

        EntityItem item = (EntityItem)e.getEntity();

        if(isInCoilArea(item, null))
            markItem(item);
        else
            unmarkItem(item);
    }

}
