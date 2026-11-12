package com.corelesser.core.ecscore.entity

import com.corelesser.core.ecscore.component.Component
import kotlin.reflect.KClass

/**
 * 查询条件：要求实体"同时拥有"这些组件。
 *
 * Family 会被缓存（相同条件返回同一个实例），所以可以放心地
 * 把它存成 System 的字段，而不是每帧 new 一个。
 */
class Family private constructor(
    private val all: List<KClass<out Component>>,
) {
    fun matches(entity: Entity): Boolean = all.all { it in entity.components }
    override fun equals(other: Any?): Boolean = other is Family && other.all == all
    override fun hashCode(): Int = all.hashCode()
    override fun toString(): String =
        "Family(${all.joinToString { it.simpleName ?: "?" }})"
    companion object {
        private val cache = HashMap<List<KClass<out Component>>, Family>()
        fun all(vararg types: KClass<out Component>): Family {
            val key = types.toList()
            return cache.getOrPut(key) { Family(key) }
        }
    }
}
