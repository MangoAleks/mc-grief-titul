# TitleMenu 0.7.7

A Minecraft Java 1.21.11 server plugin with 56 titles in eight categories. The central Ender Chest opens My Titles, a personal collection with one page per nonempty category by default. Left-click the hopper to cycle through categories, catalog order, alphabetical order and shuffle. Right-click to cycle backwards. Preferences are saved per player. Click the spyglass to search all purchases by name. Use the milk bucket to clear the filter. Players can preview a title, confirm a one-time purchase for 500 PlayerPoints, switch between owned titles and clear the active title.

| Edition | Emblem | Interface | Manual pack command |
| --- | --- | --- | --- |
| FG-RU | FG | Русский | `/titul fg` |
| FG-EN | FG | English | `/titul fg` |
| RW-RU | RW | Русский | `/titul rw` |
| RW-EN | RW | English | `/titul rw` |

## Installation

1. Stop the server and back up player data. The build targets Leaf 1.21.11. The original installation uses Java 25, PlaceholderAPI and PlayerPoints 3.3.5.
2. Install PlaceholderAPI and PlayerPoints. Place **one** TitleMenu JAR in the server's `plugins` directory. Remove any older TitleMenu JAR before switching editions.
3. Start the server and open `/titul` or `/tituls`. The permission `titlemenu.open` defaults to everyone. If a command allowlist is installed, add both commands.
4. To show titles after player names, insert `%fgtitle_chat%` immediately after the player name or suffix in a PlaceholderAPI-compatible chat formatter. For example, `%player_name%%fgtitle_chat% &8» &f%message%` works with DreamChat. Adjust message syntax for other formatters. The title includes its own leading space.

All editions use the same persistent player keys and title names. Ownership is stored in player data. A purchased title can be equipped again at no cost. English and Russian editions share the same PlayerPoints economy.

## Resource packs

Each JAR includes its own menu pack. Local players connecting from 127.0.0.1 can accept the optional pack from the built-in loopback HTTP server on port 28463. Remote players see the standard inventory interface by default. To use the decorative frame remotely, install the matching `*-pack.zip` in the client's resource packs, enable it and run the manual command in the table. Use only one menu pack at a time.

The menu pack covers the frame, headings and help icon. The small currency glyph U+A403 in the balance tooltip comes from the original server's separate resource pack. On other servers it may appear as a missing character. The numeric balance still works.

## Build all editions

Use PowerShell 7 and JDK 25. Supply a Leaf 1.21.11 server directory with downloaded libraries and adjacent `plugins/PlaceholderAPI.jar` and `plugins/PlayerPoints.jar`. Dependencies are not bundled.

```powershell
./build-all.ps1 -Libraries 'C:\Minecraft\libraries' -Jdk 'C:\Program Files\Java\jdk-25.0.2'
```

The script generates each edition in an isolated folder, compiles the plugin, runs purchase tests, and writes JARs, standalone packs and background previews to `build/releases`. The base source is FG-RU. Translation and emblem changes are applied to temporary build copies. The internal font namespace and chat placeholder stay the same for compatibility.

## Установка

Выберите один JAR. Для работы нужны PlaceholderAPI и PlayerPoints. Эндер-сундук в центре открывает «Мои титулы» со всеми покупками игрока. По умолчанию на каждой странице один раздел. ЛКМ по воронке переключает порядок показа покупок по разделам, подряд, по алфавиту или вразброс. ПКМ переключает режимы в обратном порядке. Выбор сохраняется для каждого игрока. Подзорная труба открывает поиск по названию, ведро молока сбрасывает фильтр. Основные команды — `/titul` и `/tituls`. В формате чата добавьте `%fgtitle_chat%` сразу после ника. Для игры через интернет можно включить подходящий архив `*-pack.zip` в настройках ресурспаков Minecraft и воспользоваться командой из таблицы. Без ресурспака доступно обычное меню. При смене версии сохраняйте данные игроков и ставьте только один вариант плагина.

For TAB nametags, insert `%fgtitle_chat%` at the start of `tagsuffix` in `plugins/TAB/groups.yml`.
Чтобы показать титул справа от ника над головой, добавьте `%fgtitle_chat%` в начало `tagsuffix` в `plugins/TAB/groups.yml`.

DreamCases может выдать титул онлайн-игроку через консоль командой `titlemenu:titul grant %player% God Mode`. Используйте точное название. Повтор не меняет коллекцию или баланс.
Use `titlemenu:titul grant %player% God Mode` from the server console for an online player. Use the exact title name. A duplicate leaves ownership and balance unchanged.
