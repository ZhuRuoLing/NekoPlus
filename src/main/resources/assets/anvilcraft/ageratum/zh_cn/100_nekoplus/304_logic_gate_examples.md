---
navigation:
  title: "猫+ | 逻辑门实例"
  icon: "minecraft:redstone_lamp"
---

# 逻辑门实例

## 三人表决

<structure id="./structures/logic_gate_majority.snbt"/>

每个拉杆代表一票，接通表示赞成，断开表示反对。**至少两人赞成**时，表决通过，红石灯亮起。

### 引脚配置

使用[可编程逻辑门](116_programmable_logic_gate)的默认引脚模式。红色、绿色和蓝色引脚各连接一个拉杆，白色引脚连接至红石灯。

在白色引脚的[表达式](303_logic_gate_expressions)栏中输入：

```
w = (r & g) | (r & b) | (g & b)
```

### 交互演示

点击 `r`、`g`、`b` 可分别切换三人的投票。输入强度为 15 表示赞成，0 表示反对。表决通过时，输出栏显示 `w = true (15)`。

<nekoplus:ld_interactive_content behavior="icu.takeneko.nekoplus.integration.ageratum.interactive.content.LogicGateDemo" include="nekoplus:lml/example_logic_gate_majority.xml"/>

初始状态与上图一致。断开绿色引脚后，仅剩一票赞成，输出强度降为 0。再接通蓝色引脚，赞成票恢复至两票，输出强度恢复至 15。点击**重置**可恢复示例程序及初始投票状态。

### 输出条件

三组与运算分别判断红色与绿色、红色与蓝色、绿色与蓝色引脚是否同时收到红石信号。任一组的结果为真时，白色引脚输出强度为 15 的红石信号。

图中红色、绿色引脚同时收到信号，`r & g` 的结果为真。此时蓝色引脚的状态不影响表决结果。
