---
navigation:
  title: "猫+ | 超频"
  icon: "minecraft:soul_torch"
items:
  - minecraft:soul_torch
---

# 超频机制

<nekoplus:huge_item id="minecraft:soul_torch" size="2"/>

## 触发条件

同时满足以下两个条件时，机器会自动超频：

- 电网的剩余功率足以支持 1 倍超频。
- 机器**处于可超频状态**，具体条件见下方列表。

超频计算器会在电网剩余功率允许的范围内，尽可能提高每台可超频机器的超频倍率。

## 功耗与工作时长

超频是无损的。超频等级每提高 1 级：

- 功耗增加一份，增量等于机器在当前状态下的基础功耗。
- 工作时长缩短为上一级的 1/2，向下取整。多级超频的缩短效果可叠加。

## 超频开关

在充电器等支持手动切换的机器上，使用 <ref item="nekoplus:charged_levitation_powder"/> 即可开启或关闭超频。

## 支持超频的机器

- <ref item="anvilcraft:charger"/>
  - 触发条件：正在为物品充电
  - 超频上限：100 倍
- <ref item="nekoplus:particle_stabilizer"/>
  - 触发条件：处于 *冷却中* 状态
  - 超频上限：100 倍
- <ref item="anvilcraft:smart_block_placer"/>
  - 触发条件：正在放置方块
  - 放置冷却：超频点数每增加 1 点，冷却时间缩短 1 tick
  - 超频上限：20 倍

