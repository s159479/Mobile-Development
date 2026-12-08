package edu.ap.tobadtoostay.ui.navigation

/** All routes of the app, so no route is typed twice. */
object Routes {
    // App: one activity, these screens replace each other
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"

    // Customer tabs and the detail screen
    const val DISCOVER = "discover"
    const val MAP = "map"
    const val ORDERS = "orders"
    const val FAVORITES = "favorites"
    const val CUSTOMER_SETTINGS = "customer_settings"
    const val BAG_ID = "bagId"
    const val DETAIL = "detail/{$BAG_ID}"

    // Merchant tabs and the new bag form
    const val MY_BAGS = "my_bags"
    const val MY_STORE = "my_store"
    const val MERCHANT_SETTINGS = "merchant_settings"
    const val NEW_BAG = "new_bag"

    fun detail(bagId: String) = "detail/$bagId"
}
