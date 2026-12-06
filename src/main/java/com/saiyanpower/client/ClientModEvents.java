package com.saiyanpower.client;

import com.saiyanpower.SaiyanMod;
import com.saiyanpower.entity.ModEntities;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SaiyanMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent e) {
        e.register(Keys.MENU);
        e.register(Keys.SSJ);
        e.register(Keys.SSJ3);
        e.register(Keys.BARRAGE);
        e.register(Keys.SSJ4);
        e.register(Keys.DRAGON_FIST);
        e.register(Keys.METEOR);
        e.register(Keys.KAIOKEN);
        e.register(Keys.KAMEHAMEHA);
        e.register(Keys.KI_BLAST);
        e.register(Keys.GENKIDAMA);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.KI_BLAST.get(), KiBlastRenderer::new);
        e.registerEntityRenderer(ModEntities.GENKIDAMA.get(), GenkidamaRenderer::new);
        e.registerEntityRenderer(ModEntities.KAMEHAMEHA.get(), KamehamehaRenderer::new);
        e.registerEntityRenderer(ModEntities.DRAGON_FIST.get(), DragonFistRenderer::new);
        e.registerEntityRenderer(ModEntities.METEOR.get(), MeteorRenderer::new);
        e.registerEntityRenderer(ModEntities.MEGA_GENKIDAMA.get(), MegaGenkidamaRenderer::new);
        e.registerEntityRenderer(ModEntities.PUNCH_BARRAGE.get(), PunchBarrageRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(HairModel.LAYER, HairModel::createLayer);
        e.registerLayerDefinition(Ssj4Model.LAYER, Ssj4Model::createLayer);
        e.registerLayerDefinition(Ssj3Model.LAYER, Ssj3Model::createLayer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers e) {
        PlayerRenderer def = e.getSkin("default");
        if (def != null) def.addLayer(new SaiyanHairLayer(def, e.getEntityModels()));
        PlayerRenderer slim = e.getSkin("slim");
        if (slim != null) slim.addLayer(new SaiyanHairLayer(slim, e.getEntityModels()));
    }
}
