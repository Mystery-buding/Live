package mystery_buding.live;

import mystery_buding.live.item.void_sword.recipe.LiveRecipes;
import mystery_buding.live.item.void_sword.VoidSwordNetwork;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Live.MODID)
public class Live {

    public static final String MODID = "live";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> VoidSword = ITEMS.register("void_sword", mystery_buding.live.item.void_sword.VoidSword::new);

    //击杀生物给当前最大经验值的50%经验
    public Live() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ITEMS.register(modEventBus);
        LiveTabs.register(modEventBus);
        LiveRecipes.register(modEventBus);

        if (FMLEnvironment.dist.isClient()) {
            mystery_buding.live.client.CosmicClient.init(modEventBus);
        }

        VoidSwordNetwork.register();
    }
}