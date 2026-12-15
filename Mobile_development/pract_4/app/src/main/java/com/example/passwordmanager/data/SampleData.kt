package com.example.passwordmanager.data

import com.example.passwordmanager.data.model.Password

// Cards show serviceName, username, and category; details add a masked password, website, and notes.
// The favorite toggle is the detail-screen action.
val sampleItems = listOf(
    Password(
        id = 1,
        serviceName = "Google",
        username = "alex@example.test",
        password = "demo-only-01",
        website = "https://accounts.google.com",
        category = "Пошта",
        notes = "Личный тестовый аккаунт"
    ),
    Password(
        id = 2,
        serviceName = "GitHub",
        username = "dev@example.test",
        password = "demo-only-02",
        website = "https://github.com",
        category = "Разработка",
        notes = "Аккаунт для учебных репозиториев"
    ),
    Password(
        id = 3,
        serviceName = "Банк",
        username = "demo-client-03",
        password = "demo-only-03",
        website = "https://bank.example.test",
        category = "Финансы",
        notes = "Демонстрационная запись, не банковские данные"
    ),
    Password(
        id = 4,
        serviceName = "Instagram",
        username = "photo@example.test",
        password = "demo-only-04",
        website = "https://www.instagram.com",
        category = "Соцсети",
        notes = "Тестовый профиль"
    ),
    Password(
        id = 5,
        serviceName = "Netflix",
        username = "movies@example.test",
        password = "demo-only-05",
        website = "https://www.netflix.com",
        category = "Развлечения",
        notes = "Семейный тестовый профиль"
    ),
    Password(
        id = 6,
        serviceName = "Spotify",
        username = "music@example.test",
        password = "demo-only-06",
        website = "https://www.spotify.com",
        category = "Музыка",
        notes = "Подписка для прослушивания музыки"
    ),
    Password(
        id = 7,
        serviceName = "Steam",
        username = "player@example.test",
        password = "demo-only-07",
        website = "https://store.steampowered.com",
        category = "Игры",
        notes = "Игровой тестовый аккаунт"
    ),
    Password(
        id = 8,
        serviceName = "Amazon",
        username = "shopper@example.test",
        password = "demo-only-08",
        website = "https://www.amazon.com",
        category = "Покупки",
        notes = "Учебная запись магазина"
    )
)

fun findItemById(id: Int): Password? = sampleItems.firstOrNull { it.id == id }
