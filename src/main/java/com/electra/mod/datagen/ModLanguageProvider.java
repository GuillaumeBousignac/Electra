package com.electra.mod.datagen;

import com.electra.mod.Electra;
import com.electra.mod.block.GateType;
import com.electra.mod.guide.GuideContent;
import com.electra.mod.setup.ModBlocks;
import com.electra.mod.setup.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * Traductions anglaises (en_us), générées.
 * Le français (fr_fr.json) reste écrit à la main dans src/main/resources.
 */
public class ModLanguageProvider extends LanguageProvider {

    public ModLanguageProvider(PackOutput output) {
        super(output, Electra.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        // ── Blocs ──────────────────────────────────────────────────────────
        add(ModBlocks.LIGHTNING_COLLECTOR.get(), "Lightning Collector");
        add(ModBlocks.BARE_WIRE.get(), "Bare Wire");
        add(ModBlocks.REDSTONE_CONVERTER.get(), "Redstone Converter");
        add(ModBlocks.ROSE_GOLD_BLOCK.get(), "Rose Gold Block");
        add(ModBlocks.RED_IRON_BLOCK.get(), "Red Iron Block");
        add(ModBlocks.ROSERITHE_BLOCK.get(), "Roserithe Block");
        add(ModBlocks.ADVANCED_FURNACE.get(), "Advanced Furnace");
        add(ModBlocks.GRINDER.get(), "Grinder");
        add(ModBlocks.FREEZER.get(), "Freezer");
        add(ModBlocks.DEBARKER.get(), "Debarker");
        add(ModBlocks.CONCRETE_MIXER.get(), "Concrete Mixer");
        add(ModBlocks.OXIDATION_STATION.get(), "Oxidation Station");
        add(ModBlocks.DYER.get(), "Dyer");
        add(ModBlocks.RUSTED_RED_IRON_BLOCK.get(), "Rusted Red Iron Block");
        add(ModBlocks.REDSTONE_DYNAMO.get(), "Redstone Dynamo");
        add(ModBlocks.LOGIC_GATES.get(GateType.AND).get(), "AND Gate");
        add(ModBlocks.LOGIC_GATES.get(GateType.OR).get(), "OR Gate");
        add(ModBlocks.LOGIC_GATES.get(GateType.NOT).get(), "NOT Gate");
        add(ModBlocks.LOGIC_GATES.get(GateType.NAND).get(), "NAND Gate");
        add(ModBlocks.LOGIC_GATES.get(GateType.NOR).get(), "NOR Gate");
        add(ModBlocks.LOGIC_GATES.get(GateType.XOR).get(), "XOR Gate");
        add(ModBlocks.LOGIC_GATES.get(GateType.XNOR).get(), "XNOR Gate");
        add(ModBlocks.LOGIC_GATES.get(GateType.LATCH).get(), "SR Latch");
        add(ModBlocks.LOGIC_GATES.get(GateType.COUNTER).get(), "Counter");
        add(ModBlocks.LOGIC_GATES.get(GateType.TIMER).get(), "Delay Timer");
        add(ModBlocks.LOGIC_GATES.get(GateType.SWITCH).get(), "Energy Switch");
        add(ModBlocks.LOGIC_GATES.get(GateType.CLOCK).get(), "Energy Clock");
        add(ModBlocks.ELECTRIC_LAMP.get(), "Electric Lamp");
        add(ModBlocks.IRON_PIPE.get(), "Iron Pipe");
        add(ModBlocks.FLUID_PUMP.get(), "Fluid Pump");
        add(ModBlocks.FLUID_RESERVOIR.get(), "Fluid Reservoir");
        add(ModBlocks.SPRINKLER.get(), "Sprinkler");

        for (DyeColor color : DyeColor.values()) {
            add(ModBlocks.INSULATED_WIRES.get(color).get(), toTitle(color.getName()) + " Insulated Wire");
        }

        // ── Objets ─────────────────────────────────────────────────────────
        add(ModItems.ROSE_GOLD_WRENCH.get(), "Rose Gold Wrench");
        add(ModItems.CABLE_SPOOL.get(), "Cable Spool");
        add(ModItems.GUIDE_BOOK.get(), "Electra Guide");
        add(ModItems.ROSE_GOLD_INGOT.get(), "Rose Gold Ingot");
        add(ModItems.ROSE_GOLD_NUGGET.get(), "Rose Gold Nugget");
        add(ModItems.ALPHABETIC_STICKER.get(), "Alphabetic Sticker");
        add(ModItems.TOOL_STICKER.get(), "Tool Sticker");
        add(ModItems.ITEM_STICKER.get(), "Item Sticker");
        add(ModItems.SYMBOL_STICKER.get(), "Symbol Sticker");
        add(ModItems.NUMBER_STICKER.get(), "Number Sticker");
        add(ModItems.MOB_STICKER.get(), "Mob Sticker");
        add(ModItems.RED_IRON_INGOT.get(), "Red Iron Ingot");
        add(ModItems.ROSERITHE_INGOT.get(), "Roserithe Ingot");
        add(ModItems.ROSERITHE_PLATE.get(), "Roserithe Plate");
        add(ModItems.CONDUCTIVE_MESH.get(), "Conductive Mesh");
        add(ModItems.RUSTED_RED_IRON_INGOT.get(), "Rusted Red Iron Ingot");
        add(ModItems.ELECTRA_HELMET.get(), "Electra Helmet");
        add(ModItems.ELECTRA_CHESTPLATE.get(), "Electra Chestplate");
        add(ModItems.ELECTRA_LEGGINGS.get(), "Electra Leggings");
        add(ModItems.ELECTRA_BOOTS.get(), "Electra Boots");

        // ── Onglets créatifs ───────────────────────────────────────────────
        add("creativetab.electra.electra_blocks", "Electra Blocks");
        add("creativetab.electra.electra_items", "Electra Items");

        // ── Messages et interfaces ─────────────────────────────────────────
        add("death.attack.electra.electrocution", "%1$s was electrocuted");
        add("death.attack.electra.electrocution.player", "%1$s was electrocuted while fighting %2$s");
        add("gui.electra.energy", "%s / %s FE");
        add("gui.electra.water", "%s / %s mB");
        add("message.electra.wrench_energy", "⚡ %s : %s / %s FE (%s%%)");
        add("message.electra.mode_selected", "Mode: %s");
        add("message.electra.spool_empty", "No %s in your inventory");
        add("message.electra.lamp_no_sticker", "This lamp has no sticker to configure");
        add("key.electra.radial_menu", "Open Mode Menu");
        add("key.categories.electra", "Electra");
        add("mode.electra.wrench.configure", "Configure");
        add("mode.electra.wrench.cutter", "Insulated Cutter");
        add("mode.electra.wrench.reader", "Energy Reader");

        // ── Infobulles ─────────────────────────────────────────────────────
        add("tooltip.electra.rose_gold_wrench", "Never breaks. Hold the mode key to switch between configuring, cutting live wires safely and reading energy");
        add("tooltip.electra.wrench_mode", "Mode: %s");
        add("tooltip.electra.cable_spool", "Right-click a block to place the selected cable from your inventory. Hold the mode key to choose the cable");
        add("tooltip.electra.spool_selected", "Cable: %s");
        add("tooltip.electra.and_gate", "Output powered when both side inputs are powered");
        add("tooltip.electra.or_gate", "Output powered when at least one side input is powered");
        add("tooltip.electra.not_gate", "Output powered from the back while the input (left side) is not powered");
        add("tooltip.electra.nand_gate", "Output powered from the back unless both side inputs are powered");
        add("tooltip.electra.nor_gate", "Output powered from the back while no side input is powered");
        add("tooltip.electra.xor_gate", "Output powered when exactly one side input is powered");
        add("tooltip.electra.xnor_gate", "Output powered from the back when both side inputs are powered or both are off");
        add("tooltip.electra.sr_latch", "Left input sets the output, right input resets it (reset wins). The output keeps its state. Powered from the back");
        add("tooltip.electra.counter", "Counts pulses on the left input and resets on the right input. Output powered once the target is reached. Right-click: change the target");
        add("message.electra.counter_target", "Counter: output after %s pulses");
        add("tooltip.electra.delay_timer", "Repeats the left input on its output after a delay. Powered from the back. Right-click: change the delay");
        add("message.electra.timer_delay", "Delay: %s s");
        add("tooltip.electra.energy_switch", "Right-click to let power flow from the back to the front");
        add("tooltip.electra.energy_clock", "Turns the power from the back on and off in a loop. Right-click: change the phase length");
        add("message.electra.clock_phase", "Clock: %1$s s on, then %1$s s off");
        add("tooltip.electra.redstone_converter", "Energy \u2192 redstone: gives a redstone signal while a cable next to it is powered. Sneak + right-click: switch to redstone \u2192 energy, a very weak current while it receives a redstone signal");
        add("message.electra.converter_to_redstone", "Converter: energy \u2192 redstone");
        add("message.electra.converter_from_redstone", "Converter: redstone \u2192 energy (weak current)");
        add("tooltip.electra.iron_pipe", "Carries water, lava or any other fluid between pumps, reservoirs and machines. The fluid shows through the glass");
        add("tooltip.electra.fluid_pump", "Powered by FE: sucks up the first water or lava source within 6 blocks below it, 1000 mB per second");
        add("tooltip.electra.fluid_reservoir", "Stores fluids, level visible through the glass. Right-click with a bucket to fill or empty it. Adjacent reservoirs join into one big tank");
        add("tooltip.electra.sprinkler", "Fed with water: irrigates and speeds up crops below. Fed with lava: speeds up nether wart and burns creatures below");
        add("tooltip.electra.electric_lamp", "Lights up while powered; touching lamps share power. Right-click with a dye to change its color");
        add("tooltip.electra.electric_lamp_symbol", "With a sticker: sneak + right-click for the next symbol, sneak + right-click with a dye for its color, shears to remove it");
        add("tooltip.electra.lamp_sticker", "Right-click an Electric Lamp to stick a symbol on it");
        add("symbol.electra.pickaxe", "Pickaxe");
        add("symbol.electra.shovel", "Shovel");
        add("symbol.electra.sword", "Sword");
        add("symbol.electra.axe", "Axe");
        add("symbol.electra.hoe", "Hoe");
        add("symbol.electra.bow", "Bow");
        add("symbol.electra.crossbow", "Crossbow");
        add("symbol.electra.trident", "Trident");
        add("symbol.electra.mace", "Mace");
        add("symbol.electra.shears", "Shears");
        add("symbol.electra.bucket", "Bucket");
        add("symbol.electra.ingot", "Ingot");
        add("symbol.electra.stick", "Stick");
        add("symbol.electra.diamond", "Diamond");
        add("symbol.electra.dust", "Redstone Dust");
        add("symbol.electra.emerald", "Emerald");
        add("symbol.electra.amethyst", "Amethyst Shard");
        add("symbol.electra.coal", "Coal");
        add("symbol.electra.gunpowder", "Gunpowder");
        add("symbol.electra.ender_pearl", "Ender Pearl");
        add("symbol.electra.nether_star", "Nether Star");
        add("symbol.electra.apple", "Apple");
        add("symbol.electra.bread", "Bread");
        add("symbol.electra.bone", "Bone");
        add("symbol.electra.string", "String");
        add("symbol.electra.feather", "Feather");
        add("symbol.electra.book", "Book");
        add("symbol.electra.warning", "Warning");
        add("symbol.electra.exclamation", "Exclamation Mark");
        add("symbol.electra.question", "Question Mark");
        add("symbol.electra.lightning", "Lightning");
        add("symbol.electra.heart", "Heart");
        add("symbol.electra.star", "Star");
        add("symbol.electra.check", "Check Mark");
        add("symbol.electra.cross", "Cross");
        add("symbol.electra.arrow_up", "Up Arrow");
        add("symbol.electra.arrow_right", "Right Arrow");
        add("symbol.electra.arrow_down", "Down Arrow");
        add("symbol.electra.arrow_left", "Left Arrow");
        add("symbol.electra.power", "Power");
        add("symbol.electra.creeper", "Creeper");
        add("symbol.electra.skeleton", "Skeleton");
        add("symbol.electra.zombie", "Zombie");
        add("symbol.electra.villager", "Villager");
        add("symbol.electra.spider", "Spider");
        add("symbol.electra.pig", "Pig");
        add("symbol.electra.cow", "Cow");
        add("message.electra.lamp_has_sticker", "This lamp already has a sticker: remove it with shears");
        add("message.electra.lamp_symbol", "Symbol: %s");
        add("symbol.electra.none", "none");

        // ── Livre-guide ────────────────────────────────────────────────────
        add("tooltip.electra.guide_book", "Right-click to read. Explains everything Electra adds");
        add("gui.electra.guide.contents", "Contents");
        add("gui.electra.guide.page", "Page %s / %s");
        add("gui.electra.guide.discord_tooltip", "Join the Electra community on Discord");
        for (GuideContent.Chapter chapter : GuideContent.CHAPTERS) {
            add(chapter.titleKey(), chapter.title());
            for (int i = 0; i < chapter.entries().size(); i++) {
                add(chapter.entryKey(i), chapter.entries().get(i).text());
            }
        }

        // ── JEI ────────────────────────────────────────────────────────────
        add("jei.electra.alloying", "Alloying");
        add("jei.electra.grinding", "Grinding");
        add("jei.electra.freezing", "Freezing");
        add("jei.electra.debarking", "Debarking");
        add("jei.electra.mixing", "Mixing");
        add("jei.electra.oxidizing", "Oxidation");
        add("jei.electra.dyeing", "Dyeing");
        add("jei.electra.energy", "%s FE");
    }

    /** "light_blue" → "Light Blue" */
    private static String toTitle(String id) {
        StringBuilder sb = new StringBuilder();
        for (String word : id.split("_")) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return sb.toString();
    }
}
