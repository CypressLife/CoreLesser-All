package com.corelesser.core.ecscore.system

import com.corelesser.core.ecscore.World

abstract class System {
    lateinit var world: World
        internal set
    open fun update(delta: Float) {}
}