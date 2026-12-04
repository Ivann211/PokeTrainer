package com.example.poketrainer.ui.navigation

import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.NavBackStack

class Navigator(
    val backStack: NavBackStack<NavKey>
) {
    fun navigate(key: NavKey) {
        backStack.add(key)
    }

    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun navigateToTopLevel(destination: TopLevelDestination) {
        backStack.clear()
        backStack.add(destination.key)
    }
}