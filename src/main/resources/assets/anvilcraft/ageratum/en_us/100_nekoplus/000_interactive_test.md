---
navigation:
  title: "NekoPlus | Interactive Manual"
  icon: "anvilcraft:big_red_button"
---

# Interactive Manual

<nekoplus:huge_item id="anvilcraft:big_red_button" size="2"/>

## Inline XML

```xml
<nekoplus:ld_interactive_content behavior="icu.takeneko.nekoplus.integration.ageratum.interactive.content.InteractiveDemo">
    <ldlib2-ui>
        <stylesheet location="nekoplus:lss/ageratum.lss"/>
        <root>
            <text>Root container size is adaptive!</text>
            <element style="flex-direction: row; gap-all: 2; justify-content: space-between; align-items: center;">
                <text id="count">0</text>
                <button id="increment" style="adaptive-height: true; adaptive-width: true;" text="+1"/>
            </element>
        </root>
    </ldlib2-ui>
</nekoplus:ld_interactive_content>
```

<nekoplus:ld_interactive_content behavior="icu.takeneko.nekoplus.integration.ageratum.interactive.content.InteractiveDemo">
    <ldlib2-ui>
        <stylesheet location="nekoplus:lss/ageratum.lss"/>
            <root>
            <text>Root container size is adaptive!</text>
            <element style="flex-direction: row; gap-all: 2; justify-content: space-between; align-items: center;">
                <text id="count">0</text>
                <button id="increment" style="adaptive-height: true; adaptive-width: true;" text="+1"/>
            </element>
        </root>
    </ldlib2-ui>
</nekoplus:ld_interactive_content>

## External XML

```xml
<nekoplus:ld_interactive_content behavior="icu.takeneko.nekoplus.integration.ageratum.interactive.content.CalculatorDemo" include="nekoplus:lml/example_calculator.xml"/>
```

<nekoplus:ld_interactive_content behavior="icu.takeneko.nekoplus.integration.ageratum.interactive.content.CalculatorDemo" include="nekoplus:lml/example_calculator.xml"/>
