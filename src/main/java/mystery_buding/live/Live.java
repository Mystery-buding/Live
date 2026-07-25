package mystery_buding.live;

import mystery_buding.live.effect.LiveEffects;
import mystery_buding.live.entity.LiveEntities;
import mystery_buding.live.item.void_sword.recipe.LiveRecipes;
import mystery_buding.live.barrier.VoidSwordAura;
import mystery_buding.live.item.void_sword.VoidSwordNetwork;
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

    public static final RegistryObject<Item> VoidSword = ITEMS.register("requiem_of_the_evernight", mystery_buding.live.item.void_sword.VoidSword::new);
    public static final RegistryObject<Item> VoidIngot = ITEMS.register("void_ingot", mystery_buding.live.item.VoidIngot::new);
    public static final RegistryObject<Item> CosmicCell = ITEMS.register("cosmic_cells", mystery_buding.live.item.CosmicCell::new);

    //击杀生物给当前最大经验值的50%经验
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

        VoidSwordNetwork.register();
        WishNetwork.register();
        mystery_buding.live.stat.StatServer.init();

        // 【新增代码开始】注册 CommonSetup 事件，用于初始化网络等跨端基础内容
        modEventBus.addListener(this::commonSetup);

        // 虚空之剑十二面体力场：每 tick 对力场内敌对生物造成 1 点伤害（仅服务端生效）
        MinecraftForge.EVENT_BUS.register(VoidSwordAura.class);
    }

    // 【新增代码开始】将结界开关的网络发包注册放进安全队列，防止 Forge 锁定网络通道导致崩溃
    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            mystery_buding.live.network.AuraNetworking.register();
        });
    }
    // 【新增代码结束】
}