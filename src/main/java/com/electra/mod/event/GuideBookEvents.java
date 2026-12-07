package com.electra.mod.event;

import com.electra.mod.Electra;
import com.electra.mod.config.ElectraConfig;
import com.electra.mod.setup.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Option de configuration guide.startWithGuideBook : donne le livre-guide à chaque joueur, une seule fois.
 * Le fait de l'avoir reçu est noté dans les données persistantes du joueur, qui survivent à la mort.
 */
@EventBusSubscriber(modid = Electra.MODID)
public final class GuideBookEvents {

    private static final String GIVEN_TAG = "electra_guide_book_given";

    private GuideBookEvents() {}

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!ElectraConfig.START_WITH_GUIDE_BOOK.get()) return;

        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (persisted.getBoolean(GIVEN_TAG)) return;
        persisted.putBoolean(GIVEN_TAG, true);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);

        ItemStack book = new ItemStack(ModItems.GUIDE_BOOK.get());
        if (!player.getInventory().add(book)) player.drop(book, false);   // inventaire plein : au sol
    }
}
