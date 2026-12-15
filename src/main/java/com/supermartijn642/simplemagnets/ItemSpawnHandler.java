package com.supermartijn642.simplemagnets;

import com.supermartijn642.simplemagnets.extensions.SimpleMagnetsItemEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * Created 2/21/2021 by SuperMartijn642
 */
public class ItemSpawnHandler {

    private static final ItemSpawnHandler SERVER = new ItemSpawnHandler(), CLIENT = new ItemSpawnHandler();

    private static ItemSpawnHandler getInstance(Level level){
        return level.isClientSide ? CLIENT : SERVER;
    }

    public static void registerEventListeners(){
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> onEntitySpawn(entity));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> clear());
    }

    public static void add(DemagnetizationCoilBlockEntity entity){
        if(entity == null || entity.isRemoved() || !entity.hasLevel())
            return;

        ItemSpawnHandler handler = getInstance(entity.getLevel());
        handler.blocks.putIfAbsent(entity.getLevel().dimension(), new LinkedList<>());
        handler.blocks.get(entity.getLevel().dimension()).add(new WeakReference<>(entity));
    }

    public static boolean isInCoilArea(ItemEntity item){
        List<WeakReference<DemagnetizationCoilBlockEntity>> list = getInstance(item.getLevel()).blocks.get(item.getLevel().dimension());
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

            if(!inArea && entity.getLevel() == item.getLevel() && entity.getArea().contains(item.position()) && entity.shouldEffectItem(item.getItem()))
                inArea = true;
        }
        return inArea;
    }

    public static void markItem(ItemEntity item){
        ((SimpleMagnetsItemEntity)item).simplemagnetsMarkDontPickUp();
    }

    public static void unmarkItem(ItemEntity item){
        ((SimpleMagnetsItemEntity)item).simplemagnetsMarkCanBePickedUp();
    }

    public static void clear(){
        SERVER.blocks.clear();
        CLIENT.blocks.clear();
    }

    private final HashMap<ResourceKey<Level>,List<WeakReference<DemagnetizationCoilBlockEntity>>> blocks = new HashMap<>();

    private static void onEntitySpawn(Entity spawnedEntity){
        if(!(spawnedEntity instanceof ItemEntity))
            return;

        ItemEntity item = (ItemEntity)spawnedEntity;

        if(isInCoilArea(item))
            markItem(item);
    }

}
