package com.electra.mod;

import com.electra.mod.block.ElectricLampBlock;
import com.electra.mod.client.ArmorEnergyHud;
import com.electra.mod.client.ElectraArmorModels;
import com.electra.mod.client.ElectricLampRenderer;
import com.electra.mod.client.FluidPumpRenderer;
import com.electra.mod.client.FluidReservoirRenderer;
import com.electra.mod.client.IronPipeRenderer;
import com.electra.mod.client.LightningCollectorRenderer;
import com.electra.mod.client.RadialMenuClient;
import com.electra.mod.client.RedstoneDynamoRenderer;
import com.electra.mod.client.SilhouetteSpriteSource;
import com.electra.mod.screen.AdvancedFurnaceScreen;
import com.electra.mod.screen.ConcreteMixerScreen;
import com.electra.mod.screen.DebarkerScreen;
import com.electra.mod.screen.DyerScreen;
import com.electra.mod.screen.OxidationStationScreen;
import com.electra.mod.screen.FreezerScreen;
import com.electra.mod.screen.GrinderScreen;
import com.electra.mod.setup.ModBlockEntities;
import com.electra.mod.setup.ModBlocks;
import com.electra.mod.setup.ModMenuTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import com.electra.mod.setup.ModItems;

// Cette classe n'est jamais chargée sur un serveur dédié.
@Mod(value = Electra.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Electra.MODID, value = Dist.CLIENT)
public class ElectraClient {

    public ElectraClient() {}

    /** HUD d'énergie de l'armure, au milieu du bord gauche de l'écran. */
    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ArmorEnergyHud.ID, ArmorEnergyHud::render);
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.ADVANCED_FURNACE_MENU.get(), AdvancedFurnaceScreen::new);
        event.register(ModMenuTypes.GRINDER_MENU.get(), GrinderScreen::new);
        event.register(ModMenuTypes.FREEZER_MENU.get(), FreezerScreen::new);
        event.register(ModMenuTypes.DEBARKER_MENU.get(), DebarkerScreen::new);
        event.register(ModMenuTypes.CONCRETE_MIXER_MENU.get(), ConcreteMixerScreen::new);
        event.register(ModMenuTypes.OXIDATION_STATION_MENU.get(), OxidationStationScreen::new);
        event.register(ModMenuTypes.DYER_MENU.get(), DyerScreen::new);
    }

    /** Touche du menu radial (clé en or rose, bobine de câble). */
    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(RadialMenuClient.OPEN_MENU);
    }

    /** Lampe électrique : le verre (tintindex 0) prend la couleur de la teinture appliquée. */
    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> tintIndex == 0
                        ? state.getValue(ElectricLampBlock.COLOR).getTextureDiffuseColor()
                        : 0xFFFFFFFF,
                ModBlocks.ELECTRIC_LAMP.get());
    }

    /** Silhouettes des outils de Minecraft pour les motifs de lampe (voir assets/minecraft/atlases/blocks.json). */
    @SubscribeEvent
    public static void onRegisterSpriteSources(RegisterSpriteSourceTypesEvent event) {
        event.register(SilhouetteSpriteSource.ID, SilhouetteSpriteSource.TYPE);
    }

    /** Modèles dessinés par le code, sans bloc associé : le bras de la Redstone Dynamo. */
    @SubscribeEvent
    public static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(RedstoneDynamoRenderer.ARM_MODEL);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.LIGHTNING_COLLECTOR_BE.get(), LightningCollectorRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.REDSTONE_DYNAMO_BE.get(), RedstoneDynamoRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ELECTRIC_LAMP_BE.get(), ElectricLampRenderer::new);
        // Fluides : le liquide est dessiné par le code (niveau variable), derrière les vitres des modèles
        event.registerBlockEntityRenderer(ModBlockEntities.IRON_PIPE_BE.get(), IronPipeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLUID_RESERVOIR_BE.get(), FluidReservoirRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLUID_PUMP_BE.get(), FluidPumpRenderer::new);
    }

    /** Armure Electra : une définition de modèle 3D par pièce (volumes ajoutés au corps). */
    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ElectraArmorModels.clearCache();
        event.registerLayerDefinition(ElectraArmorModels.HELMET, ElectraArmorModels::createHelmetLayer);
        event.registerLayerDefinition(ElectraArmorModels.CHESTPLATE, ElectraArmorModels::createChestLayer);
        event.registerLayerDefinition(ElectraArmorModels.LEGGINGS, ElectraArmorModels::createLeggingsLayer);
        event.registerLayerDefinition(ElectraArmorModels.BOOTS, ElectraArmorModels::createBootsLayer);
    }

    /** Remplace le modèle d'armure de Minecraft par celui d'Electra, pièce par pièce. */
    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(armorExtension(), ModItems.ELECTRA_HELMET.get(), ModItems.ELECTRA_CHESTPLATE.get(),
                ModItems.ELECTRA_LEGGINGS.get(), ModItems.ELECTRA_BOOTS.get());
    }

    private static IClientItemExtensions armorExtension() {
        return new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity living, ItemStack stack,
                                                          EquipmentSlot slot, HumanoidModel<?> original) {
                return ElectraArmorModels.model(slot);
            }
        };
    }
}
