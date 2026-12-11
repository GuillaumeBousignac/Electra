package com.electra.mod.item;

import com.electra.mod.setup.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Bobine de câble : tenue en main, elle pose les câbles puisés dans l'inventaire du joueur,
 * qui n'a pas à les tenir. Le menu radial choisit le câble : le câble nu (case 0) ou l'une des
 * 16 couleurs de câble isolé (cases 1 à 16, dans l'ordre de DyeColor).
 */
public class CableSpoolItem extends Item implements RadialModeItem {

    private List<RadialMode> modes;

    public CableSpoolItem(Properties properties) {
        super(properties);
    }

    @Override
    public List<RadialMode> getModes() {
        if (modes == null) {
            List<RadialMode> list = new ArrayList<>();
            Item bare = ModBlocks.BARE_WIRE_ITEM.get();
            list.add(new RadialMode(bare.getDescription(), new ItemStack(bare), true));
            for (DyeColor color : DyeColor.values()) {
                Item wire = ModBlocks.INSULATED_WIRE_ITEMS.get(color).get();
                list.add(new RadialMode(wire.getDescription(), new ItemStack(wire), true));
            }
            modes = List.copyOf(list);
        }
        return modes;
    }

    /** Câble correspondant au mode choisi. */
    public Item selectedWire(ItemStack spool) {
        return getModes().get(getMode(spool)).icon().getItem();
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        Item wire = selectedWire(context.getItemInHand());
        ItemStack source = findInInventory(player, wire);
        if (source.isEmpty()) {
            if (!player.getAbilities().instabuild) {
                if (!context.getLevel().isClientSide()) {
                    player.displayClientMessage(Component.translatable("message.electra.spool_empty", wire.getDescription()), true);
                }
                return InteractionResult.FAIL;
            }
            source = new ItemStack(wire);      // créatif : pas besoin d'en porter
        }

        // On pose le câble comme si le joueur le tenait : même règles de pose, mêmes sons, même consommation
        // (getHitResult() est protégé : on reconstruit le même impact à partir des accesseurs publics)
        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(),
                context.getClickedPos(), context.isInside());
        UseOnContext asWire = new UseOnContext(context.getLevel(), player, context.getHand(), source, hit);
        return source.useOn(asWire);
    }

    /** Première pile du câble voulu dans l'inventaire (barre d'objets, sac, puis seconde main). */
    private static ItemStack findInInventory(Player player, Item wire) {
        Inventory inventory = player.getInventory();
        for (ItemStack stack : inventory.items) if (stack.is(wire)) return stack;
        for (ItemStack stack : inventory.offhand) if (stack.is(wire)) return stack;
        return ItemStack.EMPTY;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.electra.cable_spool").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.electra.spool_selected", currentMode(stack).name())
                .withStyle(ChatFormatting.GOLD));
    }
}
