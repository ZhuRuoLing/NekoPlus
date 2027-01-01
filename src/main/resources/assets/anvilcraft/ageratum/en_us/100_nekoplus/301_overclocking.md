---
navigation:
  title: "NekoPlus | Overclocking"
  icon: "minecraft:soul_torch"
items:
  - minecraft:soul_torch
---

# Overclocking

<nekoplus:huge_item id="minecraft:soul_torch" size="2"/>

## Toggling Overclocking

Overclocking is **off by default** on all three machines. Right-click a machine with <ref item="nekoplus:stabilize_powder"/> to turn overclocking on. Right-click it again with the powder to turn it off.

- The <ref item="anvilcraft:charger"/> and <ref item="anvilcraft:smart_block_placer"/> consume 1 Stabilize Powder each time you toggle overclocking.
- The <ref item="nekoplus:particle_stabilizer"/> does not consume the powder.

## When Overclocking Starts

Once you enable overclocking, the grid covers the base power draw of all machines first. It then uses spare power to raise each eligible machine's multiplier by one per round until there is too little power for another increase or all machines reach their limits.

- The <ref item="anvilcraft:charger"/> qualifies only while the grid is working, an item is charging, and the charger receives no redstone signal.
- The <ref item="nekoplus:particle_stabilizer"/> qualifies only in the **Cooling** state.
- The <ref item="anvilcraft:smart_block_placer"/> qualifies as soon as you enable overclocking. It can draw extra power even while idle.

## Power Draw and Speed

A multiplier of 1x gives normal speed. At 3x, each game tick advances charging, cooling, or block placement by 3 ticks.

With the default settings, power draw and maximum multipliers are as follows.

- The <ref item="anvilcraft:charger"/> draws its base charging power times the multiplier, up to 100x.
- The <ref item="nekoplus:particle_stabilizer"/> draws 32 kW times the multiplier while overclocking, up to 100x.
- The <ref item="anvilcraft:smart_block_placer"/> draws its current mode's base power plus 4 kW times the multiplier, up to 20x.
