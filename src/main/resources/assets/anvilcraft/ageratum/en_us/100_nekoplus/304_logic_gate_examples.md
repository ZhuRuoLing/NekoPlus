---
navigation:
  title: "NekoPlus | Logic Gate Examples"
  icon: "minecraft:redstone_lamp"
---

# Logic Gate Examples

## Three-Person Majority Vote

<structure id="./structures/logic_gate_majority.snbt"/>

Each lever represents one vote. An active lever counts as a vote in favor, and an inactive lever counts as a vote against. The redstone lamp lights when **at least two of the three votes are in favor**.

### Pin Configuration

Use the default pin modes of the [Programmable Logic Gate](116_programmable_logic_gate). Connect a separate lever to each of the red, green, and blue pins. Connect the white pin to a redstone lamp.

Enter the following in the white pin's [Expression](303_logic_gate_expressions) field:

```
w = (r & g) | (r & b) | (g & b)
```

### Interactive Example

Click `r`, `g`, or `b` to change one person's vote. An input strength of 15 represents a vote in favor, and 0 represents a vote against. When the vote passes, the output field shows `w = true (15)`.

<nekoplus:ld_interactive_content behavior="icu.takeneko.nekoplus.integration.ageratum.interactive.content.LogicGateDemo" include="nekoplus:lml/example_logic_gate_majority.xml"/>

The initial votes match the diagram. Switching off the green input leaves only one vote in favor, so the output drops to 0. Switching on the blue input restores the majority and raises the output to 15. Click **Reset** to restore the example program and the initial votes.

### Output Conditions

Each AND operation checks whether both pins in one pair receive a signal: red and green, red and blue, or green and blue. If any pair meets this condition, the white pin emits a redstone signal of strength 15.

In the diagram, both the red and green pins receive a signal, so `r & g` is true. The lamp remains lit regardless of the state of the blue pin.
