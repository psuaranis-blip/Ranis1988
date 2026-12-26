# Побег Колобка v1.2 (готов к облачной сборке APK без ПК)

В проект уже добавлены:
- 17 векторных спрайтов в `app/src/main/res/drawable/`
- `gradle.properties` для сборки AndroidX / Compose
- `.github/workflows/build.yml` для автоматической сборки APK через **GitHub Actions** (Gradle 8.9 и JDK 17 ставятся на сервере автоматически — `gradlew` не нужен).

## Как получить APK прямо на смартфоне
1. Создайте новый репозиторий на GitHub в браузере телефона.
2. Загрузите туда распакованные файлы из папки `KolobokEscape` (включая скрытую папку `.github/workflows/build.yml`).
3. Откройте вкладку **Actions** в репозитории и дождитесь завершения задачи **Build Android APK**.
4. Скачайте артефакт `KolobokEscape-debug-apk`, распакуйте и установите `app-debug.apk`.
