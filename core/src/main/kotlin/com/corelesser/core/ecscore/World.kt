package com.corelesser.core.ecscore

import com.corelesser.core.ecscore.component.Component
import com.corelesser.core.ecscore.entity.Command
import com.corelesser.core.ecscore.entity.Entity
import com.corelesser.core.ecscore.entity.Family
import com.corelesser.core.ecscore.system.System
import kotlin.reflect.KClass

/**
 * 实体世界：持有实体、系统与结构变更命令。
 *
 * 三条约定：
 * 1. 结构性变更（加组件、删组件、删实体）一律走 postAdd / postRemove / destroy，
 *    在本帧末尾 flush 时统一执行，避免遍历途中改集合。
 * 2. 建实体时的初始化可以直接用 attach（此刻没有系统在跑）。
 * 3. query 返回的是缓存列表，调用方只读，不要修改它。
 */
class World {
    // 用 LinkedHashMap：遍历顺序等于创建顺序，方便复现问题
    private val entities = LinkedHashMap<Long, Entity>()
    private var nextID: Long = Long.MIN_VALUE
    private val systems = mutableListOf<System>()
    private val commands = mutableListOf<Command>()
    private val destroyListeners = mutableListOf<(Entity) -> Unit>()
    /** 结构版本号：任何增删都会 +1，query 靠它判断缓存是否过期 */
    private var version = Long.MIN_VALUE
    private val queryCache = HashMap<Family, CachedQuery>()
    private class CachedQuery(val version: Long, val result: MutableList<Entity>)
    val size: Int get() = entities.size
    val allEntities: Collection<Entity> get() = entities.values
    fun createEntity(): Entity {
        val entity = Entity(nextID++)
        entities[entity.id] = entity
        version++
        return entity
    }
    fun get(id: Long): Entity? = entities[id]
    fun contains(id: Long): Boolean = entities.containsKey(id)
    /**
     * 按条件查询实体。结果按版本号缓存：
     * 结构没变就直接返回上次的列表，不再全表扫描。
     */
    fun query(family: Family): List<Entity> {
        val cached = queryCache[family]
        if (cached != null && cached.version == version) return cached.result
        val result = ArrayList<Entity>(entities.size)
        for (entity in entities.values) {
            if (family.matches(entity)) result.add(entity)
        }
        queryCache[family] = CachedQuery(version, result)
        return result
    }
    /** 立刻挂组件：只用于初始化，不要在有系统遍历时调用 */
    fun attach(entity: Entity, component: Component) {
        entity.add(component)
        version++
    }
    fun postAdd(entity: Entity, component: Component) {
        commands += Command.Add(entity, component)
    }
    fun postRemove(entity: Entity, type: KClass<out Component>) {
        commands += Command.Remove(entity, type)
    }
    fun destroy(entity: Entity) {
        commands += Command.Destroy(entity)
    }
    /**
     * 注册销毁回调。删实体前会先通知，
     * 用来清理指向它的关系（例如 P2P 通道指向的装货点被拆了）。
     */
    fun onDestroy(listener: (Entity) -> Unit) {
        destroyListeners += listener
    }
    fun addSystem(system: System): World {
        system.world = this
        systems += system
        return this
    }
    fun update(delta: Float) {
        // 用下标遍历：系统在 update 里 addSystem 也不会炸
        var index = 0
        while (index < systems.size) {
            systems[index].update(delta)
            index++
        }
        flush()
    }
    /**
     * 执行本帧积累的结构变更。
     *
     * 用下标而不是 for-each：销毁回调可能继续 post 新命令，
     * 它们会被追加到列表尾部，这个循环会一并执行。
     */
    private fun flush() {
        var index = 0
        while (index < commands.size) {
            val command = commands[index]
            index++
            when (command) {
                is Command.Add -> {
                    if (!isAlive(command.entity)) continue
                    command.entity.add(command.component)
                    version++
                }
                is Command.Remove -> {
                    if (!isAlive(command.entity)) continue
                    if (command.entity.remove(command.type)) version++
                }
                is Command.Destroy -> destroyNow(command.entity)
            }
        }
        commands.clear()
    }
    private fun destroyNow(entity: Entity) {
        // 重复 destroy 是幂等的
        if (!isAlive(entity)) return
        entities.remove(entity.id)
        version++
        for (listener in destroyListeners) listener(entity)
        entity.clearComponents()
    }
    private fun isAlive(entity: Entity): Boolean = entities[entity.id] === entity
}
