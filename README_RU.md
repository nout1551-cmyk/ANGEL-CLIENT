# ANGEL CLIENT — Windows preview

Репозиторий собирает Windows EXE через GitHub Actions.

## Что умеет текущая версия
- Чёрно-белый интерфейс ANGEL CLIENT.
- Установка Minecraft Java 1.21.11 и Fabric в отдельный каталог `%APPDATA%\\ANGEL-CLIENT\\.minecraft`.
- Запуск установленной Fabric-сборки без обычного Minecraft Launcher.
- Offline-ник для одиночной игры и серверов, разрешающих offline-mode.
- Поле Microsoft OAuth Client ID и вход через официальный сайт Microsoft.
- Поле адреса сервера, настройки памяти и сохранение профиля.

## Честные ограничения
- Для Microsoft-входа требуется собственный публичный OAuth Client ID, зарегистрированный в Microsoft Entra; без него лицензионный вход не заработает. Вход в текущей версии действует только до закрытия лаунчера.
- Произвольный offline-ник не подменяет лицензионный аккаунт и не работает на online-mode серверах.
- Вкладка VISUALS сейчас сохраняет настройки, но игровые ESP/Glow/Fullbright и другие эффекты ещё не реализованы. Не считайте их работающими.
- Java runtime устанавливается средствами Minecraft launcher library при установке игры; первая установка требует интернет и скачивает игровые файлы.
- Это preview-сборка лаунчера, а не законченный клиент с полноценным набором визуальных модулей.

## Получение EXE
Открой вкладку **Actions** в репозитории и дождись завершения workflow **Build ANGEL CLIENT for Windows**. В успешном запуске скачай artifact `ANGEL-CLIENT-Windows`. Внутри будет `ANGEL CLIENT.exe`.

## Локальная сборка
На Windows с Python 3.12 запусти `build-exe.bat`.
