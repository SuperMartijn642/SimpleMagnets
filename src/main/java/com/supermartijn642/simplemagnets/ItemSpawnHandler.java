package com.supermartijn642.simplemagnets;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * Created 2/21/2021 by SuperMartijn642
 */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ItemSpawnHandler {

    private static final String COIL_MARKER = "simplemagnets:coil";

    private static final ItemSpawnHandler SERVER = new ItemSpawnHandler(), CLIENT = new ItemSpawnHandler();

    private static ItemSpawnHandler getInstance(Level level){
        return level.isClientSide ? CLIENT : SERVER;
    }

    public static void add(DemagnetizationCoilBlockEntity entity){
        if(entity == null || entity.isRemoved() || !entity.hasLevel())
            return;

        ItemSpawnHandler handler = getInstance(entity.getLevel());
        handler.blocks.putIfAbsent(entity.getLevel().dimension(), new LinkedList<>());
        handler.blocks.get(entity.getLevel().dimension()).add(new WeakReference<>(entity));
    }

    public static boolean isInCoilArea(ItemEntity item){
        List<WeakReference<DemagnetizationCoilBlockEntity>> list = getInstance(item.level()).blocks.get(item.level().dimension());
        if(list == null)
            return false;

        boolean inArea = false;
        Iterator<WeakReference<DemagnetizationCoilBlockEntity>> iterator = list.iterator();
        while(iterator.hasNext()){
            DemagnetizationCoilBlockEntity entity = iterator.next().get();
            if(entity == null || entity.isRemoved() || !entity.hasLevel()){
                iterator.remove();
                continue;
            }

            if(!inArea && entity.getLevel() == item.level() && entity.getArea().contains(item.position()) && entity.shouldEffectItem(item.getItem()))
                inArea = true;
        }
        return inArea;
    }

    public static boolean markItem(ItemEntity item){
        CompoundTag data = item.getPersistentData();
        if(data.contains(COIL_MARKER)){
            // Other mods may have removed the tags, so put them back
            if(!data.contains("PreventRemoteMovement"))
                data.putBoolean("PreventRemoteMovement", true);
            if(data.getBooleanOr(COIL_MARKER, false) && !data.contains("AllowMachineRemoteMovement"))
                data.putBoolean("AllowMachineRemoteMovement", true);
            return true;
        }
        // Don't take over tags set by other mods
        if(data.contains("PreventRemoteMovement"))
            return false;

        data.putBoolean("PreventRemoteMovement", true);
        // Remember whether 'AllowMachineRemoteMovement' was set by the coil, so only that gets removed again
        data.putBoolean(COIL_MARKER, !data.contains("AllowMachineRemoteMovement"));
        data.putBoolean("AllowMachineRemoteMovement", true);
        return true;
    }

    public static void unmarkItem(ItemEntity item){
        CompoundTag data = item.getPersistentData();
        if(!data.contains(COIL_MARKER))
            return;

        data.remove("PreventRemoteMovement");
        if(data.getBooleanOr(COIL_MARKER, false))
            data.remove("AllowMachineRemoteMovement");
        data.remove(COIL_MARKER);
    }

    public static void clear(){
        SERVER.blocks.clear();
        CLIENT.blocks.clear();
    }

    private final HashMap<ResourceKey<Level>,List<WeakReference<DemagnetizationCoilBlockEntity>>> blocks = new HashMap<>();

    @SubscribeEvent
    public static void onEntitySpawn(EntityJoinLevelEvent e){
        if(!(e.getEntity() instanceof ItemEntity))
            return;

        ItemEntity item = (ItemEntity)e.getEntity();
        if(isInCoilArea(item))
            markItem(item);
        else
            unmarkItem(item);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent e){
        clear();
    }

}
