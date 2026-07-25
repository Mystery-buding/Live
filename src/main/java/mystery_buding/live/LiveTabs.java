package mystery_buding.live;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class LiveTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "live");

    public static final RegistryObject<CreativeModeTab> LIVE_TAB = CREATIVE_MODE_TABS.register("live_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> Live.VoidSword.get().getDefaultInstance())
                    .title(Component.translatable("creativetab.live_tab"))
                    .displayItems((parameters, output) -> {
                        output.accept(Live.VoidSword.get());
                        output.accept(Live.VoidIngot.get());
                        output.accept(Live.CosmicCell.get());
                    })
                    .build()
    );

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}