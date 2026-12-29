package com.supermartijn642.simplemagnets;

import com.supermartijn642.papyrus.api.ConfigSide;
import com.supermartijn642.papyrus.api.ConfigValue;
import com.supermartijn642.papyrus.api.Message;
import com.supermartijn642.papyrus.api.Papyrus;
import com.supermartijn642.papyrus.api.builder.ConfigBuilder;
import com.supermartijn642.papyrus.api.builder.OldValues;
import com.supermartijn642.papyrus.api.type.ValueType;
import com.supermartijn642.papyrus.api.type.ValueTypes;
import com.supermartijn642.papyrus.api.value.Filter;
import com.supermartijn642.papyrus.api.value.IntRangeWithDefault;
import com.supermartijn642.simplemagnets.preview.SimpleMagnetsPreviews;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * Created 1/25/2021 by SuperMartijn642
 */
public class SMConfig {

    public static final int MAX_MAGNET_RANGE = 20;
    public static final int MAX_COIL_RANGE = 10;

    public static final ConfigValue<Filter<Item>> itemRestrictions;
    public static final ConfigValue<Integer> basicMagnetRange;
    public static final ConfigValue<IntRangeWithDefault> advancedMagnetRange;

    public static final ConfigValue<Boolean> playToggleSound;
    public static final ConfigValue<Boolean> showToggleMessage;
    public static final ConfigValue<Boolean> showDemagnetizationArea;

    public static final ConfigValue<IntRangeWithDefault> basicCoilRange;
    public static final ConfigValue<Boolean> basicCoilFilter;
    public static final ConfigValue<IntRangeWithDefault> advancedCoilRange;
    public static final ConfigValue<Boolean> advancedCoilFilter;

