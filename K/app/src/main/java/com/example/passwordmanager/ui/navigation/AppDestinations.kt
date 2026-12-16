package com.example.passwordmanager.ui.navigation

/** Містить сталі маршрути та аргументи навігації застосунку. */
object AppDestinations {
    const val VAULT_ACCESS = "vault-access"
    const val PASSWORD_LIST = "vault"
    const val SETTINGS = "settings"
    const val ADD_PASSWORD = "add"
    const val GENERATOR = "generator"
    const val ROTATION = "rotation"
    const val SECONDARY_CODE = "secondary-code"
    const val PASSWORD_ID_ARGUMENT = "id"
    const val PASSWORD_DETAILS_BASE = "details"
    const val PASSWORD_DETAILS = "$PASSWORD_DETAILS_BASE/{$PASSWORD_ID_ARGUMENT}"

    /** Формує маршрут деталей для запису з указаним ідентифікатором. */
    fun passwordDetails(id: Int): String = "$PASSWORD_DETAILS_BASE/$id"
}
