package com.supermartijn642.simplemagnets;

import com.supermartijn642.core.CommonUtils;
import com.supermartijn642.core.item.BaseItem;
import com.supermartijn642.core.item.ItemProperties;
import com.supermartijn642.simplemagnets.packets.magnet.PacketItemInfo;
import com.supermartijn642.simplemagnets.packets.magnet.PacketToggleMagnetMessage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Created 7/7/2020 by SuperMartijn642
 */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
public abstract class MagnetItem extends BaseItem {

    private static final Map<Entity,Entity> SERVER_CLAIMS = new IdentityHashMap<>(), CLIENT_CLAIMS = new IdentityHashMap<>();

    public MagnetItem(){
        super(ItemProperties.create().group(SimpleMagnets.GROUP).maxStackSize(1));
    }

    @Override
    public ItemUseResult interact(ItemStack stack, Player player, InteractionHand hand, Level level){
        toggleMagnet(player, stack);
        return ItemUseResult.success(stack);
    }

    public static void toggleMagnet(Player player, ItemStack stack){
        if(!player.level.isClientSide && stack.getItem() instanceof MagnetItem){
            boolean active = stack.getOrCreateTag().contains("active") && stack.getOrCreateTag().getBoolean("active");
            stack.getOrCreateTag().putBoolean("active", !active);
            // let the client decide whether to show the toggle message and play a sound
            SimpleMagnets.CHANNEL.sendToPlayer(player, new PacketToggleMagnetMessage(active));
        }
    }

    @Override
    public void inventoryUpdate(ItemStack stack, Level level, Entity entity, int itemSlot, boolean isSelected){
        // Prevent spectators from picking up items
        if(entity.isSpectator())
            return;

        CompoundTag tag = stack.getOrCreateTag();
        if(tag.contains("active") && tag.getBoolean("active")){
            if(this.canPickupItems(tag)){
                int r = this.getRangeItems(tag);
                AABB area = new AABB(entity.position().add(-r, -r, -r), entity.position().add(r, r, r));

                // The client can't see other players' magnets, so assume any player who could pick up an item may get it first
                List<Player> others = level.isClientSide ? level.getEntitiesOfClass(Player.class, area.inflate(2 * r), other -> other != entity && other.isAlive() && !other.isSpectator()) : List.of();
                List<ItemEntity> items = level.getEntities(EntityType.ITEM, area,
                    item -> item.isAlive() && (!level.isClientSide || item.tickCount > 1) &&
                        (item.getThrower() == null || !item.getThrower().equals(entity.getUUID()) || !item.hasPickUpDelay()) &&
                        !item.getItem().isEmpty() && !item.getPersistentData().contains("PreventRemoteMovement") && this.canPickupStack(tag, item.getItem()) &&
                        !isOtherPlayerCloser(others, entity, item)
                );
                items.forEach(item -> claim(item, entity));
            }

            if(!level.isClientSide && this.canPickupXp(tag) && entity instanceof Player){
                int r = this.getRangeXp(tag);
                AABB area = new AABB(entity.position().add(-r, -r, -r), entity.position().add(r, r, r));

                List<ExperienceOrb> orbs = level.getEntitiesOfClass(ExperienceOrb.class, area);
                orbs.forEach(orb -> claim(orb, entity));
            }
        }
    }

    private static void claim(Entity target, Entity holder){
        Map<Entity,Entity> claims = holder.level.isClientSide ? CLIENT_CLAIMS : SERVER_CLAIMS;
        Entity current = claims.get(target);
        if(current == null || holder.distanceToSqr(target) < current.distanceToSqr(target))
            claims.put(target, holder);
    }

    private static boolean isOtherPlayerCloser(List<Player> others, Entity entity, ItemEntity item){
        double distance = entity.distanceToSqr(item);
        for(Player other : others){
            if((item.getThrower() == null || !item.getThrower().equals(other.getUUID()) || !item.hasPickUpDelay()) && other.distanceToSqr(item) < distance)
                return true;
        }
        return false;
    }

    public static void resolveClaims(boolean clientSide){
        Map<Entity,Entity> claims = clientSide ? CLIENT_CLAIMS : SERVER_CLAIMS;
        for(Map.Entry<Entity,Entity> entry : claims.entrySet()){
            Entity target = entry.getKey(), holder = entry.getValue();
            if(!target.isAlive() || holder.isRemoved() || target.level != holder.level)
                continue;

            if(target instanceof ItemEntity item){
                item.setPos(holder.getX(), holder.getY(), holder.getZ());
                item.setDeltaMovement(Vec3.ZERO);
                // Directly add items to the player's inventory when ItemPhysic is installed
                if(!clientSide && holder instanceof Player && CommonUtils.isModLoaded("itemphysic"))
                    playerTouch(item, (Player)holder);
            }else if(!clientSide && target instanceof ExperienceOrb orb && holder instanceof Player player){
                orb.invulnerableTime = 0;
                player.takeXpDelay = 0;
                orb.playerTouch(player);
            }
        }
        claims.clear();
    }

    /**
     * Copied from {@link ItemEntity#playerTouch(Player)}. Use this when ItemPhysic is installed to still pick up items.
     */
    private static void playerTouch(ItemEntity itemEntity, Player player){
        if(!itemEntity.level.isClientSide){
            if(itemEntity.hasPickUpDelay()) return;
            ItemStack itemstack = itemEntity.getItem();
            Item item = itemstack.getItem();
            int i = itemstack.getCount();

            int hook = net.minecraftforge.event.ForgeEventFactory.onItemPickup(itemEntity, player);
            if(hook < 0) return;

            ItemStack copy = itemstack.copy();
            if(!itemEntity.hasPickUpDelay() && (itemEntity.getOwner() == null || itemEntity.lifespan - itemEntity.getAge() <= 200 || itemEntity.getOwner().equals(player.getUUID())) && (hook == 1 || i <= 0 || player.getInventory().add(itemstack))){
                copy.setCount(copy.getCount() - itemstack.getCount());
                ForgeEventFactory.firePlayerItemPickupEvent(player, itemEntity, copy);
                player.take(itemEntity, i);
                if(itemstack.isEmpty()){
                    itemEntity.discard();
                    itemstack.setCount(i);
                }

                player.awardStat(Stats.ITEM_PICKED_UP.get(item), i);
                player.onItemPickup(itemEntity);
            }
        }
    }

    protected abstract boolean canPickupItems(CompoundTag tag);

    protected abstract boolean canPickupStack(CompoundTag tag, ItemStack stack);

    protected abstract boolean canPickupXp(CompoundTag tag);

    protected abstract int getRangeItems(CompoundTag tag);

    protected abstract int getRangeXp(CompoundTag tag);

    @Override
    public boolean isFoil(ItemStack stack){
        return stack.getOrCreateTag().contains("active") && stack.getOrCreateTag().getBoolean("active");
    }

    @Override
    protected void appendItemInformation(ItemStack stack, @Nullable BlockGetter level, Consumer<Component> info, boolean advanced){
        info.accept(this.getTooltip());
    }

    protected abstract Component getTooltip();

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking e){
        if(!e.getPlayer().level.isClientSide && e.getTarget() instanceof ItemEntity && ((ItemEntity)e.getTarget()).getThrower() != null)
            SimpleMagnets.CHANNEL.sendToPlayer(e.getPlayer(), new PacketItemInfo((ItemEntity)e.getTarget()));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e){
        if(e.phase == TickEvent.Phase.END)
            resolveClaims(false);
    }
}
