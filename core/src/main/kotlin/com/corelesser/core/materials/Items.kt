package com.corelesser.core.materials

class Item(
    val id: String,
    // 暂时只有语言键
    val displayPath: String,
) {
    override fun toString(): String = id
}

object Items {
    val iron = Item("iron", "Items.iron")
    val steel = Item("steel", "Items.steel")
    val all = mapOf<String, Item>(
        iron.id to iron,
        steel.id to steel
    )
    fun find(id: String) = all[id]
}