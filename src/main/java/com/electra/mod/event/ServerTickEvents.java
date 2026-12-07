package com.electra.mod.event;

import com.electra.mod.blockentity.LogicGateBlockEntity;
import com.electra.mod.network.EnergyNetworkManager;
import com.electra.mod.network.FluidNetworkManager;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public class ServerTickEvents {

    /** Chaque dimension ne fait tourner que ses propres réseaux. */
    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        // Les entités de bloc (portes comprises) ont déjà calculé leur tick : on publie d'abord toutes les
        // sorties des portes, puis les réseaux distribuent l'énergie, puis les débits des portes repartent de zéro.
        if (event.getLevel() instanceof ServerLevel serverLevel) LogicGateBlockEntity.publishAll(serverLevel);
        if (event.getLevel() instanceof ServerLevel serverLevel && EnergyNetworkManager.isActive()) {
            EnergyNetworkManager.get(serverLevel).tick(serverLevel);
        }
        if (event.getLevel() instanceof ServerLevel serverLevel && FluidNetworkManager.isActive()) {
            FluidNetworkManager.get(serverLevel).tick(serverLevel);
        }
        if (event.getLevel() instanceof ServerLevel serverLevel) LogicGateBlockEntity.endTickAll(serverLevel);
    }

    @SubscribeEvent
    public void onServerAboutToStart(ServerAboutToStartEvent event) {
        EnergyNetworkManager.start();
        FluidNetworkManager.start();
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        EnergyNetworkManager.shutdown();
        FluidNetworkManager.shutdown();
        LogicGateBlockEntity.clearAll();
    }
}
