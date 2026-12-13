package net.blzinite.crate;

import net.blzinite.crate.data.CrateManager;
import net.blzinite.crate.data.CrateTextures;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.Map;

@EventBusSubscriber
public final class CrateManagerHolder {
    private static final CrateManager INSTANCE = new CrateManager();

    private static Map<Item, ResourceLocation> clientTextures = Map.of();

    private CrateManagerHolder() {}

    public static ResourceLocation getClientTexture(Item item) {
        return clientTextures.get(item);
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(CrateTextures.TYPE, CrateTextures.CODEC,
                (payload, context) -> clientTextures = payload.textures());
    }

    @SubscribeEvent
    public static void syncTextures(OnDatapackSyncEvent event) {
        CrateTextures packet = INSTANCE.getTextures();
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, packet));
    }

    public static CrateManager get() {
        return INSTANCE;
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(CrateManagerHolder.get());
    }
}