    static{
        ConfigBuilder builder = Papyrus.builder("simplemagnets", ConfigSide.COMMON);

        // The previews may only be touched inside the lambdas, as they don't exist on dedicated servers
        builder.push("client").side(ConfigSide.CLIENT);

        playToggleSound = builder.booleanValue("playToggleSound").comment("Should the magnet play a ding sound when turned on or off?").defaultValue(true).live().migrateFrom("Client.playToggleSound")
            .preview(context -> SimpleMagnetsPreviews.toggleSound(context));
        showToggleMessage = builder.booleanValue("showToggleMessage").comment("Should the magnet display a message on screen when turned on or off?").defaultValue(true).live().migrateFrom("Client.showToggleMessage")
            .preview(context -> SimpleMagnetsPreviews.toggleMessage(context));
        showDemagnetizationArea = builder.booleanValue("showDemagnetizationArea").comment("Should the Demagnetization Coil's range be highlighted when looking at it?").defaultValue(true).live().migrateFrom("Client.showDemagnetizationArea")
            .preview(context -> SimpleMagnetsPreviews.coilArea(context));

        builder.pop();

        builder.push("magnets").perWorld().icon(() -> SimpleMagnets.simple_magnet).preview(context -> SimpleMagnetsPreviews.basicMagnet(context));

        itemRestrictions = builder.<Item>filterValue("itemRestrictions", Registries.ITEM).comment("Which items should magnets never pick up? As a whitelist, these are the only items magnets can pick up.").defaultValue(Filter.blacklist(Registries.ITEM)).live()
            .preview(context -> SimpleMagnetsPreviews.itemRestrictions(context));
        basicMagnetRange = builder.intValue("basicMagnetRange").comment("In what range should the Basic Magnet pickup items and xp?").range(1, MAX_MAGNET_RANGE).defaultValue(5).live().migrateFrom("General.basicMagnetRange")
            .description(range -> Message.translatable("config.simplemagnets.magnets.basicMagnetRange.description", "How far the Basic Magnet picks up items and xp. Reaches %1$sx%1$sx%1$s blocks around the player", MagnetItem.getAreaSize(range)))
            .preview(context -> SimpleMagnetsPreviews.basicMagnet(context));
        IntRangeWithDefault advancedMagnetDefault = new IntRangeWithDefault(3, 11, 8);
        advancedMagnetRange = builder.intRangeWithDefaultValue("advancedMagnetRange", 1, MAX_MAGNET_RANGE).comment("What are the minimum and maximum range of the Advanced Magnet, and in what range should a new one pickup items and xp?").defaultValue(advancedMagnetDefault).live()
            .migrateFromKeys(
                List.of("General.advancedMagnetMinRange", "General.advancedMagnetMaxRange", "General.advancedMagnetRange"),
                old -> readOldRange(old, "General.advancedMagnetMinRange", "General.advancedMagnetMaxRange", "General.advancedMagnetRange", advancedMagnetDefault, MAX_MAGNET_RANGE)
            )
            .preview(context -> SimpleMagnetsPreviews.advancedMagnet(context));

        builder.pop();

        builder.push("coils").perWorld().icon(() -> SimpleMagnets.basic_demagnetization_coil);

        String oldCoils = "General.Demagnetization Coils.";
        IntRangeWithDefault basicCoilDefault = new IntRangeWithDefault(1, 3, 2);
        basicCoilRange = builder.intRangeWithDefaultValue("basicCoilRange", 1, MAX_COIL_RANGE).comment("What are the minimum and maximum range of the Basic Demagnetization Coil, and in what range should a new one demagnetize items?").defaultValue(basicCoilDefault).live()
            .migrateFromKeys(
                List.of(oldCoils + "basicCoilMinRange", oldCoils + "basicCoilMaxRange", oldCoils + "basicCoilRange"),
                old -> readOldRange(old, oldCoils + "basicCoilMinRange", oldCoils + "basicCoilMaxRange", oldCoils + "basicCoilRange", basicCoilDefault, MAX_COIL_RANGE)
            )
            .preview(context -> SimpleMagnetsPreviews.basicCoil(context));
        basicCoilFilter = builder.booleanValue("basicCoilFilter").comment("Should the Basic Demagnetization Coil be able to filter items?").defaultValue(false).live().migrateFrom(oldCoils + "basicCoilFilter")
            .preview(context -> SimpleMagnetsPreviews.basicCoil(context));
        IntRangeWithDefault advancedCoilDefault = new IntRangeWithDefault(1, 5, 3);
        advancedCoilRange = builder.intRangeWithDefaultValue("advancedCoilRange", 1, MAX_COIL_RANGE).comment("What are the minimum and maximum range of the Advanced Demagnetization Coil, and in what range should a new one demagnetize items?").defaultValue(advancedCoilDefault).live()
            .migrateFromKeys(
                List.of(oldCoils + "advancedCoilMinRange", oldCoils + "advancedCoilMaxRange", oldCoils + "advancedCoilRange"),
                old -> readOldRange(old, oldCoils + "advancedCoilMinRange", oldCoils + "advancedCoilMaxRange", oldCoils + "advancedCoilRange", advancedCoilDefault, MAX_COIL_RANGE)
            )
            .preview(context -> SimpleMagnetsPreviews.advancedCoil(context));
        advancedCoilFilter = builder.booleanValue("advancedCoilFilter").comment("Should the Advanced Demagnetization Coil be able to filter items?").defaultValue(true).live().migrateFrom(oldCoils + "advancedCoilFilter")
            .preview(context -> SimpleMagnetsPreviews.advancedCoil(context));

        builder.pop();

        builder.build();
    }

    // The released version had a separate number for the minimum, the maximum and the default range
    private static IntRangeWithDefault readOldRange(OldValues old, String minKey, String maxKey, String defaultKey, IntRangeWithDefault fallback, int highest){
        ValueType<Integer> type = ValueTypes.intType(1, highest);
        int max = old.get(maxKey, type, fallback.max());
        // The maximum used to win when the minimum was above it
        int min = Math.min(old.get(minKey, type, fallback.min()), max);
        return new IntRangeWithDefault(min, max, Math.clamp(old.get(defaultKey, type, fallback.defaultValue()), min, max));
    }
}
