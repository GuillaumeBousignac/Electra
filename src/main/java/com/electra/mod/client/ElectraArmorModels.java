package com.electra.mod.client;

import com.electra.mod.Electra;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * Modèles 3D de l'armure Electra : des volumes ajoutés au corps (épaulières, plastron, genouillères…),
 * pas un simple repeint des textures de Minecraft. Une définition et une texture 64x64 par pièce.
 * Les mêmes cubes sont décrits ici et peints dans textures/models/armor/electra_*.png.
 */
public final class ElectraArmorModels {

    private ElectraArmorModels() {}

    public static final ModelLayerLocation HELMET = layer("electra_helmet");
    public static final ModelLayerLocation CHESTPLATE = layer("electra_chestplate");
    public static final ModelLayerLocation LEGGINGS = layer("electra_leggings");
    public static final ModelLayerLocation BOOTS = layer("electra_boots");

    private static final Map<ModelLayerLocation, HumanoidModel<LivingEntity>> CACHE = new HashMap<>();

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Electra.MODID, name), "main");
    }

    public static ModelLayerLocation layerFor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> HELMET;
            case CHEST -> CHESTPLATE;
            case LEGS -> LEGGINGS;
            default -> BOOTS;
        };
    }

    /** Modèle cuit une seule fois par rechargement des ressources, pas à chaque image. */
    public static HumanoidModel<LivingEntity> model(EquipmentSlot slot) {
        return CACHE.computeIfAbsent(layerFor(slot), loc -> {
            ModelPart root = Minecraft.getInstance().getEntityModels().bakeLayer(loc);
            return new HumanoidModel<>(root);
        });
    }

    public static void clearCache() {
        CACHE.clear();
    }

    /**
     * Casque : modèle repris d'un fichier Blockbench de Marcel (Helmet.bbmodel), retravaillé à partir
     * du modèle « lancer » du mod Create: Protection Pixel (JEDIGD, créé avec MCreator, Academic Free License v3.0).
     * Conserver cette mention si le modèle est redistribué.
     */
    public static LayerDefinition createHelmetLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition armorHead = head.addOrReplaceChild("armorHead", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition helmet = armorHead.addOrReplaceChild("helmet", CubeListBuilder.create()
                .texOffs(46, 3).addBox(1F, -4.8235F, -4.7059F, 1F, 3F, 2F, new CubeDeformation(0F))
                .texOffs(46, 3).addBox(-2F, -4.8235F, -4.7059F, 1F, 3F, 2F, new CubeDeformation(0F))
                .texOffs(24, 4).addBox(-1F, -2.8235F, -4.7059F, 2F, 1F, 2F, new CubeDeformation(0F))
                .texOffs(44, 25).addBox(-5F, -7.8235F, -4.7059F, 10F, 1F, 2F, new CubeDeformation(0F))
                .texOffs(44, 25).addBox(1F, -5.8235F, -4.7059F, 4F, 1F, 2F, new CubeDeformation(0F))
                .texOffs(44, 25).addBox(-5F, -5.8235F, -4.7059F, 4F, 1F, 2F, new CubeDeformation(0F))
                .texOffs(37, 47).addBox(4F, -9.8235F, -2.7059F, 1F, 5F, 2F, new CubeDeformation(0F))
                .texOffs(37, 47).addBox(-5F, -9.8235F, -2.7059F, 1F, 5F, 2F, new CubeDeformation(0F))
                .texOffs(34, 13).addBox(-4F, -8.8235F, -3.7059F, 8F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(34, 13).addBox(-4F, -6.8235F, -3.7059F, 8F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(31, 31).addBox(-1F, -5.8235F, -3.7059F, 2F, 3F, 1F, new CubeDeformation(0F))
                .texOffs(46, 0).addBox(-5F, -9.8235F, -4.7059F, 10F, 1F, 2F, new CubeDeformation(0F))
                .texOffs(0, 38).addBox(-4F, -11.8235F, -3.7059F, 8F, 2F, 1F, new CubeDeformation(0F))
                .texOffs(0, 16).addBox(-4F, -11.8235F, -2.7059F, 8F, 1F, 8F, new CubeDeformation(0F))
                .texOffs(1, 0).addBox(4F, -11.8235F, -0.7059F, 1F, 9F, 7F, new CubeDeformation(0F))
                .texOffs(18, 47).addBox(-5F, -11.8235F, -0.7059F, 1F, 9F, 7F, new CubeDeformation(0F))
                .texOffs(34, 33).addBox(5F, -7.8235F, 3.2941F, 1F, 3F, 4F, new CubeDeformation(0F))
                .texOffs(34, 6).addBox(-6F, -7.8235F, 3.2941F, 1F, 3F, 4F, new CubeDeformation(0F))
                .texOffs(24, 0).addBox(-5F, -7.8235F, 6.2941F, 10F, 3F, 1F, new CubeDeformation(0F))
                .texOffs(7, 32).addBox(4F, -11.8235F, -3.7059F, 1F, 2F, 3F, new CubeDeformation(0F))
                .texOffs(7, 32).addBox(-5F, -11.8235F, -3.7059F, 1F, 2F, 3F, new CubeDeformation(0F))
                .texOffs(48, 4).addBox(-6F, -8.8235F, -0.7059F, 1F, 4F, 4F, new CubeDeformation(0F))
                .texOffs(43, 47).addBox(5F, -8.8235F, -0.7059F, 1F, 4F, 4F, new CubeDeformation(0F))
                .texOffs(48, 28).addBox(3F, -4.75F, -3.75F, 3F, 3F, 3F, new CubeDeformation(0F))
                .texOffs(0, 16).addBox(2F, -4.75F, -3.75F, 1F, 2F, 2F, new CubeDeformation(0F))
                .texOffs(0, 20).addBox(-3F, -4.75F, -3.75F, 1F, 2F, 2F, new CubeDeformation(0F))
                .texOffs(49, 44).addBox(-6F, -4.75F, -3.75F, 3F, 3F, 3F, new CubeDeformation(0F))
                .texOffs(31, 15).addBox(-4F, -11.85F, 5.3F, 8F, 9F, 1F, new CubeDeformation(0F)),
                PartPose.offset(0F, 2.8235F, -1.2941F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
    /**
     * Plastron : modèle repris d'un fichier Blockbench de Marcel (Chestplate.bbmodel), lui-même retravaillé à partir
     * du modèle « prism » du mod Create: Protection Pixel (JEDIGD, créé avec MCreator, Academic Free License v3.0).
     * Conserver cette mention si le modèle est redistribué.
     */
    public static LayerDefinition createChestLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition armorBody = body.addOrReplaceChild("armorBody", CubeListBuilder.create()
                .texOffs(35, 0).addBox(-4F, 1F, -3F, 8F, 6F, 1F, new CubeDeformation(0F))
                .texOffs(41, 40).addBox(-4F, 9F, -3F, 8F, 3F, 1F, new CubeDeformation(0F))
                .texOffs(41, 36).addBox(-4F, 9F, 2F, 8F, 3F, 1F, new CubeDeformation(0F))
                .texOffs(34, 10).addBox(-4F, 0F, 2F, 8F, 7F, 1F, new CubeDeformation(0F))
                .texOffs(24, 3).addBox(2F, 0F, -3F, 2F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(16, 19).addBox(-4F, 0F, -3F, 2F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(23, 57).addBox(1.5F, 1F, -4F, 1F, 6F, 1F, new CubeDeformation(0F))
                .texOffs(48, 25).addBox(-1.5F, 6F, -4F, 3F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(42, 7).addBox(-3F, 7F, -3F, 6F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(0, 32).addBox(-3F, 7F, 2F, 6F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(9, 30).addBox(2.5F, 7F, -3.5F, 2F, 3F, 7F, new CubeDeformation(0F))
                .texOffs(24, 0).addBox(-4.5F, 7F, -3.5F, 2F, 3F, 7F, new CubeDeformation(0F))
                .texOffs(54, 44).addBox(-1F, 7F, 1.5F, 2F, 3F, 2F, new CubeDeformation(0F))
                .texOffs(8, 34).addBox(-1.5F, 1F, -4F, 3F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(56, 53).addBox(-1.5F, 2F, -3.5F, 3F, 4F, 1F, new CubeDeformation(0F))
                .texOffs(0, 34).addBox(4F, -1F, -3F, 1F, 8F, 6F, new CubeDeformation(0F))
                .texOffs(35, 27).addBox(4F, 8F, -3F, 1F, 3F, 6F, new CubeDeformation(0F))
                .texOffs(34, 18).addBox(-5F, 8F, -3F, 1F, 3F, 6F, new CubeDeformation(0F))
                .texOffs(27, 30).addBox(-5F, -1F, -3F, 1F, 8F, 6F, new CubeDeformation(0F))
                .texOffs(19, 57).addBox(-2.5F, 1F, -4F, 1F, 6F, 1F, new CubeDeformation(0F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F));
        PartDefinition armorRightArm = right_arm.addOrReplaceChild("armorRightArm", CubeListBuilder.create()
                .texOffs(38, 44).addBox(-5.5F, -2F, -3.5F, 6F, 4F, 1F, new CubeDeformation(0F))
                .texOffs(0, 0).addBox(-5F, -2F, -2.5F, 5F, 8F, 5F, new CubeDeformation(0F))
                .texOffs(24, 44).addBox(-5.5F, -2F, 2.5F, 6F, 4F, 1F, new CubeDeformation(0F))
                .texOffs(37, 52).addBox(-5.5F, -2F, -2.5F, 1F, 4F, 5F, new CubeDeformation(0F))
                .texOffs(14, 40).addBox(-5.5F, 4F, -2F, 1F, 6F, 4F, new CubeDeformation(0F))
                .texOffs(48, 45).addBox(-0.5F, 6F, -2F, 1F, 4F, 4F, new CubeDeformation(0F))
                .texOffs(43, 27).addBox(-5.5F, 6F, -3F, 6F, 4F, 1F, new CubeDeformation(0F))
                .texOffs(20, 0).addBox(-3.5F, 3F, -3F, 4F, 2F, 1F, new CubeDeformation(0F))
                .texOffs(12, 16).addBox(-3.5F, 3F, 2F, 4F, 2F, 1F, new CubeDeformation(0F))
                .texOffs(24, 10).addBox(-0.5F, 3F, -2F, 1F, 2F, 4F, new CubeDeformation(0F))
                .texOffs(16, 16).addBox(-5.5F, 10F, -3F, 6F, 1F, 6F, new CubeDeformation(0F))
                .texOffs(42, 18).addBox(-5.5F, 6F, 2F, 6F, 4F, 1F, new CubeDeformation(0F))
                .texOffs(0, 22).addBox(-5.5F, -3F, -3.5F, 6F, 1F, 7F, new CubeDeformation(0F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F));
        PartDefinition armorLeftArm = left_arm.addOrReplaceChild("armorLeftArm", CubeListBuilder.create()
                .texOffs(0, 22).mirror().addBox(7.5F, -3F, -3.5F, 6F, 1F, 7F, new CubeDeformation(0F)).mirror(false)
                .texOffs(38, 44).mirror().addBox(7.5F, -2F, -3.5F, 6F, 4F, 1F, new CubeDeformation(0F)).mirror(false)
                .texOffs(0, 0).mirror().addBox(8F, -2F, -2.5F, 5F, 8F, 5F, new CubeDeformation(0F)).mirror(false)
                .texOffs(24, 44).mirror().addBox(7.5F, -2F, 2.5F, 6F, 4F, 1F, new CubeDeformation(0F)).mirror(false)
                .texOffs(37, 52).mirror().addBox(12.5F, -2F, -2.5F, 1F, 4F, 5F, new CubeDeformation(0F)).mirror(false)
                .texOffs(14, 40).mirror().addBox(12.5F, 4F, -2F, 1F, 6F, 4F, new CubeDeformation(0F)).mirror(false)
                .texOffs(48, 45).mirror().addBox(7.5F, 6F, -2F, 1F, 4F, 4F, new CubeDeformation(0F)).mirror(false)
                .texOffs(43, 27).mirror().addBox(7.5F, 6F, -3F, 6F, 4F, 1F, new CubeDeformation(0F)).mirror(false)
                .texOffs(20, 0).mirror().addBox(7.5F, 3F, -3F, 4F, 2F, 1F, new CubeDeformation(0F)).mirror(false)
                .texOffs(12, 16).mirror().addBox(7.5F, 3F, 2F, 4F, 2F, 1F, new CubeDeformation(0F)).mirror(false)
                .texOffs(24, 10).mirror().addBox(7.5F, 3F, -2F, 1F, 2F, 4F, new CubeDeformation(0F)).mirror(false)
                .texOffs(16, 16).mirror().addBox(7.5F, 10F, -3F, 6F, 1F, 6F, new CubeDeformation(0F)).mirror(false)
                .texOffs(42, 18).mirror().addBox(7.5F, 6F, 2F, 6F, 4F, 1F, new CubeDeformation(0F)).mirror(false),
                PartPose.offset(-8F, 0F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
    /**
     * Jambières : partie haute (cuisses, genoux, mollets) du modèle Blockbench Leggings.bbmodel de Marcel, retravaillée à partir
     * du modèle « slingshot » du mod Create: Protection Pixel (JEDIGD, créé avec MCreator, Academic Free License v3.0).
     * Conserver cette mention si le modèle est redistribué.
     */
    public static LayerDefinition createLeggingsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        PartDefinition armorRightLeg = right_leg.addOrReplaceChild("armorRightLeg", CubeListBuilder.create()
                .texOffs(18, 14).addBox(-7F, 5F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
                .texOffs(19, 0).addBox(-6.5F, 4F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
                .texOffs(0, 10).addBox(-7F, 0F, -3F, 6F, 4F, 6F, new CubeDeformation(0F))
                .texOffs(0, 20).addBox(-4.5F, 3.5F, 3F, 1F, 5F, 1F, new CubeDeformation(0F))
                .texOffs(32, 22).addBox(-5F, 0.5F, 2.5F, 2F, 3F, 2F, new CubeDeformation(0F))
                .texOffs(0, 10).addBox(-7.5F, 1F, -1.5F, 1F, 2F, 2F, new CubeDeformation(0F))
                .texOffs(0, 0).addBox(-1.5F, 1F, -1.5F, 1F, 2F, 2F, new CubeDeformation(0F)),
                PartPose.offset(3.9F, 0F, 0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        PartDefinition armorLeftLeg = left_leg.addOrReplaceChild("armorLeftLeg", CubeListBuilder.create()
                .texOffs(18, 14).addBox(-3F, 5F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
                .texOffs(19, 0).addBox(-2.5F, 4F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
                .texOffs(0, 10).addBox(-3F, 0F, -3F, 6F, 4F, 6F, new CubeDeformation(0F))
                .texOffs(0, 20).addBox(-0.5F, 3.5F, 3F, 1F, 5F, 1F, new CubeDeformation(0F))
                .texOffs(32, 22).addBox(-1F, 0.5F, 2.5F, 2F, 3F, 2F, new CubeDeformation(0F))
                .texOffs(0, 10).addBox(-3.5F, 1F, -1.5F, 1F, 2F, 2F, new CubeDeformation(0F))
                .texOffs(0, 0).addBox(2.5F, 1F, -1.5F, 1F, 2F, 2F, new CubeDeformation(0F)),
                PartPose.offset(0.1F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
    /**
     * Bottes : partie basse du modèle Blockbench Leggings.bbmodel de Marcel (pied, cheville, talon, plaques latérales),
     * séparée des jambières. Même texture que les jambières (seuls les cubes de chaque pièce sont dessinés).
     * Modèle d'origine retravaillé à partir du modèle « slingshot » de Create: Protection Pixel
     * (JEDIGD, créé avec MCreator, Academic Free License v3.0). Conserver cette mention si redistribué.
     */
    public static LayerDefinition createBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F));
        PartDefinition armorRightLeg = right_leg.addOrReplaceChild("armorRightLeg", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7F, 10F, -4F, 6F, 3F, 7F, new CubeDeformation(0F))
                .texOffs(0, 20).addBox(-7F, 8F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
                .texOffs(18, 22).addBox(-1F, 9.5F, 0F, 1F, 2F, 2F, new CubeDeformation(0F))
                .texOffs(18, 12).addBox(-8F, 9.5F, 0F, 1F, 2F, 2F, new CubeDeformation(0F))
                .texOffs(21, 6).addBox(-6.5F, 7F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F)),
                PartPose.offset(3.9F, 0F, 0F));
        PartDefinition cube_r3 = armorRightLeg.addOrReplaceChild("cube_r3", CubeListBuilder.create()
                .texOffs(0, 28).addBox(1F, 2F, -1.5F, 5F, 1F, 3F, new CubeDeformation(0F))
                .texOffs(0, 32).addBox(6F, -1F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F))
                .texOffs(8, 32).addBox(0F, -1F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-7.5F, 10.5F, 0.5F, 1.570800F, 0.000000F, 0.000000F));
        PartDefinition cube_r4 = armorRightLeg.addOrReplaceChild("cube_r4", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-1F, -2.5F, -1.25F, 2F, 2F, 2F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-4F, 9.5F, 4F, 0.785400F, 0.000000F, 0.000000F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F));
        PartDefinition armorLeftLeg = left_leg.addOrReplaceChild("armorLeftLeg", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, 10F, -4F, 6F, 3F, 7F, new CubeDeformation(0F))
                .texOffs(0, 20).addBox(-3F, 8F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
                .texOffs(18, 22).addBox(3F, 9.5F, 0F, 1F, 2F, 2F, new CubeDeformation(0F))
                .texOffs(18, 12).addBox(-4F, 9.5F, 0F, 1F, 2F, 2F, new CubeDeformation(0F))
                .texOffs(21, 6).addBox(-2.5F, 7F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F)),
                PartPose.offset(0.1F, 0F, 0F));
        PartDefinition cube_r1 = armorLeftLeg.addOrReplaceChild("cube_r1", CubeListBuilder.create()
                .texOffs(0, 28).addBox(1F, 2F, -1.5F, 5F, 1F, 3F, new CubeDeformation(0F))
                .texOffs(0, 32).addBox(6F, -1F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F))
                .texOffs(8, 32).addBox(0F, -1F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-3.5F, 10.5F, 0.5F, 1.570800F, 0.000000F, 0.000000F));
        PartDefinition cube_r2 = armorLeftLeg.addOrReplaceChild("cube_r2", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-1F, -2.5F, -1.25F, 2F, 2F, 2F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 9.5F, 4F, 0.785400F, 0.000000F, 0.000000F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
