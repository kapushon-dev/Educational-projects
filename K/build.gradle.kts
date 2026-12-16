// Кореневий файл збірки: спільні плагіни для підпроєктів і модулів.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
