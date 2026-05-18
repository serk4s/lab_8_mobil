package edu.lab7.core.navigation

interface Navigator {
    fun currentRoute(): AppRoute
    fun navigate(route: AppRoute)
}
