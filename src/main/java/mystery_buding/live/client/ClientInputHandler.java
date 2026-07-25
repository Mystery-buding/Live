package mystery_buding.live.client;

import mystery_buding.live.Live;
import mystery_buding.live.barrier.network.ToggleDomainPacket;
import mystery_buding.live.network.AuraNetworking;
import mystery_buding.live.starshower.network.ToggleMeteorPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Live.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientInputHandler {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        // 只把“切换请求”发给服务端，由服务端作为唯一真相来源完成 toggle，
        // 再通过 SyncDomainPacket 把新状态同步回客户端（含单机：共享同一静态 Map，只 toggle 一次）。
        while (AuraKeyBindings.TOGGLE_DOMAIN_KEY.consumeClick()) {
            AuraNetworking.INSTANCE.sendToServer(new ToggleDomainPacket());
        }
        // Shift+T：切换陨石雨（服务端 toggle，无需回包）
        while (AuraKeyBindings.TOGGLE_METEOR_KEY.consumeClick()) {
            AuraNetworking.INSTANCE.sendToServer(new ToggleMeteorPacket());
        }
    }
}
