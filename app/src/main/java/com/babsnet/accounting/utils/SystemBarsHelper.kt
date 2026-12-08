package com.babsnet.accounting.utils

import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnAttach
import androidx.core.view.updatePadding

object SystemBarsHelper {

    fun enableEdgeToEdge(activity: ComponentActivity) {
        activity.enableEdgeToEdge()
    }

    fun applySystemBarsPadding(insetsHost: View, vararg targets: View) {
        val paddingTargets = if (targets.isEmpty()) arrayOf(insetsHost) else targets
        val initialPaddings = paddingTargets.map { target ->
            InitialPadding(
                view = target,
                left = target.paddingLeft,
                top = target.paddingTop,
                right = target.paddingRight,
                bottom = target.paddingBottom
            )
        }

        ViewCompat.setOnApplyWindowInsetsListener(insetsHost) { _, insets ->
            val safeDrawing = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())

            initialPaddings.forEach { initial ->
                val targetLeft = initial.left + safeDrawing.left
                val targetTop = initial.top + safeDrawing.top
                val targetRight = initial.right + safeDrawing.right
                val targetBottom = initial.bottom + maxOf(safeDrawing.bottom, ime.bottom)

                if (
                    initial.view.paddingLeft != targetLeft ||
                    initial.view.paddingTop != targetTop ||
                    initial.view.paddingRight != targetRight ||
                    initial.view.paddingBottom != targetBottom
                ) {
                    initial.view.updatePadding(
                        left = targetLeft,
                        top = targetTop,
                        right = targetRight,
                        bottom = targetBottom
                    )
                }
            }

            WindowInsetsCompat.CONSUMED
        }

        insetsHost.doOnAttach(ViewCompat::requestApplyInsets)
    }

    private data class InitialPadding(
        val view: View,
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int
    )
}
