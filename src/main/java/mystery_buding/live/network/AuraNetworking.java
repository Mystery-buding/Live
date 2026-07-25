package mystery_buding.live.network;

import mystery_buding.live.Live;
import mystery_buding.live.barrier.network.SyncDomainPacket;
import mystery_buding.live.barrier.network.ToggleDomainPacket;
import mystery_buding.live.starshower.network.ToggleMeteorPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class AuraNetworking {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Live.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;
    private static int id() {
        return packetId++;
    }

    public static void register() {
        INSTANCE.registerMessage(id(), ToggleDomainPacket.class,
                ToggleDomainPacket::encode,
                ToggleDomainPacket::decode,
                ToggleDomainPacket::handle);
        INSTANCE.registerMessage(id(), SyncDomainPacket.class,
                SyncDomainPacket::encode,
                SyncDomainPacket::decode,
                SyncDomainPacket::handle);
        INSTANCE.registerMessage(id(), ToggleMeteorPacket.class,
                ToggleMeteorPacket::encode,
                ToggleMeteorPacket::decode,
                ToggleMeteorPacket::handle);
        // 陨石雨已改为实体（MeteorEntity），位置同步走原版实体同步，不再需要手动网络包。
    }
}