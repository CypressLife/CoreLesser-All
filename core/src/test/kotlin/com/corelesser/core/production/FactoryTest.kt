package com.corelesser.core.production

import com.corelesser.core.entities.ability.buildings.Inventory
import com.corelesser.core.materials.Items
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * ItemFactory / ItemFactoryController 的行为测试。
 *
 * 时间怎么来：不靠真实时间，靠我们自己"手摇"——
 * 一次 update(0.05f) 就是 0.05 秒，摇 200 次就是 10 秒。
 * 这样每次跑出来的数字都一样，失败也能复现。
 */
class FactoryTest {

    // 每秒产 2 铁
    private val ironRecipe = ItemRecipe(
        time = 1f,
        input = emptyMap(),
        output = mapOf(Items.iron to 2L),
    )

    // 每秒吃 3 铁产 1 钢
    private val steelRecipe = ItemRecipe(
        time = 1f,
        input = mapOf(Items.iron to 3L),
        output = mapOf(Items.steel to 1L),
    )

    /** 摇 [seconds] 秒，每步 0.05 秒 */
    private fun runSeconds(controller: ItemFactoryController, seconds: Float) {
        val steps = (seconds / 0.05f).toInt()
        repeat(steps) { controller.update(0.05f) }
    }

    @Test
    fun `B1 空库存跑 10 秒得 20 铁`() {
        val inventory = Inventory(20L)
        val factory = ItemFactory(ironRecipe, inventory)
        val controller = ItemFactoryController().apply { factories.add(factory) }

        runSeconds(controller, 10f)

        assertEquals(20L, inventory.findItem(Items.iron))
    }

    @Test
    fun `B2 没有原料时进度冻结`() {
        val inventory = Inventory(20L)
        val factory = ItemFactory(steelRecipe, inventory)
        val controller = ItemFactoryController().apply { factories.add(factory) }

        runSeconds(controller, 10f)

        assertEquals(0L, inventory.findItem(Items.steel))
        assertEquals(0f, factory.progress)
    }

    @Test
    fun `不足一秒不结算，满一秒才结算`() {
        val inventory = Inventory(20L)
        val factory = ItemFactory(ironRecipe, inventory)
        val controller = ItemFactoryController().apply { factories.add(factory) }

        runSeconds(controller, 0.95f)
        assertEquals(0L, inventory.findItem(Items.iron))

        runSeconds(controller, 0.1f)
        assertEquals(2L, inventory.findItem(Items.iron))
    }

    @Test
    fun `B1 与 B2 共用库存时，铁被吃完变成钢`() {
        val inventory = Inventory(20L)
        val b1 = ItemFactory(ironRecipe, inventory)
        val b2 = ItemFactory(steelRecipe, inventory)
        val controller = ItemFactoryController().apply {
            factories.add(b1)
            factories.add(b2)
        }

        runSeconds(controller, 10f)

        val steel = inventory.findItem(Items.steel)
        val iron = inventory.findItem(Items.iron)

        // 10 秒里 B1 产 20 铁，B2 每 3 铁产 1 钢：最多 6 钢
        assertTrue(steel in 5L..6L, "钢应在 5~6 之间，实际 $steel")
        assertEquals(20L - steel * 3L, iron)
    }

    @Test
    fun `产物放不下时不再吃原料`() {
        // 每秒 1 铁 → 3 钢，容量 5：产到 3 钢后再产就会超容量
        val recipe = ItemRecipe(
            time = 1f,
            input = mapOf(Items.iron to 1L),
            output = mapOf(Items.steel to 3L),
        )
        val inventory = Inventory(5L).apply { items[Items.iron] = 5L }
        val factory = ItemFactory(recipe, inventory)
        val controller = ItemFactoryController().apply { factories.add(factory) }

        runSeconds(controller, 10f)

        // 第一炉：铁 4、钢 3；第二炉钢会到 6 > 容量 5，于是卡住
        assertEquals(3L, inventory.findItem(Items.steel))
        assertEquals(4L, inventory.findItem(Items.iron))
    }

    @Test
    fun `一帧 10 秒也只结算一次`() {
        val inventory = Inventory(20L)
        val factory = ItemFactory(ironRecipe, inventory)
        val controller = ItemFactoryController().apply { factories.add(factory) }

        controller.update(10f)

        assertEquals(2L, inventory.findItem(Items.iron))
    }

    @Test
    fun `停用的工厂不生产`() {
        val inventory = Inventory(20L)
        val factory = ItemFactory(ironRecipe, inventory).apply { active = false }
        val controller = ItemFactoryController().apply { factories.add(factory) }

        runSeconds(controller, 10f)

        assertEquals(0L, inventory.findItem(Items.iron))
    }

    @Test
    fun `产出受容量限制，不会超上限`() {
        val inventory = Inventory(2L)
        val factory = ItemFactory(ironRecipe, inventory)
        val controller = ItemFactoryController().apply { factories.add(factory) }

        runSeconds(controller, 10f)

        assertEquals(2L, inventory.findItem(Items.iron))
    }

    @Test
    fun `恰好够一炉时扣光原料并出产物`() {
        val inventory = Inventory(20L).apply { items[Items.iron] = 3L }
        val factory = ItemFactory(steelRecipe, inventory)
        val controller = ItemFactoryController().apply { factories.add(factory) }

        runSeconds(controller, 1f)

        assertEquals(1L, inventory.findItem(Items.steel))
        assertEquals(0L, inventory.findItem(Items.iron))
    }
}
