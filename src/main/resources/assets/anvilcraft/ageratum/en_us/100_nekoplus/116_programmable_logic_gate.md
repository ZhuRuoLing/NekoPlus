---
navigation:
  title: "NekoPlus | Programmable Logic Gate"
  icon: "nekoplus:programmable_logic_gate"
items:
  - nekoplus:programmable_logic_gate
---

# Programmable Logic Gate

<nekoplus:huge_item id="nekoplus:programmable_logic_gate" size="2"/>

The Programmable Logic Gate combines multiple redstone signals using logical operations. Each output pin has its own [expression](303_logic_gate_expressions) that determines when it emits a signal.

## Recipe

Place an <ref item="nekoplus:advanced_processor"/> in the center of a crafting table, an <ref item="anvilcraft:advanced_comparator"/> on either side, and a <ref item="minecraft:redstone_torch"/> directly above the processor. Fill the bottom row with three <ref item="minecraft:iron_ingot"/> to craft one Programmable Logic Gate.

<recipe id="nekoplus:programmable_logic_gate"/>

## Pin Modes

The gate has one pin on each of its four horizontal sides. By default, the red `r`, green `g`, and blue `b` pins are inputs, and the white pin `w` is an output.

Right-click the gate with an empty hand to open the configuration screen. Select a pin by color and set its **Pin Mode**:

- **Input**: Reads the redstone signal on that side. A signal strength of 0 is false. Any strength from 1 to 15 is true.
- **Output**: Emits a redstone signal of strength 15 if the expression evaluates to true. Otherwise, the pin emits no signal.
- **Disabled**: The pin neither reads nor emits a redstone signal.

## Example: AND Gate

<structure id="./structures/logic_gate_and.snbt"/>

Use the default pin modes. Run separate lines of redstone dust from two levers to the red and green pins, one lever per pin. Connect the white pin to a redstone lamp.

Enter the following in the white pin's **Expression** field:

```
w = r & g
```

The white pin powers the lamp only when both levers are on.

Changing the expression to `w = r | g` turns the circuit into an OR gate. The lamp lights when either or both levers are on.

For a circuit with three inputs, see [Logic Gate Example: Three-Person Majority Vote](304_logic_gate_examples).

## Copying a Configuration

Right-click a configured gate with a blank <ref item="anvilcraft:disk"/> to save the mode and expression of each pin. Right-click another Programmable Logic Gate with the same disk to apply the configuration.

To clear the disk, hold it and right-click in the air while sneaking.
