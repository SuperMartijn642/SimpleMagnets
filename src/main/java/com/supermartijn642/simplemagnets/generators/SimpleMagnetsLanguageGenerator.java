package com.supermartijn642.simplemagnets.generators;

import com.supermartijn642.core.generator.LanguageGenerator;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.simplemagnets.SimpleMagnets;

/**
 * Created 14/09/2022 by SuperMartijn642
 */
public class SimpleMagnetsLanguageGenerator extends LanguageGenerator {

    public SimpleMagnetsLanguageGenerator(ResourceCache cache){
        super("simplemagnets", cache, "en_us");
    }

    @Override
    public void generate(){
        // Item group
        this.itemGroup(SimpleMagnets.GROUP, "Simple Magnets");

        // Magnets
        this.item(SimpleMagnets.simple_magnet, "Magnet");
        this.item(SimpleMagnets.advanced_magnet, "Advanced Magnet");
        this.translation("simplemagnets.basicmagnet.info", "Can pick up items and xp up to %d blocks away when activated");
        this.translation("simplemagnets.advancedmagnet.info", "Can pick up items and xp up to %d blocks away when activated, items can be filtered");
        this.translation("simplemagnets.magnets.toggle_message", "Magnet:");
        this.translation("simplemagnets.magnets.toggle_message.on", "On");
        this.translation("simplemagnets.magnets.toggle_message.off", "Off");

        // Demagnetization coils
        this.block(SimpleMagnets.basic_demagnetization_coil, "Demagnetization Coil");
        this.block(SimpleMagnets.advanced_demagnetization_coil, "Advanced Demagnetization Coil");
        this.translation("simplemagnets.demagnetization_coil.info.no_filter", "Prevents items up to %d blocks away from being attracted by magnets");
        this.translation("simplemagnets.demagnetization_coil.info.filtered", "Prevents items up to %d blocks away from being attracted by magnets, items can be filtered");

        // Magnet screen
        this.translation("simplemagnets.gui.magnet.title", "Advanced Magnet");
        this.translation("simplemagnets.gui.magnet.items", "Items");
        this.translation("simplemagnets.gui.magnet.xp", "Experience");
        this.translation("simplemagnets.gui.magnet.filter", "Item Filter");
        this.translation("simplemagnets.gui.magnet.items.on", "On");
        this.translation("simplemagnets.gui.magnet.items.off", "Off");
        this.translation("simplemagnets.gui.magnet.items.increase", "Increase Range");
        this.translation("simplemagnets.gui.magnet.items.decrease", "Decrease Range");
        this.translation("simplemagnets.gui.magnet.items.range", "Range (%1$dx%1$dx%1$d Blocks)");
        this.translation("simplemagnets.gui.magnet.xp.on", "On");
        this.translation("simplemagnets.gui.magnet.xp.off", "Off");
        this.translation("simplemagnets.gui.magnet.xp.increase", "Increase Range");
        this.translation("simplemagnets.gui.magnet.xp.decrease", "Decrease Range");
        this.translation("simplemagnets.gui.magnet.xp.range", "Range (%1$dx%1$dx%1$d Blocks)");
        this.translation("simplemagnets.gui.magnet.whitelist.on", "Whitelist");
        this.translation("simplemagnets.gui.magnet.whitelist.off", "Blacklist");

        // Demagnetization coil screen
        this.translation("simplemagnets.gui.demagnetization_coil.durability.on", "Match NBT");
        this.translation("simplemagnets.gui.demagnetization_coil.durability.off", "Ignore NBT");
        this.translation("simplemagnets.gui.demagnetization_coil.range.increase", "Increase Range");
        this.translation("simplemagnets.gui.demagnetization_coil.range.decrease", "Decrease Range");
        this.translation("simplemagnets.gui.demagnetization_coil.range", "Range (%1$dx%1$dx%1$d Blocks)");
        this.translation("simplemagnets.gui.demagnetization_coil.show_range", "Highlight area: %s");
        this.translation("simplemagnets.gui.demagnetization_coil.show_range.on", "True");
        this.translation("simplemagnets.gui.demagnetization_coil.show_range.off", "False");

        // Toggle key
        this.translation("simplemagnets.keys.category", "Simple Magnets");
        this.translation("simplemagnets.keys.toggle", "Toggle Magnet");

        // Config
        this.translation("config.simplemagnets.client", "Client");
        this.translation("config.simplemagnets.client.tooltip", "Sounds, messages and highlights, only for you");
        this.translation("config.simplemagnets.client.playToggleSound", "Toggle sound");
        this.translation("config.simplemagnets.client.playToggleSound.tooltip", "Plays a ding sound when a magnet is turned on or off");
        this.translation("config.simplemagnets.client.showToggleMessage", "Toggle message");
        this.translation("config.simplemagnets.client.showToggleMessage.tooltip", "Shows a message on screen when a magnet is turned on or off");
        this.translation("config.simplemagnets.client.showDemagnetizationArea", "Show coil area");
        this.translation("config.simplemagnets.client.showDemagnetizationArea.tooltip", "Highlights the area of a demagnetization coil while you look at it. The highlight that is turned on in a coil's own screen always shows");
        this.translation("config.simplemagnets.magnets", "Magnets");
        this.translation("config.simplemagnets.magnets.tooltip", "What magnets pick up and how far they reach");
        this.translation("config.simplemagnets.magnets.itemRestrictions", "Item restrictions");
        this.translation("config.simplemagnets.magnets.itemRestrictions.tooltip", "Items that no magnet can ever pick up, or the only items magnets can pick up. Applies to every magnet of every player, on top of the filter in an Advanced Magnet. Xp isn't affected");
        this.translation("config.simplemagnets.magnets.basicMagnetRange", "Basic Magnet range");
        this.translation("config.simplemagnets.magnets.basicMagnetRange.description", "How far the Basic Magnet picks up items and xp. Reaches %1$sx%1$sx%1$s blocks around the player");
        this.translation("config.simplemagnets.magnets.advancedMagnetRange", "Advanced Magnet range");
        this.translation("config.simplemagnets.magnets.advancedMagnetRange.tooltip", "The smallest and largest range players can choose, and the range a new Advanced Magnet starts with");
        this.translation("config.simplemagnets.coils", "Coils");
        this.translation("config.simplemagnets.coils.tooltip", "Demagnetization coils keep magnets from picking up items around them");
        this.translation("config.simplemagnets.coils.basicCoilRange", "Basic coil range");
        this.translation("config.simplemagnets.coils.basicCoilRange.tooltip", "The smallest and largest range players can choose, and the range a newly placed basic coil starts with");
        this.translation("config.simplemagnets.coils.basicCoilFilter", "Basic coil has a filter");
        this.translation("config.simplemagnets.coils.basicCoilFilter.tooltip", "Lets players choose which items a basic coil holds");
        this.translation("config.simplemagnets.coils.advancedCoilRange", "Advanced coil range");
        this.translation("config.simplemagnets.coils.advancedCoilRange.tooltip", "The smallest and largest range players can choose, and the range a newly placed advanced coil starts with");
        this.translation("config.simplemagnets.coils.advancedCoilFilter", "Advanced coil has a filter");
        this.translation("config.simplemagnets.coils.advancedCoilFilter.tooltip", "Lets players choose which items an advanced coil holds");
        this.translation("simplemagnets.config_preview.size", "%1$sx%1$sx%1$s blocks");
        this.translation("simplemagnets.config_preview.sizes", "Smallest %1$s, starts at %2$s, largest %3$s blocks wide");
        this.translation("simplemagnets.config_preview.tags", "Tags show in a world");
        this.translation("simplemagnets.config_preview.sound.not_played", "Not played");
    }
}
