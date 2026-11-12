package com.corelesser.core.ecscore.entity

import com.corelesser.core.ecscore.component.Component
import kotlin.reflect.KClass

/**
 * 结构变更指令：负责实体的组件变更
 */
sealed interface Command {
    data class Add(val entity: Entity, val component: Component) : Command
    data class Remove(val entity: Entity, val type: KClass<out Component>) : Command
    data class Destroy(val entity: Entity) : Command
}