---
navigation:
  title: "NekoPlus | Logic Gate Expressions"
  icon: "nekoplus:programmable_logic_gate"
---

# Logic Gate Expressions

The [Programmable Logic Gate](116_programmable_logic_gate) uses expressions to determine when to emit a redstone signal. Each output pin runs its own program.

## Example: Start and Emergency Stop

Use the default pin modes. Connect one start switch to the red pin, another to the green pin, and an emergency stop switch to the blue pin. Enter the following program in the white pin's **Expression** field:

```
start = r | g
w = start & !b
```

The first line combines the two start signals with OR. The variable `start` is true when at least one start switch is on.

The second line inverts the emergency stop signal `b` and combines it with `start` using AND. The white pin emits a redstone signal only when both conditions are met:

- At least one start switch is on.
- The emergency stop switch is off.

### Interactive Example

Click `r`, `g`, or `b` to toggle the corresponding input between signal strengths 0 and 15. The output field shows the Boolean value of the white pin, followed by its signal strength in parentheses.

The program is editable. If the output field shows `w = ?`, hover over the editor to view the error message. Click **Reset** to restore the example program and the initial input states.

<nekoplus:ld_interactive_content behavior="icu.takeneko.nekoplus.integration.ageratum.interactive.content.LogicGateDemo" include="nekoplus:lml/example_logic_gate.xml"/>

Initially, only the red pin receives a signal, and the white pin emits a signal of strength 15. Activating the blue pin cuts the output to 0. Activating the green pin while the blue pin is active leaves the output at 0.

## Boolean Values and Redstone Signals

An expression evaluates to a **Boolean value**, represented by the literals `true` and `false`.

- **Input**: A signal strength of 0 sets the pin's value to false. Any strength from 1 to 15 sets it to true.
- **Output**: A true value produces a signal of strength 15. A false value produces no signal.

The gate does not preserve input signal strength. For example, with `w = r`, a signal of strength 3 at the red pin produces a signal of strength 15 at the white pin.

## Programs and Assignment

A program consists of one or more expressions evaluated from top to bottom. Write one complete expression per line. Do not add semicolons or leave blank lines between expressions.

**Assignment syntax**: `identifier = expression`

The assignment operator `=` evaluates the expression on the right and assigns its value to the variable on the left. The first assignment defines the variable. No separate declaration is required.

The red, green, blue, and white pins retain the names `r`, `g`, `b`, and `w` regardless of their modes. A program must assign a value to **its own output pin**. For example, the white pin requires `w = r | g`. The expression `r | g` alone does not assign a value to `w`.

A variable may be assigned more than once. The start and emergency stop program can also be written as follows:

```
w = r | g
w = w & !b
```

On the second line, the `w` on the right reads the value assigned on the first line. Only the final value of `w` determines the output. Intermediate assignments do not generate redstone pulses.

## Identifiers and Scope

Pin names and variable names are **identifiers**. An ordinary identifier starts with a letter or an underscore. Subsequent characters may be letters, digits, or underscores. Examples include `start`, `_ready`, and `switch2`.

- Identifiers are case-sensitive. `start` and `Start` name different variables. The red pin is named `r`, not `R`.
- Keywords are case-insensitive. They include `true`, `false`, and the word forms of the logical operators.
- Prefix a keyword with `@` to use it as an identifier. For example, `@or = r | g` defines a variable named `@or`. The prefix is part of the name and must also be included when reading the variable.

Only **input pins** have initial values at the start of each evaluation. All other variables must be assigned before use. Variables are local to the current output pin's program and do not retain their values between evaluations.

For example, if `w = w & !b` were the first line of the preceding program, the `w` on the right would be undefined. It cannot read the previous output state.

## Logical Operators

Each logical operator has a symbol and a keyword form. Separate keywords from adjacent identifiers with whitespace. For example, `r OR g` is equivalent to `r | g`, whereas `rORg` is a single identifier.

The following groups are listed in order of decreasing precedence. Operators in the same group have equal precedence.

### NOT

- **NOT** `!r` or `not r`: Inverts `r`. The result is true when `r` is false.

### AND and NAND

- **AND** `r & g` or `r and g`: True when both operands are true.
- **NAND** `r !& g` or `r nand g`: True when at least one operand is false. Equivalent to `!(r & g)`.

### XOR

- **XOR** `r ^ g` or `r xor g`: True when the operands have different values.

### OR and NOR

- **OR** `r | g` or `r or g`: True when at least one operand is true.
- **NOR** `r !| g` or `r nor g`: True when both operands are false. Equivalent to `!(r | g)`.

## Precedence and Associativity

Operators with higher precedence bind more tightly to their operands. Parentheses override the default grouping.

Replacing `start` with its defining expression in the emergency stop example gives:

```
w = (r | g) & !b
```

When the emergency stop is active, the white pin emits no signal regardless of the two start switches.

Omitting the parentheses changes the circuit:

```
w = r | g & !b
```

Since `&` has higher precedence than `|`, this is equivalent to `w = r | (g & !b)`. The emergency stop now affects only the green input. A signal at the red pin activates the white output even when the emergency stop is on.

Binary logical operators of equal precedence group from left to right. For example, `r !& g & b` is equivalent to `(r !& g) & b`.

Assignment has the lowest precedence and groups from right to left. An assignment expression evaluates to the value it assigns. Thus, `w = start = r | g` assigns the result of the OR operation to `start` first and then assigns the same value to `w`.

## Short-Circuit Evaluation

Binary logical operators evaluate the left operand first. If its value determines the result, the right operand is not evaluated. This is called **short-circuit evaluation**.

- AND and NAND skip the right operand when the left operand is false.
- OR and NOR skip the right operand when the left operand is true.
- XOR always evaluates both operands.

For example, `r | (start = g)` skips the assignment `start = g` when `r` is true. If a later expression needs to read `start`, place the assignment on a separate line before the OR operation.

## Error Checking

Hover over the expression editor to view syntax and identifier errors. Common errors include:

- **Invalid operator**: Use `&` or `and` for AND. The operator `&&` is not supported.
- **Reading an unassigned variable**: A variable is read before its first assignment, or a pin is read without an assigned value when it is not in input mode.
- **Unassigned output pin**: The program ends without assigning a value to its own output pin.

The gate calculates the output for every possible input combination in advance. The program must assign a value to its output pin for every combination, even those that cannot occur in the circuit.

For an example that combines AND and OR, see [Logic Gate Example: Three-Person Majority Vote](304_logic_gate_examples).
