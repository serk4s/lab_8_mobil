package edu.lab7.core.navigation

class InMemoryNavigator(initialRoute: AppRoute) : Navigator {
    private var current: AppRoute = initialRoute

    override fun currentRoute(): AppRoute = current

    override fun navigate(route: AppRoute) {
        current = route
    }
}
