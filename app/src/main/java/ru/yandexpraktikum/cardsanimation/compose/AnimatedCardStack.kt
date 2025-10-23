package ru.yandexpraktikum.cardsanimation.compose

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import ru.yandexpraktikum.cardsanimation.model.CardData
import kotlin.math.abs

/**
 * Метод для вычисления поворота карты в конкретной позиции
 */
fun calculateCardRotation(
    cardIndex: Int,
    cardCount: Int,
    isRotated: Boolean
): Float {
    if (cardCount <= 1) return 0f

    return if (isRotated) {
        val angleStep = 180f / (cardCount - 1)
        90f - (cardIndex * angleStep)
    } else {
        val angleStep = 45f / (cardCount - 1)
        22.5f - (cardIndex * angleStep)
    }
}

data class CardSwapAnimationState(
    val isAnimating: Boolean = false,
    val animationStep: Int = 0
)

fun handleVerticalSwipe(
    verticalDragDistance: Float,
    onFanStateChange: (Boolean) -> Unit
) {
    onFanStateChange.invoke(verticalDragDistance < 0f)
}

@Composable
fun AnimatedCardStack(cards: List<CardData>) {
    val cardCount = cards.size
    var isRotated by remember { mutableStateOf(false) }

    var animationState by remember { mutableStateOf(CardSwapAnimationState()) }

    var verticalDragOffset = 0F
    var horizontalDragOffset = 0F


    var currentCard by remember { mutableStateOf(cards) }

    fun handleHorizontalSwipe(
        horizontalDragDistance: Float,
        onCardsReorder: (List<CardData>) -> Unit
    ) {
        if (horizontalDragDistance > 0f) {
            onCardsReorder.invoke(reorderCards(currentCard))
        }
    }

    Box(
        modifier = Modifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        if (!animationState.isAnimating) {
                            val threshold = 100f
                            val isVerticalDominant = abs(verticalDragOffset) > abs(horizontalDragOffset)
                            val isHorizontalDominant = !isVerticalDominant

                            when {
                                isVerticalDominant && abs(verticalDragOffset) > threshold -> {
                                    handleVerticalSwipe(
                                        verticalDragDistance = verticalDragOffset,
                                        onFanStateChange = { newFanState -> isRotated = newFanState }
                                    )
                                }
                                isHorizontalDominant && abs(horizontalDragOffset) > threshold -> {
                                    handleHorizontalSwipe(
                                        horizontalDragDistance = horizontalDragOffset,
                                        onCardsReorder = { it ->
                                            // TODO: Заменить анимированной версией в следующих этапах
                                            currentCard = it

                                            animationState = CardSwapAnimationState(
                                                animationStep = 1,
                                                isAnimating = true
                                            )
                                        }
                                    )
                                }
                            }
                        }
                        verticalDragOffset = 0f
                        horizontalDragOffset = 0f
                    }
                ) { _, dragAmount ->
                    verticalDragOffset += dragAmount.y
                    horizontalDragOffset += dragAmount.x
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        currentCard.forEachIndexed { i, cardData ->
            key(cardData.imageResId) {
                val targetRotation = calculateCardRotation(i, cardCount, isRotated)

                AnimatedCard(
                    cardIndex = i,
                    targetRotation = targetRotation,
                    cardData = cardData,
                    isAnimating = animationState.isAnimating,
                    animationStep = animationState.animationStep,
                    onAnimationStepComplete = {
                        animationState = when(it){
                            1 -> {
                                CardSwapAnimationState(
                                    animationStep = it + 1,
                                    isAnimating = true
                                )
                            }

                            2 -> {
                                CardSwapAnimationState(
                                    animationStep = it + 1,
                                    isAnimating = true
                                )
                            }

                            3 -> {
                                CardSwapAnimationState(
                                    animationStep = 0,
                                    isAnimating = false
                                )
                            }
                            else -> throw IllegalStateException("Animation step $it not found")
                        }
                    }
                )
            }
        }
    }
}

// Простая функция перестановки карт
fun reorderCards(cards: List<CardData>): List<CardData> {
    return cards.drop(1) + cards.first()
}