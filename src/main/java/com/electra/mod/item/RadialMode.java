package com.electra.mod.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Une entrée du menu radial d'un objet.
 *
 * @param name      nom affiché au centre du menu et dans le message de confirmation
 * @param icon      objet dessiné dans la case
 * @param showStock vrai si la case affiche combien d'exemplaires de l'icône le joueur porte
 *                  (bobine de câble : nombre de câbles disponibles)
 */
public record RadialMode(Component name, ItemStack icon, boolean showStock) {}
