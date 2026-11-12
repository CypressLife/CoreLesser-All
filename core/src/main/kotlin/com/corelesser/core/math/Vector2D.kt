package com.corelesser.core.math

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

// 弧度正三角函数
fun sin(radius: Radius): Double = sin(radius.value)
fun cos(radius: Radius): Double = cos(radius.value)
fun tan(radius: Radius): Double = tan(radius.value)

// 平面向量，通过一个 Long 存储两个 Float 属性
@JvmInline
value class Vector2D(private val pack: Long) {
    /**
     * 构造函数: 用两个 Float 打包, Long 的高 32 位存储 x 分量, 低 32 位存储 y 分量
     * x 分量在转换并平移后低 32 位全部为 0 而 y 分量在转换后高 32 位可能全部未 1 造成 or 合并后丢失 x 分量, 通过 and 和掩码清空高 32 位
     * 主构造函数为标准数学表述法, 即通过坐标数对描述向量本身的方向与大小, 使用 private 修饰防止语义歧义
     * 次级构造函数通过伴生对象公开并返回一个自身, 所有次级构造函数均使用 public 修饰
     */
    private constructor(x: Float, y: Float): this(
        (x.toRawBits().toLong() shl 32) or (y.toRawBits().toLong() and 0xFFFFFFFFL)
    )
    /**
     * 数对创建
     * 性质创建
     * 投影创建
     */
    companion object {
        fun pair(x: Float, y: Float): Vector2D = Vector2D(x, y)
        fun mole(length: Float, radius: Radius): Vector2D = Vector2D(length * cos(radius).toFloat(), length * sin(radius).toFloat())
        fun shadow(x: Float, radius: Radius): Vector2D = Vector2D(x, x * tan(radius).toFloat())
    }
    // 两个分量
    val x: Float get() = Float.fromBits((pack shr 32).toInt())
    val y: Float get() = Float.fromBits(pack.toInt())
    /**
     * 运算：
     * 向量只有加减法，没有一般乘法
     */
    operator fun plus(other: Vector2D): Vector2D = Vector2D(this.x + other.x, this.y + other.y)
    operator fun minus(other: Vector2D): Vector2D = Vector2D(this.x - other.x, this.y - other.y)
    operator fun times(scale: Float): Vector2D = Vector2D(this.x * scale, this.y * scale)
    operator fun unaryPlus(): Vector2D = Vector2D(this.x, this.y)
    operator fun unaryMinus(): Vector2D = Vector2D(-this.x, -this.y)
    fun dot(other: Vector2D): Float = (this.x * other.x + this.y * other.y)
    // 副本
    fun copy(): Vector2D = Vector2D(this.x, this.y)
    // 面积
    fun lengthArea(): Float = (this.x.pow(2) + this.y.pow(2))
    // 模长
    fun length(): Float = sqrt(lengthArea())
    // 方向
    fun direction(): Radius = Radius.create(atan2(this.y.toDouble(), this.x.toDouble()))
    // 打印
    override fun toString(): String = "(x: ${this.x}, y: ${this.y})"
}