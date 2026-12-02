package ch.rere232.tobacco.machine;

/**
 * Static description of a machine (tables of sections 4 and 14).
 *
 * @param id          machine id, matched against {@code machine} in processing recipes
 * @param inputs      input slots
 * @param outputs     output slots
 * @param power       how progress is made
 * @param fePerTick   FE consumed per tick while working (0 = none)
 * @param buffer      FE buffer
 * @param water       internal water tank in mB (0 = none)
 * @param upgrades    accepts speed / efficiency modules
 * @param speed       progress per tick (powered) or per click / 20 (manual)
 * @param biomeBonus  hot & humid biomes speed up and improve the result (fermentation)
 * @param layout      GUI layout
 * @param qualityBonus quality steps added to every output (steel vat, drying shed)
 */
public record MachineSpec(String id, int inputs, int outputs, Power power, int fePerTick, int buffer, int water,
                          boolean upgrades, float speed, boolean biomeBonus, Layout layout, int qualityBonus) {

    public enum Power {
        /** Right-click (sneaking) or the GUI crank button. */
        MANUAL,
        /** Manual, or automatic when FE is available (chopper). */
        MANUAL_OR_POWER,
        /** Progresses on its own. */
        PASSIVE,
        /** Needs FE. */
        POWERED,
        /** Needs a heat source below (fire, campfire, lava, magma) or FE. */
        FIRE_OR_POWER,
        /** Needs daylight and open sky. */
        SUN,
        /** Daylight, or FE heating (twice as fast). */
        SUN_OR_POWER
    }

    public enum Layout { PROCESS, STORAGE }

    public boolean usesEnergy() {
        return fePerTick > 0 || buffer > 0;
    }

    public static MachineSpec process(String id, int in, int out, Power power, int fe, int buffer) {
        return new MachineSpec(id, in, out, power, fe, buffer, 0, power == Power.POWERED || power == Power.FIRE_OR_POWER, 1f, false, Layout.PROCESS, 0);
    }

    public MachineSpec withWater(int mb) {
        return new MachineSpec(id, inputs, outputs, power, fePerTick, buffer, mb, upgrades, speed, biomeBonus, layout, qualityBonus);
    }

    public MachineSpec withSpeed(float s) {
        return new MachineSpec(id, inputs, outputs, power, fePerTick, buffer, water, upgrades, s, biomeBonus, layout, qualityBonus);
    }

    public MachineSpec withBiomeBonus() {
        return new MachineSpec(id, inputs, outputs, power, fePerTick, buffer, water, upgrades, speed, true, layout, qualityBonus);
    }

    public MachineSpec noUpgrades() {
        return new MachineSpec(id, inputs, outputs, power, fePerTick, buffer, water, false, speed, biomeBonus, layout, qualityBonus);
    }

    public MachineSpec storage() {
        return new MachineSpec(id, inputs, outputs, power, fePerTick, buffer, water, false, speed, biomeBonus, Layout.STORAGE, qualityBonus);
    }

    public MachineSpec withQualityBonus(int q) {
        return new MachineSpec(id, inputs, outputs, power, fePerTick, buffer, water, upgrades, speed, biomeBonus, layout, q);
    }

    public int upgradeSlots() {
        return upgrades ? 2 : 0;
    }

    public int totalSlots() {
        return inputs + outputs + upgradeSlots();
    }
}
