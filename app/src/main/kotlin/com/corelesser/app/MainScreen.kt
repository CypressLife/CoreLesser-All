package com.corelesser.app

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Sprite
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import ktx.app.clearScreen

/**
 * 游戏的主屏幕
 *
 * 它只做一件事：负责展示所有可以切换的屏幕
 */
class MainScreen: ScreenAdapter() {
    val spriteBatch = SpriteBatch()
    val ironSprite = Sprite(Texture(Gdx.files.internal("Items/iron.png"))).apply {
        setPosition(0f, 0f)
    }
    val steelSprite = Sprite(Texture(Gdx.files.internal("Items/steel.png"))).apply {
        setPosition(32f, 0f)
    }

    override fun render(delta: Float) {
        clearScreen(0.08f, 0.09f,0.11f, 1f)
        spriteBatch.begin()
        ironSprite.draw(spriteBatch)
        steelSprite.draw(spriteBatch)
        spriteBatch.end()
    }
}