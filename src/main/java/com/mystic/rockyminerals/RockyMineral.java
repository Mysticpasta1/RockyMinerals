package com.mystic.rockyminerals;

import com.mystic.rockyminerals.api.intergration.CompatBlockType;
import com.mystic.rockyminerals.api.set.mineral.MineralTypeRegistry;
import com.mystic.rockyminerals.api.set.stone.StoneTypeRegistry;
import com.mystic.rockyminerals.compat.projecte.ProjectECompat;
import com.mystic.rockyminerals.configs.RockyMineralConfigs;
import com.mystic.rockyminerals.datagen.MineralProviders;
import com.mystic.rockyminerals.dynamicpack.ClientDynamicResourcesHandler;
import com.mystic.rockyminerals.dynamicpack.ServerDynamicResourcesHandler;
import com.mystic.rockyminerals.registry.Init;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.set.BlockSetAPI;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


@Mod(RockyMineral.MOD_ID)
public class RockyMineral {
    public static final String MOD_ID = "rockyminerals";
    public static final Logger LOGGER = LogManager.getLogger("Rocky Minerals");

    public RockyMineral(FMLJavaModLoadingContext context) {
        var bus = context.getModEventBus();
        Init.init(bus);
        MineralProviders.init(bus);
        RockyMineralConfigs.init();
        BlockSetAPI.registerBlockSetDefinition(StoneTypeRegistry.INSTANCE);
        BlockSetAPI.registerBlockSetDefinition(MineralTypeRegistry.INSTANCE);
        CompatBlockType.init();
        if (ModList.get().isLoaded("projecte")) {
            context.getModEventBus().addListener(ProjectECompat::init);
        }

        ServerDynamicResourcesHandler.INSTANCE.register();

        if (PlatHelper.getPhysicalSide().isClient()) {
            ClientDynamicResourcesHandler.getInstance().register();
        }
    }

    public static ResourceLocation res(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
