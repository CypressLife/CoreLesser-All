package com.corelesser.core.production

import com.corelesser.core.materials.Item

/**
 * 物品配方类：负责纯物品的配方
 */
class ItemRecipe(
    val time: Float,
    val input: Map<Item, Long>,
    val output: Map<Item, Long>
)