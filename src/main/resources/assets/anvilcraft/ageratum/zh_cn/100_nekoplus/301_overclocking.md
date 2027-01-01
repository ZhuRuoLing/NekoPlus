---
navigation:
  title: "猫+ | 超频"
  icon: "minecraft:soul_torch"
items:
  - minecraft:soul_torch
---

# 超频机制

<nekoplus:huge_item id="minecraft:soul_torch" size="2"/>

## 超频开关

三种机器的超频开关**默认关闭**。手持 <ref item="nekoplus:stabilize_powder"/> 右击机器即可开启超频，再次右击即可关闭。

- <ref item="anvilcraft:charger"/> 和 <ref item="anvilcraft:smart_block_placer"/> 每次切换消耗 1 份稳定粉。
- <ref item="nekoplus:particle_stabilizer"/> 切换时不消耗稳定粉。

## 触发条件

开启超频后，电网先满足所有机器的基础功耗，再用剩余功率为符合条件的机器轮流提高倍率。每轮每台机器的倍率最多加 1，直到剩余功率不足或所有机器都达到上限。

- <ref item="anvilcraft:charger"/> 仅在电网正常工作、正在为物品充电且未收到红石信号时参与超频。
- <ref item="nekoplus:particle_stabilizer"/> 仅在**冷却中**状态参与超频。
- <ref item="anvilcraft:smart_block_placer"/> 开启后即参与超频，空闲时也可能额外耗电。

## 功耗与速度

1 倍为正常速度。以 3 倍为例，每 tick 推进 3 tick 的充电、冷却或放置进度。

默认配置下，各机器的功耗和倍率上限如下。

- <ref item="anvilcraft:charger"/> 的功耗为基础充电功率乘以倍率，上限为 100 倍。
- <ref item="nekoplus:particle_stabilizer"/> 超频时的功耗为 32 kW 乘以倍率，上限为 100 倍。
- <ref item="anvilcraft:smart_block_placer"/> 的功耗为当前模式的基础功耗加上 4 kW × 倍率，上限为 20 倍。
