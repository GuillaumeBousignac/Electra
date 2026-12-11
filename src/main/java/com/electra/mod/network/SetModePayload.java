package com.electra.mod.network;

import com.electra.mod.Electra;
import com.electra.mod.item.RadialMode;
import com.electra.mod.item.RadialModeItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Client → serveur : le joueur a choisi un mode dans le menu radial.
 * Le serveur revérifie tout (main, objet, numéro de mode) avant de modifier la pile.
 *
 * @param hand 0 = main principale, 1 = seconde main
 * @param mode numéro du mode choisi
 */
public record SetModePayload(int hand, int mode) implements CustomPacketPayload {

    public static final Type<SetModePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Electra.MODID, "set_mode"));

    public static final StreamCodec<ByteBuf, SetModePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SetModePayload::hand,
            ByteBufCodecs.VAR_INT, SetModePayload::mode,
            SetModePayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetModePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        InteractionHand hand = payload.hand() == 1 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof RadialModeItem item)) return;

        List<RadialMode> modes = item.getModes();
        if (payload.mode() < 0 || payload.mode() >= modes.size()) return;
        if (item.getMode(stack) == payload.mode()) return;

        item.setMode(stack, payload.mode());
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.COMPARATOR_CLICK, SoundSource.PLAYERS, 0.5f, 1.2f);
        player.displayClientMessage(Component.translatable("message.electra.mode_selected",
                modes.get(payload.mode()).name()), true);
    }
}
