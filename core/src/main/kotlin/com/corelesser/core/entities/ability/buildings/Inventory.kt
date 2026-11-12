package com.corelesser.core.entities.ability.buildings

import com.corelesser.core.materials.Item

/**
 * 库存：负责存放物品的功能
 */
class Inventory(
    val itemCapacity: Long
) {
    val items = mutableMapOf<Item, Long>()
    fun findItem(item: Item): Long {
        return items[item] ?: 0L
    }
    fun inputItemCan(item: Item, inputCount: Long): Boolean =
        inputCount > 0L && findItem(item) + inputCount <= itemCapacity
    fun outputItemCan(item: Item, outputCount: Long): Boolean =
        outputCount > 0L && findItem(item) >= outputCount
    fun inputItem(item: Item, inputCount: Long): Long {
        if (!inputItemCan(item, inputCount)) return 0L
        val count = findItem(item)
        items[item] = count + inputCount
        return inputCount
    }
    fun outputItem(item: Item, outputCount: Long): Long {
        if (!outputItemCan(item, outputCount)) return 0L
        val count = findItem(item)
        if (count - outputCount == 0L) items.remove(item) else items[item] = count - outputCount
        return outputCount
    }
}