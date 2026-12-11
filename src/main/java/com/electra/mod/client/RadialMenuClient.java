package com.electra.mod.client;

import com.electra.mod.Electra;
import com.electra.mod.item.RadialModeItem;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/**
 * Touche du menu radial. Tant qu'un objet à modes est en main (clé, bobine), la tenir ouvre le menu.
 * L'enregistrement de la touche est dans ElectraClient (événement du bus du mod).
 */
@EventBusSubscriber(modid = Electra.MODID, value = Dist.CLIENT)
public final class RadialMenuClient {

    public static final KeyMapping OPEN_MENU = new KeyMapping(
            "key.electra.radial_menu", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.electra");

    private RadialMenuClient() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        // Menu déjà ouvert ou autre écran : on vide les appuis pour qu'ils ne s'accumulent pas
        if (minecraft.screen != null) {
            while (OPEN_MENU.consumeClick()) { /* ignoré */ }
            return;
        }
        while (OPEN_MENU.consumeClick()) {
            InteractionHand hand = handWithModes(minecraft);
            if (hand != null) {
                minecraft.setScreen(new RadialMenuScreen(hand, minecraft.player.getItemInHand(hand), OPEN_MENU));
                return;
            }
        }
    }

    /** Main qui tient un objet à modes (la principale d'abord), ou null. */
    private static InteractionHand handWithModes(Minecraft minecraft) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = minecraft.player.getItemInHand(hand);
            if (stack.getItem() instanceof RadialModeItem) return hand;
        }
        return null;
    }
}
