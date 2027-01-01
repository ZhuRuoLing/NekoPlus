---
navigation:
  title: "NekoPlus | Battery"
  icon: "nekoplus:battery"
items:
  - nekoplus:battery
  - nekoplus:huge_battery
---

# Battery and Huge Battery

<nekoplus:huge_item id="nekoplus:battery" size="2"/>

The Battery stores surplus grid energy and supplies power when generation falls short of demand. Charging and discharging are lossless.

## Operating States

- **Charging**: When generation exceeds demand, the Battery charges with surplus power until full. Charging does not count toward the grid's load.
- **Discharging**: When other sources cannot meet demand, the Battery supplies power to cover the shortfall until empty or until generation recovers.
- **Idle**: The Battery neither charges nor discharges. This occurs, for example, when generation equals demand.

The grid allocates charging and discharging power to batteries in sequence. If the first Battery covers the entire shortfall, the others remain idle.

## Power Limits

By default, a Battery stores **3 MWh**. Right-click it with an empty hand to adjust two independent limits:

- **Maximum Charging Power** limits how much power the Battery draws from the grid. The initial setting is 6,000 kW.
- **Maximum Generating Power** limits how much power the Battery supplies to the grid. The initial setting is 1,000 kW.

Both settings range from 0 to 6,000 kW. Hover over a value and scroll up to raise it or down to lower it. Each step changes the limit by 100 kW, or 1,000 kW while holding Shift. Setting either limit to 0 disables the corresponding operation.

**The grid can overload even when the Battery still has energy.** If demand exceeds generation by 1,500 kW, a single Battery at its initial settings supplies at most 1,000 kW, leaving a shortfall of 500 kW. With enough energy stored, raising Maximum Generating Power to 1,500 kW covers the shortfall.

## Stored Energy and Time Remaining

The upper panel shows the selected Battery's status, stored energy, capacity, and current power output. The lower panel shows the total stored energy and capacity of all batteries on the grid.

Each panel estimates the time remaining at the current rate for the selected Battery or the grid as a whole. The display shows time until full when charging and time until empty when discharging, in `minutes:seconds`. When both rates are zero, it reads `--:--`.

## Recipe

<recipe id="nekoplus:battery"/>

## Huge Battery

<nekoplus:huge_item id="nekoplus:huge_battery" size="2"/>

The Huge Battery occupies 3 × 3 × 3 blocks. Its capacity, initial power limits, and maximum power limits are **27 times** those of a standard Battery.

By default, a Huge Battery stores **81 MWh**. Maximum Charging Power starts at 162,000 kW and Maximum Generating Power at 27,000 kW. Both settings range from 0 to 162,000 kW.

### Multi-Block Recipe

<nekoplus:structure id="./structures/huge_battery.snbt" yaw="10" pitch="30"/>

Build a 3 × 3 × 3 frame from 20 <ref item="anvilcraft:menger_sponge"/> blocks and place one <ref item="nekoplus:battery"/> at its center. Form a ring on each of the top and bottom layers. On the middle layer, place the frame blocks only at the four corners. Leave the center of each face empty.

- **Multi-Block Conversion**: Place a 3 × 3 layer of crafting tables directly above the frame. Drop a <ref item="anvilcraft:giant_anvil"/> onto the tables to convert the structure into a Huge Battery in place.
- **Multi-Block Crafting**: Replace the center crafting table with a <ref item="anvilcraft:space_overcompressor"/> before dropping the Giant Anvil. The Huge Battery is produced as a dropped item.
