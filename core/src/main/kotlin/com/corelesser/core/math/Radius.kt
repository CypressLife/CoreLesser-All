package com.corelesser.core.math

import kotlin.math.PI

private const val PI1 = PI
private const val PI2 = PI1 * 2

@JvmInline
value class Radius private constructor(val value: Double) {
    // 构造函数
    companion object {
        fun create(value: Double): Radius = Radius(((value + PI1) % PI2 + PI2) % PI2 - PI1)
    }
    /**
     * 运算：
     * 弧度只有加减使用其他弧度
     * 其余运算为普通数与其操作
     */
    operator fun plus(other: Radius) = create(this.value + other.value)
    operator fun minus(other: Radius) = create(this.value - other.value)
    operator fun times(other: Double) = create(this.value * other)
    operator fun div(other: Double) = create(this.value / other)
    operator fun rem(other: Double) = create(this.value % other)
    operator fun unaryPlus() = create(value)
    operator fun unaryMinus() = create(-value)
    // 比较
    operator fun compareTo(other: Radius) = this.value.compareTo(other.value)
    // 打印
    override fun toString(): String = "${this.value}"
}