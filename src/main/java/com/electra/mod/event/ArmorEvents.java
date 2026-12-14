package com.electra.mod.event;

import com.electra.mod.Electra;
import com.electra.mod.item.ElectraArmorItem;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Résistance thermique de l'armure Electra : le Roserithe réduit les dégâts de feu et de lave. */
@EventBusSubscriber(modid = Electra.MODID)
public final class ArmorEvents {

    private ArmorEvents() {}

    /** Réduction par pièce portée : 20 %, soit 80 % avec l'armure complète. */
    public static final float FIRE_REDUCTION_PER_PIECE = 0.20F;

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!event.getSource().is(DamageTypeTags.IS_FIRE)) return;
        int worn = ElectraArmorItem.countWorn(event.getEntity());
        if (worn == 0) return;
        event.setAmount(event.getAmount() * Math.max(0.0F, 1.0F - FIRE_REDUCTION_PER_PIECE * worn));
    }
}
