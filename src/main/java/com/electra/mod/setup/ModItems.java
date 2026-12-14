package com.electra.mod.setup;

import com.electra.mod.Electra;
import com.electra.mod.block.LampSymbol;
import com.electra.mod.item.CableSpoolItem;
import com.electra.mod.item.ElectraArmorItem;
import com.electra.mod.item.GuideBookItem;
import com.electra.mod.item.LampStickerItem;
import com.electra.mod.item.RoseGoldWrenchItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Electra.MODID);

    public static final DeferredItem<Item> ROSE_GOLD_INGOT =
            ITEMS.register("rose_gold_ingot",
                    () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> ROSE_GOLD_NUGGET =
            ITEMS.register("rose_gold_nugget",
                    () -> new Item(new Item.Properties()));

    /** Alliage fer + redstone : propriétés magnétiques, utilisé par la Redstone Dynamo. */
    public static final DeferredItem<Item> RED_IRON_INGOT =
            ITEMS.register("red_iron_ingot",
                    () -> new Item(new Item.Properties()));

    /** Alliage netherite + or rose (four avancé) : résiste à la chaleur, base de l'armure et du Netherstar Reactor. */
    public static final DeferredItem<Item> ROSERITHE_INGOT =
            ITEMS.register("roserithe_ingot",
                    () -> new Item(new Item.Properties().fireResistant()));

    /** Composant d'armure : deux lingots de Roserithe pressés en plaque. */
    public static final DeferredItem<Item> ROSERITHE_PLATE =
            ITEMS.register("roserithe_plate",
                    () -> new Item(new Item.Properties().fireResistant()));

    /** Composant d'armure : treillis de cuivre tissé, relie l'armure à ses modules. */
    public static final DeferredItem<Item> CONDUCTIVE_MESH =
            ITEMS.register("conductive_mesh",
                    () -> new Item(new Item.Properties()));

    /** Lingot de fer rouge oxydé (station d'oxydation). */
    public static final DeferredItem<Item> RUSTED_RED_IRON_INGOT =
            ITEMS.register("rusted_red_iron_ingot",
                    () -> new Item(new Item.Properties()));

    /** Clé en or rose : incassable, configure les composants, protège des chocs, lit le FE (menu radial). */
    public static final DeferredItem<RoseGoldWrenchItem> ROSE_GOLD_WRENCH =
            ITEMS.register("rose_gold_wrench",
                    () -> new RoseGoldWrenchItem(new Item.Properties().stacksTo(1)));

    /** Bobine de câble : pose les câbles de l'inventaire sans qu'on ait à les tenir (menu radial). */
    public static final DeferredItem<CableSpoolItem> CABLE_SPOOL =
            ITEMS.register("cable_spool",
                    () -> new CableSpoolItem(new Item.Properties().stacksTo(1)));

    // ── Armure Electra : défense niveau diamant, résistance au feu, 250 000 FE par pièce ──
    public static final DeferredItem<ElectraArmorItem> ELECTRA_HELMET =
            ITEMS.register("electra_helmet", () -> new ElectraArmorItem(ArmorItem.Type.HELMET));

    public static final DeferredItem<ElectraArmorItem> ELECTRA_CHESTPLATE =
            ITEMS.register("electra_chestplate", () -> new ElectraArmorItem(ArmorItem.Type.CHESTPLATE));

    public static final DeferredItem<ElectraArmorItem> ELECTRA_LEGGINGS =
            ITEMS.register("electra_leggings", () -> new ElectraArmorItem(ArmorItem.Type.LEGGINGS));

    public static final DeferredItem<ElectraArmorItem> ELECTRA_BOOTS =
            ITEMS.register("electra_boots", () -> new ElectraArmorItem(ArmorItem.Type.BOOTS));

    /** Livre-guide en jeu : explique tout ce qu'ajoute le mod. */
    public static final DeferredItem<GuideBookItem> GUIDE_BOOK =
            ITEMS.register("guide_book",
                    () -> new GuideBookItem(new Item.Properties().stacksTo(1)));

    /** Autocollant de lettres pour les lampes électriques. */
    public static final DeferredItem<LampStickerItem> ALPHABETIC_STICKER =
            ITEMS.register("alphabetic_sticker",
                    () -> new LampStickerItem(LampSymbol.Family.ALPHABETIC, new Item.Properties()));

    /** Autocollant d'outils (pioche, pelle, épée…) pour les lampes électriques. */
    public static final DeferredItem<LampStickerItem> TOOL_STICKER =
            ITEMS.register("tool_sticker",
                    () -> new LampStickerItem(LampSymbol.Family.TOOLS, new Item.Properties()));

    /** Autocollant de symboles de signalisation (attention, flèches, éclair…) pour les lampes électriques. */
    public static final DeferredItem<LampStickerItem> SYMBOL_STICKER =
            ITEMS.register("symbol_sticker",
                    () -> new LampStickerItem(LampSymbol.Family.SYMBOLS, new Item.Properties()));

    /** Autocollant de chiffres et de signes mathématiques pour les lampes électriques. */
    public static final DeferredItem<LampStickerItem> NUMBER_STICKER =
            ITEMS.register("number_sticker",
                    () -> new LampStickerItem(LampSymbol.Family.NUMBERS, new Item.Properties()));

    /** Autocollant de visages de créatures pour les lampes électriques. */
    public static final DeferredItem<LampStickerItem> MOB_STICKER =
            ITEMS.register("mob_sticker",
                    () -> new LampStickerItem(LampSymbol.Family.MOBS, new Item.Properties()));

    /** Autocollant d'objets (lingot, diamant, poudre…) pour les lampes électriques. */
    public static final DeferredItem<LampStickerItem> ITEM_STICKER =
            ITEMS.register("item_sticker",
                    () -> new LampStickerItem(LampSymbol.Family.ITEMS, new Item.Properties()));

    /** Autocollant rendu quand on retire un motif de cette famille (cisaille, lampe cassée). */
    public static ItemStack stickerFor(LampSymbol.Family family) {
        return switch (family) {
            case ALPHABETIC -> new ItemStack(ALPHABETIC_STICKER.get());
            case TOOLS -> new ItemStack(TOOL_STICKER.get());
            case ITEMS -> new ItemStack(ITEM_STICKER.get());
            case SYMBOLS -> new ItemStack(SYMBOL_STICKER.get());
            case NUMBERS -> new ItemStack(NUMBER_STICKER.get());
            case MOBS -> new ItemStack(MOB_STICKER.get());
            case NONE -> ItemStack.EMPTY;
        };
    }
}
