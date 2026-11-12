package com.corelesser.core.ecscore

import com.corelesser.core.ecscore.component.Component
import com.corelesser.core.ecscore.entity.Entity
import com.corelesser.core.ecscore.entity.Family
import com.corelesser.core.ecscore.entity.component
import com.corelesser.core.ecscore.entity.componentOrNull
import com.corelesser.core.ecscore.entity.get
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** 测试用的组件：位置 */
private class Position(var x: Float = 0f, var y: Float = 0f) : Component

/** 测试用的组件：计数器 */
private class Counter(var value: Int = 0) : Component

/** 测试"OOP 外观"：外部像普通对象，内部靠委托查组件表 */
private class PositionView(val entity: Entity) {
    var position: Position by entity.component()
    val counter: Counter? by entity.componentOrNull()
}

class EcscoreTest {

    @Test
    fun `创建实体得到不同编号，且能按编号找回`() {
        val world = World()
        val a = world.createEntity()
        val b = world.createEntity()

        assertTrue(a.id != b.id)
        assertSame(a, world.get(a.id))
        assertSame(b, world.get(b.id))
        assertNull(world.get(999L))
    }

    @Test
    fun `挂上组件后查询才能查到`() {
        val world = World()
        val entity = world.createEntity()
        val family = Family.all(Position::class)

        assertEquals(0, world.query(family).size)

        world.attach(entity, Position(1f, 2f))

        assertEquals(1, world.query(family).size)
        assertEquals(1f, world.query(family).first().get<Position>()?.x)
    }

    @Test
    fun `查询结果会随结构变化而失效重建`() {
        val world = World()
        val family = Family.all(Position::class)
        val first = world.query(family)

        world.createEntity()

        val second = world.query(family)
        assertEquals(0, first.size)
        assertEquals(0, second.size)
        // 版本变了，缓存被重建：不是同一个列表对象
        assertTrue(first !== second)
    }

    @Test
    fun `postAdd 在 update 末尾才生效`() {
        val world = World()
        val entity = world.createEntity()
        val family = Family.all(Counter::class)

        world.postAdd(entity, Counter(7))
        assertEquals(0, world.query(family).size)

        world.update(0f)

        assertEquals(1, world.query(family).size)
        assertEquals(7, entity.get<Counter>()?.value)
    }

    @Test
    fun `销毁实体后查不到，组件被清空，监听者收到通知`() {
        val world = World()
        val entity = world.createEntity()
        world.attach(entity, Counter(1))
        var notified: Entity? = null

        world.onDestroy { notified = it }
        world.destroy(entity)
        world.update(0f)

        assertNull(world.get(entity.id))
        assertNull(entity.get<Counter>())
        assertSame(entity, notified)
    }

    @Test
    fun `重复销毁同一个实体只通知一次`() {
        val world = World()
        val entity = world.createEntity()
        var count = 0

        world.onDestroy { count++ }
        world.destroy(entity)
        world.destroy(entity)
        world.update(0f)

        assertEquals(1, count)
    }

    @Test
    fun `flush 期间新增的销毁命令也会被执行`() {
        val world = World()
        val a = world.createEntity()
        val b = world.createEntity()

        // 拆 A 的时候顺手把 B 也拆了（模拟"拆中枢导致通道失效"）
        world.onDestroy { if (it.id == a.id) world.destroy(b) }
        world.destroy(a)
        world.update(0f)

        assertNull(world.get(a.id))
        assertNull(world.get(b.id))
    }

    @Test
    fun `委托让外观类像普通对象一样读写组件`() {
        val world = World()
        val entity = world.createEntity()
        world.attach(entity, Position(3f, 4f))

        val view = PositionView(entity)

        assertEquals(3f, view.position.x)
        view.position = Position(5f, 6f)
        assertEquals(5f, entity.get<Position>()?.x)
    }

    @Test
    fun `必填委托缺组件会抛异常，可空委托返回 null`() {
        val world = World()
        val entity = world.createEntity()
        val view = PositionView(entity)

        assertNull(view.counter)
        assertFailsWith<IllegalStateException> { view.position }
    }
}
