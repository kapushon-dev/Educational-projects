package com.example.passwordmanager.data.local

import com.example.passwordmanager.domain.model.PasswordEntry

val sampleItems = listOf(
    PasswordEntry(
        id = 1,
        serviceName = "Google",
        username = "alex@example.test",
        password = "demo-only-01",
        website = "https://accounts.google.com",
        category = "Пошта",
        notes = "Особистий тестовий обліковий запис"
    ),
    PasswordEntry(
        id = 2,
        serviceName = "GitHub",
        username = "dev@example.test",
        password = "demo-only-02",
        website = "https://github.com",
        category = "Розробка",
        notes = "Обліковий запис для навчальних репозиторіїв"
    ),
    PasswordEntry(
        id = 3,
        serviceName = "Банк",
        username = "demo-client-03",
        password = "demo-only-03",
        website = "https://bank.example.test",
        category = "Фінанси",
        notes = "Демонстраційний запис, це не банківські дані"
    ),
    PasswordEntry(
        id = 4,
        serviceName = "Instagram",
        username = "photo@example.test",
        password = "demo-only-04",
        website = "https://www.instagram.com",
        category = "Соціальні мережі",
        notes = "Тестовий профіль"
    ),
    PasswordEntry(
        id = 5,
        serviceName = "Netflix",
        username = "movies@example.test",
        password = "demo-only-05",
        website = "https://www.netflix.com",
        category = "Розваги",
        notes = "Сімейний тестовий профіль"
    ),
    PasswordEntry(
        id = 6,
        serviceName = "Spotify",
        username = "music@example.test",
        password = "demo-only-06",
        website = "https://www.spotify.com",
        category = "Музика",
        notes = "Підписка для прослуховування музики"
    ),
    PasswordEntry(
        id = 7,
        serviceName = "Steam",
        username = "player@example.test",
        password = "demo-only-07",
        website = "https://store.steampowered.com",
        category = "Ігри",
        notes = "Тестовий ігровий обліковий запис"
    ),
    PasswordEntry(
        id = 8,
        serviceName = "Amazon",
        username = "shopper@example.test",
        password = "demo-only-08",
        website = "https://www.amazon.com",
        category = "Покупки",
        notes = "Навчальний обліковий запис магазину"
    )
)
