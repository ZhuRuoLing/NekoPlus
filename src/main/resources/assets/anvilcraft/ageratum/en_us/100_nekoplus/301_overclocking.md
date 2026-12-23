---
navigation:
  title: "NekoPlus | Overclocking"
  icon: "minecraft:soul_torch"
items:
  - minecraft:soul_torch
---

# Overclocking

<nekoplus:huge_item id="minecraft:soul_torch" size="2"/>

## When Overclocking Starts

A machine automatically overclocks when both conditions are met:

- The grid has enough spare power for 1x overclocking.
- The machine **is in a state that allows overclocking**. See the list below for each machine's requirements.

The overclocking calculator raises each eligible machine's multiplier as high as the grid's spare power allows.

## Power Draw and Processing Time

Overclocking is lossless. For each additional level:

- Power draw increases by the machine's base power draw in its current state.
- Processing time drops to 1/2 of the previous level's duration, rounded down. These reductions stack.

## Toggling Overclocking

On machines with a manual toggle, such as the Charger, use <ref item="nekoplus:charged_levitation_powder"/> to turn overclocking on or off.

## Machines That Support Overclocking

- <ref item="anvilcraft:charger"/>
  - Trigger: Charging an item
  - Maximum multiplier: 100x
- <ref item="nekoplus:particle_stabilizer"/>
  - Trigger: Status is *Cooling*
  - Maximum multiplier: 100x
- <ref item="anvilcraft:smart_block_placer"/>
  - Trigger: Placing a block
  - Placement cooldown: Each overclocking point reduces the cooldown by 1 tick
  - Maximum multiplier: 20x
