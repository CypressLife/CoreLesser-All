package com.corelesser.core.ecscore.entity

import com.corelesser.core.ecscore.component.Component
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KClass
import kotlin.reflect.KProperty

/**
 * 实体：只有一个编号 + 一张组件表。
 *
 * 约定：实体本身不写玩法逻辑。逻辑要么在 System 里，要么在组件自己的小方法里。
 */
class Entity internal constructor(val id: Long) {
    // 用 KClass 做键：每种组件最多一个实例
    internal val components = HashMap<KClass<out Component>, Component>()
    fun <T : Component> add(component: T): Entity {
        components[component::class] = component
        return this
    }
    fun <T : Component> get(type: KClass<T>): T? {
        @Suppress("UNCHECKED_CAST")
        return components[type] as T?
    }
    fun <T : Component> has(type: KClass<T>): Boolean = components.containsKey(type)
    fun remove(type: KClass<out Component>): Boolean = components.remove(type) != null
    internal fun clearComponents() {
        components.clear()
    }
    override fun toString(): String = "Entity($id)"
}
// reified 版本：entity.get<Inventory>() 比 entity.get(Inventory::class) 顺手
inline fun <reified T : Component> Entity.get(): T? = get(T::class)

inline fun <reified T : Component> Entity.has(): Boolean = has(T::class)

/**
 * 属性委托：让"OOP 外观"类可以写成
 *
 *     class FactoryView(val entity: Entity) {
 *         val stock: Inventory by entity.component()
 *     }
 *
 * 注意 thisRef 故意没用：委托里捕获的是构造时的那个实体，
 * 所以接收者类型写成 Any?，任何类都能拿它当委托。
 * 代价是"用错实体"编译器管不了，靠命名和约定。
 *
 * 组件不存在时直接抛异常——只有"这个组件必须存在"的属性才用它。
 */
fun <T : Component> Entity.component(type: KClass<T>): ReadWriteProperty<Any?, T> {
    val self = this
    return object : ReadWriteProperty<Any?, T> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): T =
            self.get(type) ?: error("$self 缺少组件 ${type.simpleName}（属性 ${property.name}）")

        override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
            self.add(value)
        }
    }
}
/**
 * 可空版本：组件没挂时读到 null，不会抛异常。
 *
 *     val producer: Producer? by entity.componentOrNull()
 *
 * 外观层优先用它——"访问一个不存在的组件"不该让游戏崩。
 */
fun <T : Component> Entity.componentOrNull(type: KClass<T>): ReadWriteProperty<Any?, T?> {
    val self = this
    return object : ReadWriteProperty<Any?, T?> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): T? = self.get(type)

        override fun setValue(thisRef: Any?, property: KProperty<*>, value: T?) {
            if (value == null) self.remove(type) else self.add(value)
        }
    }
}
inline fun <reified T : Component> Entity.component(): ReadWriteProperty<Any?, T> =
    component(T::class)
inline fun <reified T : Component> Entity.componentOrNull(): ReadWriteProperty<Any?, T?> =
    componentOrNull(T::class)
