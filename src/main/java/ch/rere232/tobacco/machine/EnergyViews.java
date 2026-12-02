package ch.rere232.tobacco.machine;

import net.neoforged.neoforge.energy.IEnergyStorage;

/** Restricted views of an energy storage for side-dependent capabilities. */
public final class EnergyViews {
    private EnergyViews() {}

    public static IEnergyStorage extractOnly(IEnergyStorage s) {
        return new IEnergyStorage() {
            @Override public int receiveEnergy(int amount, boolean simulate) { return 0; }
            @Override public int extractEnergy(int amount, boolean simulate) { return s.extractEnergy(amount, simulate); }
            @Override public int getEnergyStored() { return s.getEnergyStored(); }
            @Override public int getMaxEnergyStored() { return s.getMaxEnergyStored(); }
            @Override public boolean canExtract() { return true; }
            @Override public boolean canReceive() { return false; }
        };
    }

    public static IEnergyStorage receiveOnly(IEnergyStorage s) {
        return new IEnergyStorage() {
            @Override public int receiveEnergy(int amount, boolean simulate) { return s.receiveEnergy(amount, simulate); }
            @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
            @Override public int getEnergyStored() { return s.getEnergyStored(); }
            @Override public int getMaxEnergyStored() { return s.getMaxEnergyStored(); }
            @Override public boolean canExtract() { return false; }
            @Override public boolean canReceive() { return true; }
        };
    }
}
