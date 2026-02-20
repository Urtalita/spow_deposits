package com.Portality.spow_deposits;

import com.Portality.spow_deposits.AntiXray.NetworkHandler;
import com.Portality.spow_deposits.deposits.*;
import com.Portality.spow_deposits.locator.*;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import net.minecraft.world.item.Item;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(Spow_deposits.MODID)
public class Spow_deposits {

    // Define mod id in a common place for everything to reference
    public static final String MODID = "spow_deposits";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<StructurePieceType> PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, MODID);

    public static final RegistryObject<StructurePieceType> DEPOSIT_PIECE =
            PIECE_TYPES.register("my_vein_piece", () -> DepositPiece::new);

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, MODID);

    public static final RegistryObject<StructureType<DepositVeinStructure>> DEPOSIT_STRUCTURE_TYPE =
            STRUCTURE_TYPES.register("deposit_structure", () -> () -> DepositVeinStructure.CODEC);

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> LOCATOR = ITEMS.register("locator",
            () -> new LocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant()));

    public static final RegistryObject<Item> LOCATOR_OFF = ITEMS.register("locator_off",
            () -> new LocatorOffItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant()));

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MODID);

    public static final RegistryObject<SimpleParticleType> LOCATOR_PARTICLES =
            PARTICLE_TYPES.register("locator_particles", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> ITEM_PARTICLES =
            PARTICLE_TYPES.register("item_icon_particles", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> PlAYER_PARTICLES =
            PARTICLE_TYPES.register("player_particles", () -> new SimpleParticleType(true));

    public Spow_deposits() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        STRUCTURE_TYPES.register(modEventBus);
        PIECE_TYPES.register(modEventBus);
        NetworkHandler.register();
        ITEMS.register(modEventBus);
        PARTICLE_TYPES.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);

    }

    @SubscribeEvent
    public void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(LOCATOR.get());
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Command.command);
        dispatcher.register(Command.antiXray);
        dispatcher.register(Command.antiXray2);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event){
        SpawnDepositHandler.onTick(event);

        //if(event.getServer().overworld().getGameTime() % 10 == 0) DepositStorage.playerIndication(event);
    }

    @SubscribeEvent
    public void onServerStarting(ServerAboutToStartEvent event) {
        ServerLevel level = event.getServer().overworld();
        if(level == null){return;}
        DimensionDataStorage storage = level.getDataStorage();

        DepositCommandData data = storage.computeIfAbsent(
                DepositCommandData::load,
                DepositCommandData::new,
                "spow_deposits_data"
        );
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void registerParticleProvider(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(LOCATOR_PARTICLES.get(), LocatorParticle.Provider::new);
            event.registerSpriteSet(ITEM_PARTICLES.get(), ItemIconParticle.Provider::new);
            event.registerSpriteSet(PlAYER_PARTICLES.get(), PlayerParticle.Provider::new);
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay().id().equals(VanillaGuiOverlay.SPYGLASS.id())) {
            LocatorGuiHandler.onRenderOverlay(event);
        }
    }
}
