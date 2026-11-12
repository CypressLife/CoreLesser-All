package com.corelesser.core.entities.ability.buildings

import com.corelesser.core.materials.Item
import com.corelesser.core.materials.Items
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Inventory 的行为测试（第一步只锁"读取数量"这一条规则）。
 *
 * 一个 @Test 函数就是一条用例：
 *   - 函数名会原样出现在测试报告里，所以写成一句人话；
 *   - 每条用例自己 new 一个 Inventory，互不共享状态；
 *   - assertEquals(期望值, 实际值)，第一个参数写"你希望是多少"。
 */
class InventoryTest {

    @Test
    fun `新库存读任何物品都是 0`() {
        // 准备：一个容量 20、什么都没装的库存
        val inventory = Inventory(20L)

        // 断言：读铁是 0，读钢也是 0
        assertEquals(0L, inventory.findItem(Items.iron))
        assertEquals(0L, inventory.findItem(Items.steel))
    }

    @Test
    fun `表里放了 5 个铁就读得到 5`() {
        val inventory = Inventory(20L)
        inventory.items[Items.iron] = 5L

        assertEquals(5L, inventory.findItem(Items.iron))
        // 铁有 5 个，不代表钢也有
        assertEquals(0L, inventory.findItem(Items.steel))
    }

    @Test
    fun `没放进表里的物品返回 0 而不是崩掉`() {
        val inventory = Inventory(20L)
        // 造一个还没进物品表的物品，模拟"以后新加的物品"
        val copper = Item("copper", "Items.copper")

        assertEquals(0L, inventory.findItem(copper))
    }

    @Test
    fun `同编号但不是同一个实例读不到数量`() {
        val inventory = Inventory(20L)
        inventory.items[Items.iron] = 5L

        // 这不是 Items.iron，而是另一个 new 出来的"铁"
        val anotherIron = Item("iron", "Items.iron")

        // 库存的表按实例身份认键，所以这个对象读不到那 5 个
        assertEquals(0L, inventory.findItem(anotherIron))
    }

    @Test
    fun `放入 0 或负数`() {
        val inventory = Inventory(20L)
        inventory.items[Items.iron] = 5L
        // 放入 0 个，返回 0L，表不变
        assertEquals(0L, inventory.inputItem(Items.iron, 0L))
        assertEquals(5L, inventory.findItem(Items.iron))
        // 放入负数个，返回 0L，表不变
        assertEquals(0L, inventory.inputItem(Items.iron, -1L))
        assertEquals(5L, inventory.findItem(Items.iron))
    }

    @Test
    fun `放入未超出或超出容量的值`() {
        val inventory = Inventory(20L)
        // 现在假设有 18 个铁
        inventory.items[Items.iron] = 18L
        // 放入 3 个，返回 0L，表不变
        assertEquals(0L, inventory.inputItem(Items.iron, 3L))
        assertEquals(18L, inventory.findItem(Items.iron))
        // 放入 2 个，返回 2L，变为 20L
        assertEquals(2L, inventory.inputItem(Items.iron, 2L))
        assertEquals(20L, inventory.findItem(Items.iron))
    }

    @Test
    fun `空仓放入`() {
        val inventory = Inventory(20L)
        // 放入超出上限的数量，输入 21 个，返回 0L，表为空
        assertEquals(0L, inventory.inputItem(Items.iron, 21L))
        assertEquals(0L, inventory.findItem(Items.iron))
    }

    @Test
    fun `取出返回数量`() {
        // 现在物品栏有 5 个铁
        val inventory = Inventory(20L).apply {
            items[Items.iron] = 5L
        }
        // 取出 6 个，返回 0L
        assertEquals(0L, inventory.outputItem(Items.iron, 6L))
        // 取出 5 个，返回 5L，表为空
        assertEquals(5L, inventory.outputItem(Items.iron, 5L))
        assertEquals(0L, inventory.findItem(Items.iron))
        // 取出滚木
        assertEquals(0L, inventory.outputItem(Items.steel, 1L))
    }

    @Test
    fun `取出 0 或负数个`() {
        val inventory = Inventory(20L)
        inventory.items[Items.iron] = 5L
        // 取出 0 个，返回 0L，表不变
        assertEquals(0L, inventory.outputItem(Items.iron, 0L))
        assertEquals(5, inventory.findItem(Items.iron))
        // 取出 -1 个，返回 0L，表不变
        assertEquals(0L, inventory.outputItem(Items.iron, -1L))
        assertEquals(5L, inventory.findItem(Items.iron))
    }

    @Test
    fun `取出少于拥有量的值`() {
        val inventory = Inventory(20L)
        inventory.items[Items.iron] = 5L
        // 取出 3 个，返回 3L，剩余 2L
        assertEquals(3L, inventory.outputItem(Items.iron, 3L))
        assertEquals(2L, inventory.findItem(Items.iron))
    }

    @Test
    fun `取出大于或恰好等于拥有量的值`() {
        val inventory = Inventory(20L)
        inventory.items[Items.iron] = 5L
        // 取出 6 个，返回 0L，表不变
        assertEquals(0L, inventory.outputItem(Items.iron, 6L))
        assertEquals(5L, inventory.findItem(Items.iron))
        // 取出 5 个，返回 5L，变为 0L
        assertEquals(5L, inventory.outputItem(Items.iron, 5L))
        assertEquals(0L, inventory.findItem(Items.iron))
    }

    @Test
    fun `取出滚木`() {
        val inventory = Inventory(20L)
        inventory.items[Items.iron] = 5L
        // 取出钢，返回 0L，表不变
        assertEquals(0L, inventory.outputItem(Items.steel, 5L))
        assertEquals(5L, inventory.findItem(Items.iron))
    }

    @Test
    fun `空库存可以放入物品`() {
        val inventory = Inventory(20L)
        assertEquals(5L, inventory.inputItem(Items.iron, 5L))
        assertEquals(5L, inventory.findItem(Items.iron))
    }
}
