package dev.ftb.mods.ftblibrary.platform.forge;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLEventChannel;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import dev.ftb.mods.ftblibrary.platform.Env;
import dev.ftb.mods.ftblibrary.platform.network.NetworkRegistry;
import dev.ftb.mods.ftblibrary.platform.network.Networking;
import dev.ftb.mods.ftblibrary.platform.network.PacketContext;
import io.netty.buffer.Unpooled;

/**
 * Payloads over FML event channels: one channel per payload namespace ("ftbteams", ...; 1.7.10 limits channel names to
 * 20 characters), each packet starting with its full type id, so the two sides need not register in the same order.
 * Packets arrive on the network thread and are decoded there; handlers run on the game thread.
 * <p>
 * Client to server packets must stay under 32 KiB (1.7.10's C17 limit); server to client ones may reach 2 MiB.
 */
public final class ForgeNetworking implements Networking, NetworkRegistry {

    private static final Logger LOGGER = LogManager.getLogger("FTB Library network");
    private static final int MAX_CLIENT_TO_SERVER = 32766;

    private final Map<String, FMLEventChannel> channels = new ConcurrentHashMap<>();
    private final Map<String, Registration<?>> serverToClient = new ConcurrentHashMap<>();
    private final Map<String, Registration<?>> clientToServer = new ConcurrentHashMap<>();

    private record Registration<T extends CustomPacketPayload> (CustomPacketPayload.Type<T> type,
        StreamCodec<? super FriendlyByteBuf, T> codec, PacketHandler<T> handler) {}

    @Override
    public NetworkRegistry registry() {
        return this;
    }

    @Override
    public <T extends CustomPacketPayload> void serverToClient(CustomPacketPayload.Type<T> type,
        StreamCodec<? super FriendlyByteBuf, T> codec, PacketHandler<T> handler) {
        serverToClient.put(
            type.id()
                .toString(),
            new Registration<>(type, codec, handler));
        channel(type);
    }

    @Override
    public <T extends CustomPacketPayload> void clientToServer(CustomPacketPayload.Type<T> type,
        StreamCodec<? super FriendlyByteBuf, T> codec, PacketHandler<T> handler) {
        clientToServer.put(
            type.id()
                .toString(),
            new Registration<>(type, codec, handler));
        channel(type);
    }

    private FMLEventChannel channel(CustomPacketPayload.Type<?> type) {
        return channel(
            type.id()
                .getResourceDomain());
    }

    private FMLEventChannel channel(String namespace) {
        return channels.computeIfAbsent(namespace, name -> {
            if (name.length() > 20) {
                throw new IllegalArgumentException("Channel name longer than 20 characters: " + name);
            }
            FMLEventChannel channel = cpw.mods.fml.common.network.NetworkRegistry.INSTANCE.newEventDrivenChannel(name);
            channel.register(this);
            return channel;
        });
    }

    @SuppressWarnings("unchecked")
    private <T extends CustomPacketPayload> FMLProxyPacket encode(T payload, Map<String, Registration<?>> table) {
        String id = payload.type()
            .id()
            .toString();
        Registration<T> registration = (Registration<T>) table.get(id);
        if (registration == null) {
            throw new IllegalStateException("Unregistered payload type " + id);
        }
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeUtf(id);
        registration.codec()
            .encode(buf, payload);
        return new FMLProxyPacket(
            buf,
            payload.type()
                .id()
                .getResourceDomain());
    }

    @Override
    public void sendToPlayer(EntityPlayerMP player, CustomPacketPayload payload) {
        FMLProxyPacket packet = encode(payload, serverToClient);
        channel(payload.type()).sendTo(packet, player);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        FMLProxyPacket packet = encode(payload, clientToServer);
        if (packet.payload()
            .readableBytes() > MAX_CLIENT_TO_SERVER) {
            throw new IllegalStateException(
                "Payload " + payload.type()
                    .id()
                    + " is "
                    + packet.payload()
                        .readableBytes()
                    + " bytes; 1.7.10 allows "
                    + MAX_CLIENT_TO_SERVER
                    + " to the server");
        }
        channel(payload.type()).sendToServer(packet);
    }

    private <T extends CustomPacketPayload> Runnable decode(FMLProxyPacket packet, Map<String, Registration<?>> table,
        PacketContext context) {
        FriendlyByteBuf buf = new FriendlyByteBuf(packet.payload());
        String id = buf.readUtf();
        @SuppressWarnings("unchecked")
        Registration<T> registration = (Registration<T>) table.get(id);
        if (registration == null) {
            LOGGER.warn("Ignoring unknown payload {} on channel {}", id, packet.channel());
            return null;
        }
        T payload = registration.codec()
            .decode(buf);
        return () -> {
            try {
                registration.handler()
                    .handle(payload, context);
            } catch (RuntimeException e) {
                LOGGER.error("Error handling payload {}", id, e);
            }
        };
    }

    @SubscribeEvent
    public void onServerPacket(FMLNetworkEvent.ServerCustomPacketEvent event) {
        EntityPlayerMP player = ((NetHandlerPlayServer) event.handler).playerEntity;
        Runnable task = decode(event.packet, clientToServer, new PacketContext() {

            @Override
            public EntityPlayer player() {
                return player;
            }

            @Override
            public Env env() {
                return Env.SERVER;
            }

            @Override
            public void reply(CustomPacketPayload payload) {
                sendToPlayer(player, payload);
            }
        });
        if (task != null) {
            ServerTasks.schedule(task);
        }
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onClientPacket(FMLNetworkEvent.ClientCustomPacketEvent event) {
        Runnable task = decode(event.packet, serverToClient, new PacketContext() {

            @Override
            public EntityPlayer player() {
                return Minecraft.getMinecraft().thePlayer;
            }

            @Override
            public Env env() {
                return Env.CLIENT;
            }

            @Override
            public void reply(CustomPacketPayload payload) {
                sendToServer(payload);
            }
        });
        if (task != null) {
            Minecraft.getMinecraft()
                .func_152344_a(task);
        }
    }
}
