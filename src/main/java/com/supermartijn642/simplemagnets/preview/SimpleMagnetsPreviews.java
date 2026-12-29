package com.supermartijn642.simplemagnets.preview;

import com.supermartijn642.core.TextComponents;
import com.supermartijn642.core.registry.Registries;
import com.supermartijn642.papyrus.api.Message;
import com.supermartijn642.papyrus.api.screen.ThemeColour;
import com.supermartijn642.papyrus.api.screen.Widget;
import com.supermartijn642.papyrus.api.screen.preview.PreviewContext;
import com.supermartijn642.papyrus.api.screen.preview.PreviewSound;
import com.supermartijn642.papyrus.api.screen.preview.Previews;
import com.supermartijn642.papyrus.api.value.IntRangeWithDefault;
import com.supermartijn642.simplemagnets.SMConfig;
import com.supermartijn642.simplemagnets.SimpleMagnets;
import com.supermartijn642.simplemagnets.packets.magnet.PacketToggleMagnetMessage;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.function.Supplier;

public class SimpleMagnetsPreviews {

    private static final int HEIGHT = 100;
    static final int ICON_SIZE = 16;
    static final List<Item> SHOWN_ITEMS = List.of(Items.DIAMOND, Items.APPLE, Items.IRON_INGOT, Items.BONE);
    static final Message ON_TEXT = message("simplemagnets.magnets.toggle_message.on");
    static final Message OFF_TEXT = message("simplemagnets.magnets.toggle_message.off");
    private static final Message NOT_PLAYED_TEXT = message("simplemagnets.config_preview.sound.not_played");

    public static Widget basicMagnet(PreviewContext context){
        return areaPreview(new MagnetPreview(context, SimpleMagnets.simple_magnet, basicMagnetRanges(context), false));
    }

    public static Widget advancedMagnet(PreviewContext context){
        return areaPreview(new MagnetPreview(context, SimpleMagnets.advanced_magnet, () -> context.get(SMConfig.advancedMagnetRange), false));
    }

    public static Widget itemRestrictions(PreviewContext context){
        return areaPreview(new MagnetPreview(context, SimpleMagnets.simple_magnet, basicMagnetRanges(context), true));
    }

    public static Widget basicCoil(PreviewContext context){
        return areaPreview(new CoilPreview(context, SimpleMagnets.basic_demagnetization_coil, () -> context.get(SMConfig.basicCoilRange), SMConfig.basicCoilFilter));
    }

    public static Widget advancedCoil(PreviewContext context){
        return areaPreview(new CoilPreview(context, SimpleMagnets.advanced_demagnetization_coil, () -> context.get(SMConfig.advancedCoilRange), SMConfig.advancedCoilFilter));
    }

    public static Widget toggleSound(PreviewContext context){
        Widget sounds = Previews.sound(
            magnetSound(ON_TEXT, PacketToggleMagnetMessage.ON_SOUND_PITCH),
            magnetSound(OFF_TEXT, PacketToggleMagnetMessage.OFF_SOUND_PITCH)
        );
        return Previews.captioned(sounds, () -> context.get(SMConfig.playToggleSound) ? null : NOT_PLAYED_TEXT);
    }

    public static Widget toggleMessage(PreviewContext context){
        return Previews.draw(ToggleMessagePreview.PREFERRED_HEIGHT, new ToggleMessagePreview(context));
    }

    public static Widget coilArea(PreviewContext context){
        Message caption = message(SimpleMagnets.basic_demagnetization_coil.getDescriptionId());
        Widget animation = Previews.animated(HEIGHT, CoilAreaPreview.CYCLE_DURATION, CoilAreaPreview.STILL_MOMENT, new CoilAreaPreview(context));
        return Previews.captioned(animation, () -> caption);
    }

    private static Widget areaPreview(AreaPreview painter){
        return Previews.captioned(Previews.draw(HEIGHT, painter), painter::getCaption);
    }

    // Players can't choose the range of the Basic Magnet
    private static Supplier<IntRangeWithDefault> basicMagnetRanges(PreviewContext context){
        return () -> {
            int range = context.get(SMConfig.basicMagnetRange);
            return new IntRangeWithDefault(range, range, range);
        };
    }

    private static PreviewSound magnetSound(Message name, float pitch){
        return PreviewSound.of(name, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS)
            .volume(() -> PacketToggleMagnetMessage.SOUND_VOLUME)
            .pitch(() -> pitch);
    }

    // The English texts are in the language generator
    static Message message(String translationKey, Object... arguments){
        return Message.translatable(translationKey, translationKey, arguments);
    }

    // Items only have their default components once a world is loaded
    static ItemStack createStack(ItemLike itemLike){
        Item item = itemLike.asItem();
        if(BuiltInRegistries.ITEM.wrapAsHolder(item).areComponentsBound())
            return new ItemStack(item);
        DataComponentMap components = DataComponentMap.builder()
            .set(DataComponents.ITEM_MODEL, Registries.ITEMS.getIdentifier(item))
            .set(DataComponents.ITEM_NAME, TextComponents.translation(item.getDescriptionId()).get())
            .build();
        return new ItemStack(Holder.direct(item, components), 1);
    }

    static int translucent(ThemeColour color, int alpha){
        return color.argb() & 0xffffff | alpha << 24;
    }
}
