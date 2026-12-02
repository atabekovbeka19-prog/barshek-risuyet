# Баршек рисует 🎨

Простое Android-приложение для рисования пальцем.

## Возможности
- Рисование на белом холсте
- Палитра цветов
- Регулировка толщины кисти
- Ластик
- Очистка холста
- Сохранение PNG в галерею телефона

## Как открыть
1. Установите Android Studio.
2. Распакуйте проект и откройте папку `BarshekRisuyet` в Android Studio.
3. Дождитесь синхронизации Gradle.
4. Подключите Android-телефон с включённой отладкой по USB или запустите эмулятор.
5. Нажмите **Run**.

## Как загрузить на GitHub
1. Создайте новый пустой репозиторий на https://github.com/new
2. Назовите его `barshek-risuyet`.
3. Загрузите содержимое этой папки в репозиторий (кнопка **Add file → Upload files**) или используйте Git из Android Studio.

Для сборки APK в Android Studio выберите **Build → Build Bundle(s) / APK(s) → Build APK(s)**.


## Бесплатная автоматическая сборка APK через GitHub Actions

В репозитории уже добавлен workflow `.github/workflows/android.yml`.
После добавления Gradle Wrapper (`gradlew`, `gradlew.bat` и папки `gradle/wrapper`) и отправки проекта в GitHub:
1. Откройте вкладку **Actions**.
2. Выберите **Build Android APK**.
3. Нажмите **Run workflow** (или дождитесь сборки после push).
4. Откройте завершённый запуск и скачайте артефакт `BarshekRisuyet-debug-apk`.

GitHub Actions имеет бесплатные лимиты для публичных репозиториев. Соблюдайте лимиты своего аккаунта.


Примечание: сборка в GitHub Actions использует установленный Gradle 8.9, поэтому Gradle Wrapper не требуется.
