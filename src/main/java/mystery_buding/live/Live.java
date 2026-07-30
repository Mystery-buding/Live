package mystery_buding.live;

import mystery_buding.live.effect.LiveEffects;
import mystery_buding.live.entity.LiveEntities;
import mystery_buding.live.item.evernight_requiem.recipe.LiveRecipes;
import mystery_buding.live.barrier.EvernightRequiemAura;
import mystery_buding.live.item.evernight_requiem.EvernightRequiemNetwork;
import mystery_buding.live.wish.WishNetwork;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Live.MODID)
public class Live {

    public static final String MODID = "live";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> EvernightRequiem = ITEMS.register("evernight_requiem", mystery_buding.live.item.evernight_requiem.EvernightRequiem::new);
    public static final RegistryObject<Item> CosmicIngot = ITEMS.register("cosmic_ingot", mystery_buding.live.item.evernight_requiem.tooltip.CosmicIngot::new);
    public static final RegistryObject<Item> CosmicCell = ITEMS.register("cosmic_cells", mystery_buding.live.item.evernight_requiem.tooltip.CosmicCell::new);
    public static final RegistryObject<Item> CosmicDust = ITEMS.register("cosmic_dust", mystery_buding.live.item.evernight_requiem.tooltip.CosmicDust::new);
    public static final RegistryObject<Item> CosmicStick = ITEMS.register("cosmic_stick", mystery_buding.live.item.evernight_requiem.tooltip.CosmicStick::new);

    // 击杀生物给当前总经验值的50%经验
    public Live() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ITEMS.register(modEventBus);
        LiveEffects.MOB_EFFECTS.register(modEventBus);
        LiveTabs.register(modEventBus);
        LiveRecipes.register(modEventBus);
        LiveEntities.ENTITIES.register(modEventBus);

        if (FMLEnvironment.dist.isClient()) {
            mystery_buding.live.client.CosmicClient.init(modEventBus);
        }

        EvernightRequiemNetwork.register();
        WishNetwork.register();
        mystery_buding.live.stat.StatServer.init();

        modEventBus.addListener(this::commonSetup);

        // EvernightRequiem十二面体力场：每 tick 对力场内敌对生物造成 1 点伤害（仅服务端生效）
        MinecraftForge.EVENT_BUS.register(EvernightRequiemAura.class);
    }

    // 【新增代码开始】将结界开关的网络发包注册放进安全队列，防止 Forge 锁定网络通道导致崩溃
    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            mystery_buding.live.network.AuraNetworking.register();
        });
    }
    // 【新增代码结束】
}