---
navigation:
  title: "猫+ | 可编程逻辑门"
  icon: "nekoplus:programmable_logic_gate"
items:
  - nekoplus:programmable_logic_gate
---

# 可编程逻辑门

<nekoplus:huge_item id="nekoplus:programmable_logic_gate" size="2"/>

可编程逻辑门可对多路红石信号进行逻辑运算。各输出引脚的输出条件可通过[逻辑门表达式](303_logic_gate_expressions)单独设定。

## 配方

在工作台中央放置 1 个 <ref item="nekoplus:advanced_processor"/>，左右两侧各放置 1 个 <ref item="anvilcraft:advanced_comparator"/>，正上方放置 1 个 <ref item="minecraft:redstone_torch"/>，底行放置 3 个 <ref item="minecraft:iron_ingot"/>，可合成 1 个可编程逻辑门。

<recipe id="nekoplus:programmable_logic_gate"/>

## 引脚模式

可编程逻辑门的四个侧面各有一个引脚。默认情况下，红色 `r`、绿色 `g` 和蓝色 `b` 为输入引脚，白色 `w` 为输出引脚。

空手右击可编程逻辑门打开配置界面。点击对应颜色的引脚，可设置以下三种模式：

- **输入**：读取该侧的红石信号。信号强度为 0 时，引脚的值为假；强度为 1 至 15 时，引脚的值为真。
- **输出**：根据表达式的计算结果输出红石信号。结果为真时，输出信号强度为 15；为假时，不输出信号。
- **禁用**：该引脚不读取或输出红石信号。

## 示例：与门

<structure id="./structures/logic_gate_and.snbt"/>

使用默认引脚模式，将两个拉杆分别用红石粉连接至红色、绿色引脚，白色引脚连接至红石灯。两路输入线路需相互独立。

在白色引脚的**表达式**栏中输入：

```
w = r & g
```

仅当两个拉杆均接通时，白色引脚才输出红石信号，红石灯亮起。

将表达式改为 `w = r | g` 后，逻辑门按或门工作。任一拉杆接通时，红石灯即会亮起。

三路输入的用法见[逻辑门实例：三人表决](304_logic_gate_examples)。

## 复制配置

手持空白 <ref item="anvilcraft:disk"/> 右击已配置的可编程逻辑门，可将各引脚的模式和表达式保存至磁盘。再右击另一台可编程逻辑门即可应用该配置。

手持磁盘潜行并对空气右击，可清除磁盘中保存的配置。
