package com.mystic.rockyminerals.configs;

import com.mystic.rockyminerals.RockyMineral;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigBuilder;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigSpec;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

//loaded after registry
public class RockyMineralConfigs {

    public static ConfigSpec SPEC;
    public static ConfigSpec CLIENT_SPED;

    public static final Supplier<Boolean> DEPEND_ON_PACKS;
    public static final Supplier<Boolean> GENERATE_DYNAMIC_CLIENT;
    public static final Supplier<Boolean> GENERATE_DYNAMIC_SERVER;
    public static final Supplier<Boolean> DEBUG_RESOURCES;

    /**
     * Veins per chunk for each rock/mineral, keyed by the worldgen feature name.
     */
    public static final Map<String, Supplier<Integer>> ORE_VEINS_PER_CHUNK = new LinkedHashMap<>();
    /**
     * Blocks per vein for each rock/mineral, keyed by the worldgen feature name.
     */
    public static final Map<String, Supplier<Integer>> ORE_VEIN_SIZE = new LinkedHashMap<>();

    public static void init() {}

    static {

        if(PlatHelper.getPhysicalSide().isClient()) {
            ConfigBuilder builder = ConfigBuilder.create(RockyMineral.MOD_ID, ConfigType.CLIENT);
            builder.push("general");
            GENERATE_DYNAMIC_CLIENT = builder.comment("Enables the generation of dynamic assets. This is required for the mod to work properly. Turn off if you chose to add all the generated assets via datapack manually. This can speedup boot times for modpacks. Note that the generated assets will depend on loaded datapacks")
                    .define("generate_dynamic_assets", true);
            builder.pop();
            CLIENT_SPED = builder.buildAndRegister();
            CLIENT_SPED.loadFromFile(); //manually load early
        } else{
            GENERATE_DYNAMIC_CLIENT = () -> false;
        }

        ConfigBuilder builder = ConfigBuilder.create(RockyMineral.MOD_ID, ConfigType.COMMON);

        builder.push("general");
        GENERATE_DYNAMIC_SERVER = builder.comment("Enables the generation of dynamic assets. This is required for the mod to work properly. Turn off if you chose to add all the generated assets via datapack manually. This can speedup boot times for modpacks. Note that the generated assets will depend on loaded datapacks")
                .define("generate_dynamic_assets", true);
        DEPEND_ON_PACKS = builder.comment("Makes dynamic assets that are generated depend on loaded resource packs. Turn off to make them just use vanilla assets")
                .define("assets_depend_on_loaded_packs", true);
        DEBUG_RESOURCES = builder.comment("Creates a debug folder inside your instance directory where all the dynamically generated resources will be saved")
                .define("save_debug_resources", false);
        builder.pop();

        builder.push("worldgen");
        builder.comment("Controls how common each rock and mineral is. Lower values make a material rarer.");
        for (OreRarity ore : OreRarity.ALL) {
            builder.push(ore.name());
            ORE_VEINS_PER_CHUNK.put(ore.name(), builder
                    .comment("Number of veins per chunk. Set to 0 to disable generation.")
                    .worldReload()
                    .define("veins_per_chunk", ore.defaultVeinsPerChunk(), 0, 100));
            ORE_VEIN_SIZE.put(ore.name(), builder
                    .comment("Maximum number of blocks in a single vein.")
                    .worldReload()
                    .define("vein_size", ore.defaultVeinSize(), 1, 128));
            builder.pop();
        }
        builder.pop();

        SPEC = builder.buildAndRegister();

        SPEC.loadFromFile(); //manually load early
    }

    /**
     * Defaults mirror the worldgen JSONs in data/rockyminerals/worldgen.
     */
    public record OreRarity(String name, int defaultVeinsPerChunk, int defaultVeinSize) {
        public static final List<OreRarity> ALL = List.of(
                // Rocks
                new OreRarity("marble", 2, 30),
                new OreRarity("crystallized_marble", 2, 25),
                new OreRarity("jadeite", 2, 20),
                new OreRarity("saltstone", 2, 35),
                new OreRarity("duskmire", 15, 35),
                new OreRarity("pumice", 2, 35),
                new OreRarity("rhyolite", 2, 64),
                new OreRarity("worn_granite", 2, 64),
                new OreRarity("terra_rossa", 2, 64),
                // Minerals
                new OreRarity("anhydrite", 2, 35),
                new OreRarity("olivine", 2, 35),
                new OreRarity("blue_calcite", 2, 35),
                new OreRarity("halite", 2, 35),
                new OreRarity("opal", 2, 35)
        );
    }

}
