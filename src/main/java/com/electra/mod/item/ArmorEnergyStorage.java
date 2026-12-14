package com.electra.mod.item;

import com.electra.mod.setup.ModDataComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Énergie d'une pièce d'armure, stockée dans le composant {@link ModDataComponents#ENERGY} de l'objet.
 * Les autres mods peuvent la charger ; seuls les modules d'Electra pourront la vider
 * (méthode {@link #extractInternal(int)}), jamais un autre mod.
 */
public class ArmorEnergyStorage implements IEnergyStorage {

    private final ItemStack stack;
    private final int capacity;

    public ArmorEnergyStorage(ItemStack stack, int capacity) {
        this.stack = stack;
        this.capacity = capacity;
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        int energy = getEnergyStored();
        int received = Math.min(capacity - energy, Math.max(0, toReceive));
        if (received > 0 && !simulate) stack.set(ModDataComponents.ENERGY.get(), energy + received);
        return received;
    }

    /** Les autres mods ne peuvent pas vider l'armure. */
    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        return 0;
    }

    /** Retrait interne, réservé aux modules d'Electra. */
    public int extractInternal(int amount) {
        int energy = getEnergyStored();
        int extracted = Math.min(energy, Math.max(0, amount));
        if (extracted > 0) stack.set(ModDataComponents.ENERGY.get(), energy - extracted);
        return extracted;
    }

    @Override
    public int getEnergyStored() {
        return Math.min(capacity, stack.getOrDefault(ModDataComponents.ENERGY.get(), 0));
    }

    @Override
    public int getMaxEnergyStored() {
        return capacity;
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return true;
    }
}
