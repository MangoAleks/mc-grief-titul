[![English below](https://img.shields.io/badge/English_below-%E2%86%93-2563eb?style=for-the-badge)](#english)

# TitleMenu

Серверный плагин для Minecraft Java 1.21.11. Игрок выбирает один из **56 титулов в 8 разделах**, покупает его за 500 риликов через PlayerPoints или получает в награду. Титул можно показать справа от ника в чате и над головой. Клиентские моды не нужны.

## Как пользоваться

Откройте меню командой `/titul` или `/tituls`. Выберите раздел и титул. Перед первой покупкой появится окно подтверждения. Смена и снятие купленных титулов бесплатны.

| Кнопка | Действие |
| --- | --- |
| Эндер-сундук | Открыть «Мои титулы». По умолчанию каждый непустой раздел занимает одну страницу. |
| Воронка | ЛКМ переключает режим вперёд, ПКМ — назад. Доступны разделы, общий список, алфавит и случайный порядок. |
| Подзорная труба | Найти титул по названию или его части среди всех покупок. |
| Ведро молока | Сбросить поиск. |
| Барьер | Снять активный титул и сохранить его в коллекции. |
| Знак «!» | Посмотреть баланс и активный титул. |

## Сборка и установка

В репозитории хранятся исходники. Для сборки нужны PowerShell 7, JDK 25 и каталог уже запускавшегося сервера Leaf 1.21.11. Рядом с папкой `libraries` должны находиться `plugins/PlaceholderAPI.jar` и `plugins/PlayerPoints.jar`. Плагин проверялся с PlayerPoints 3.3.5.

Из корня проекта выполните команду, подставив свои пути.

```powershell
./build-all.ps1 -Libraries 'C:\Minecraft\libraries' -Jdk 'C:\Program Files\Java\jdk-25.0.2'
```

Скрипт запускает тесты покупок и создаёт четыре варианта в `build/releases/`.

| Эмблема | Русский | Английский | Команда с установленным ресурспаком |
| --- | --- | --- | --- |
| FG | FG-RU | FG-EN | `/titul fg` |
| RW | RW-RU | RW-EN | `/titul rw` |

1. Остановите сервер и сохраните резервную копию данных игроков.
2. Установите PlaceholderAPI и PlayerPoints. Скопируйте **один** JAR TitleMenu в `plugins/`. При обновлении уберите старый JAR.
3. Запустите сервер. Право `titlemenu.open` по умолчанию есть у всех. Если сервер ограничивает команды, разрешите `/titul` и `/tituls`.

Все варианты используют одни и те же данные игроков. При смене языка или эмблемы купленные титулы и выбранный режим сортировки сохраняются.

## Оформление меню

Обычное меню работает без ресурспака. При прямом локальном подключении через `127.0.0.1` плагин предлагает встроенный ресурспак через порт `28463`. Для игры через интернет включите соответствующий файл `*-pack.zip` на клиенте и используйте команду из таблицы. Включайте только один вариант одновременно.

Значок валюты U+A403 требует отдельного серверного шрифта. Без него вместо значка может появиться квадрат. Числовой баланс остаётся видимым.

## Чат, TAB и кейсы

- **Чат.** В формате чата с поддержкой PlaceholderAPI поставьте `%fgtitle_chat%` сразу после ника, например `%player_name%%fgtitle_chat% &8» &f%message%`. Пробел перед титулом уже включён. Синтаксис сообщения зависит от плагина чата.
- **TAB.** Для титула над головой добавьте `%fgtitle_chat%` в начало `tagsuffix` в `plugins/TAB/groups.yml`. Плейсхолдер одинаковый для FG и RW.
- **Кейсы.** DreamCases или другой плагин наград может выполнить команду от консоли для игрока в сети. Замените `%player%` на переменную ника вашего плагина и укажите точное название титула.

```text
titlemenu:titul grant %player% God Mode
```

Команда добавляет титул в коллекцию без списания очков. Повторный выигрыш не меняет баланс и не создаёт вторую копию.

---

## English

TitleMenu is a server-side plugin for Minecraft Java 1.21.11. Players can choose from **56 titles in 8 categories**, buy a title for 500 PlayerPoints or win it as a reward. Titles can appear after the player’s name in chat and above their head. No client mods are required.

### Using the menu

Run `/titul` or `/tituls`. Pick a category and a title. The first purchase requires confirmation. Equipping and removing owned titles is free.

| Control | Action |
| --- | --- |
| Ender Chest | Open My Titles. Each nonempty category gets a separate page by default. |
| Hopper | Left-click to cycle forward and right-click to go back. Choose categories, catalog order, alphabetical order or shuffle. |
| Spyglass | Search all owned titles by full or partial name. |
| Milk bucket | Clear the search. |
| Barrier | Unequip the active title and keep it in your collection. |
| Exclamation mark | Check your balance and active title. |

### Build and installation

This repository contains source code. You need PowerShell 7, JDK 25 and a Leaf 1.21.11 server that has already downloaded its libraries. The directory containing `libraries` must also contain `plugins/PlaceholderAPI.jar` and `plugins/PlayerPoints.jar`. The plugin was tested with PlayerPoints 3.3.5.

Run the following command from the project root using your local paths.

```powershell
./build-all.ps1 -Libraries 'C:\Minecraft\libraries' -Jdk 'C:\Program Files\Java\jdk-25.0.2'
```

The script runs the purchase tests and builds four editions in `build/releases/`.

| Emblem | Russian | English | Command with the pack installed |
| --- | --- | --- | --- |
| FG | FG-RU | FG-EN | `/titul fg` |
| RW | RW-RU | RW-EN | `/titul rw` |

1. Stop the server and back up player data.
2. Install PlaceholderAPI and PlayerPoints. Copy **one** TitleMenu JAR into `plugins/`. Remove the old JAR when upgrading.
3. Start the server. Everyone has `titlemenu.open` by default. If you use a command allowlist, allow both `/titul` and `/tituls`.

All editions share player data. Switching language or emblem preserves owned titles and sort preferences.

### Menu appearance

The standard menu works without a resource pack. For direct local connections through `127.0.0.1`, the plugin offers its embedded pack on port `28463`. For remote play, enable the matching `*-pack.zip` on the client and use the command in the table. Enable only one edition at a time.

The currency symbol U+A403 requires a separate server font. Without it, a square may appear instead of the icon. The numeric balance remains visible.

### Chat, TAB and crates

- **Chat.** In a PlaceholderAPI-compatible chat format, place `%fgtitle_chat%` immediately after the player name, for example `%player_name%%fgtitle_chat% &8» &f%message%`. The title includes its leading space. Message syntax depends on the chat plugin.
- **TAB.** For overhead titles, add `%fgtitle_chat%` at the start of `tagsuffix` in `plugins/TAB/groups.yml`. FG and RW use the same placeholder.
- **Crates.** DreamCases or another rewards plugin can run the following command from the console for an online player. Use your plugin’s player name variable in place of `%player%` and specify the exact title name.

```text
titlemenu:titul grant %player% God Mode
```

The command adds the title to the collection without charging points. A duplicate leaves the balance unchanged and does not create another copy.
