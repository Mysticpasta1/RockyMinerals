package com.mystic.rockyminerals.dynamicpack;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mystic.rockyminerals.RockyMineral;
import com.mystic.rockyminerals.configs.RockyMineralConfigs;
import net.mehvahdjukaar.moonlight.api.resources.ResType;
import net.mehvahdjukaar.moonlight.api.resources.StaticResource;
import net.mehvahdjukaar.moonlight.api.resources.pack.DynServerResourcesGenerator;
import net.mehvahdjukaar.moonlight.api.resources.pack.DynamicDataPack;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceGenTask;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceSink;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ServerDynamicResourcesHandler extends DynServerResourcesGenerator {
    public static final ServerDynamicResourcesHandler INSTANCE = new ServerDynamicResourcesHandler();

    protected ServerDynamicResourcesHandler() {
        super(new DynamicDataPack(RockyMineral.res("generated_pack")));
    }

    @Override
    public Logger getLogger() {
        return RockyMineral.LOGGER;
    }

    @Override
    public void regenerateDynamicAssets(Consumer<ResourceGenTask> executor) {
        // Overwrite the shipped placed/configured feature files with the values from the config.
        for (RockyMineralConfigs.OreRarity ore : RockyMineralConfigs.OreRarity.ALL) {
            executor.accept((manager, sink) -> {
                try {
                    applyRarity(manager, sink, ore);
                } catch (Exception e) {
                    RockyMineral.LOGGER.error("Could not apply worldgen rarity for {}", ore.name(), e);
                }
            });
        }
    }

    private void applyRarity(ResourceManager manager, ResourceSink sink, RockyMineralConfigs.OreRarity ore) {
        int veinsPerChunk = get(RockyMineralConfigs.ORE_VEINS_PER_CHUNK, ore.name(), ore.defaultVeinsPerChunk());
        int veinSize = get(RockyMineralConfigs.ORE_VEIN_SIZE, ore.name(), ore.defaultVeinSize());

        if (veinsPerChunk != ore.defaultVeinsPerChunk()) {
            ResourceLocation file = RockyMineral.res("worldgen/placed_feature/" + ore.name() + "_placed.json");
            JsonObject json = StaticResource.getOrThrow(manager, file).toJson();
            JsonArray placement = json.getAsJsonArray("placement");
            for (JsonElement element : placement) {
                JsonObject modifier = element.getAsJsonObject();
                if (modifier.has("type") && "minecraft:count".equals(modifier.get("type").getAsString())) {
                    modifier.addProperty("count", veinsPerChunk);
                    break;
                }
            }
            sink.addJson(RockyMineral.res("worldgen/placed_feature/" + ore.name() + "_placed"),
                    json, ResType.JSON);
        }

        if (veinSize != ore.defaultVeinSize()) {
            ResourceLocation file = RockyMineral.res("worldgen/configured_feature/" + ore.name() + "_configured.json");
            JsonObject json = StaticResource.getOrThrow(manager, file).toJson();
            JsonObject config = json.getAsJsonObject("config");
            if (config != null) {
                config.addProperty("size", veinSize);
            }
            sink.addJson(RockyMineral.res("worldgen/configured_feature/" + ore.name() + "_configured"),
                    json, ResType.JSON);
        }
    }

    private static int get(Map<String, Supplier<Integer>> values, String name, int fallback) {
        Supplier<Integer> value = values.get(name);
        return value == null ? fallback : value.get();
    }
}
