# Emerald Backpack Wand Fix

Маленький мод-«мостик» для NeoForge 1.21.1. Регистрирует ItemHandler-капабилити
для Emerald Backpack (из Sophisticated Emerald Upgrade), которую забыл
зарегистрировать сам аддон. После установки Construction Wand KOTS (и любой
другой мод, читающий инвентарь через стандартную капабилити) начнёт видеть
содержимое Emerald-рюкзака так же, как видит обычные рюкзаки.

## Почему это работает

Разобрал байткод `net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems`:
метод `registerCapabilities()` регистрирует `IItemHandler` только для
жёстко прописанного списка из 6 предметов (`BACKPACK`, `COPPER_BACKPACK`,
`IRON_BACKPACK`, `GOLD_BACKPACK`, `DIAMOND_BACKPACK`, `NETHERITE_BACKPACK`).
Emerald Backpack добавлен другим модом и в этот список попасть не может, а
сам Sophisticated Emerald Upgrade такую регистрацию нигде не делает (в его
jar-файле нет ни одного упоминания капабилити — только миксины под GUI/Curios/
рендер). Этот мод просто дорегистрирует ту же капабилити тем же способом,
каким это делает сама Sophisticated Backpacks, но для предмета
`ModCompat.EMERALD_BACKPACK` из аддона.

## Сборка

Собрать этот мод внутри моей песочницы я не могу — у неё нет доступа к
`maven.neoforged.net`, откуда качается сам движок NeoForge и тулчейн сборки.
Поэтому нужно собрать его у себя:

1. Установите **JDK 21**.
2. Скачайте пустой **NeoForge MDK 1.21.1** (шаблон проекта):
   https://github.com/neoforged/MDK-NeoForge-Template — либо просто
   используйте этот проект как есть, он уже настроен под гradle-плагин
   `net.neoforged.moddev`.
3. Проверьте версию NeoForge в `build.gradle` (строка `neoForge { version = "21.1.121" }`) —
   поставьте ту же версию NeoForge, что у вас установлена в игре.
4. В папке `libs/` уже лежат обе нужные библиотеки
   (`sophisticatedbackpacks-...jar`, `sophisticated_emerald_upgrade-...jar`) —
   они нужны только для компиляции, в рантайме их подтягивают ваши
   собственные установленные моды.
5. Запустите сборку:
   ```
   ./gradlew build
   ```
6. Готовый jar появится в `build/libs/emerald_backpack_wand_fix-1.0.0.jar` —
   киньте его в папку `mods` рядом с остальными четырьмя модами.

## Порядок загрузки

В `mods.toml` фикса прописаны `ordering = "AFTER"` для sophisticatedbackpacks
и sophisticated_emerald_upgrade — фикс всегда загрузится позже них, это важно,
т.к. он читает их зарегистрированные объекты (`ModCompat.EMERALD_BACKPACK`).

## Если не соберётся

Самая вероятная причина — несовпадение версии `neoForge.version` в
build.gradle с реальной версией NeoForge, под которую скомпилированы два
исходных мода. Если сборка ругается на несовместимость API, попробуйте
version-диапазон `[21.1.0,)` вместо точной версии либо возьмите версию из
`META-INF/neoforge.mods.toml` внутри jar-файла sophisticatedbackpacks
(`versionRange="[21.1.0,)"`).
