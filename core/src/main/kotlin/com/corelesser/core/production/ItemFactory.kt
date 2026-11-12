package com.corelesser.core.production

import com.corelesser.core.entities.ability.buildings.Inventory

class ItemFactory(
    val recipe: ItemRecipe,
    val inventory: Inventory
) {
    var progress: Float = 0f
    var active: Boolean = true
    fun canActive(): Boolean {
        // 防止配方时间是 0 秒
        if (recipe.time <= 0f) return false
        // 先看原料够不够
        for ((item, count) in recipe.input) {
            if (inventory.findItem(item) < count) return false
        }
        // 再看输出行不行
        for ((item, count) in recipe.output) {
            if (inventory.findItem(item) + count > inventory.itemCapacity) return false
        }
        return true
    }
}

class ItemFactoryController {
    val factories = mutableListOf<ItemFactory>()
    fun update(delta: Float) {
        for (factory in factories) {
            if (!factory.active) continue
            if (!factory.canActive()) continue
            factory.progress += delta
            if (factory.progress < factory.recipe.time) continue
            settle(factory)
            factory.progress -= factory.recipe.time
        }
    }
    private fun settle(factory: ItemFactory) {
        // 先输入后输出
        for ((item, count) in factory.recipe.input) {
            factory.inventory.outputItem(item, count)
        }
        for ((item, count) in factory.recipe.output) {
            factory.inventory.inputItem(item, count)
        }
    }
}