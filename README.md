# Multiverse & TVA — 0.0.10

Мод NeoForge 1.21.1 / Java 21, вдохновлённый сериалом «Локи».

Версия **0.0.3** — каркас + оборудование УВИ: SavedData ветвей, голографический проектор,
трекер Варианта с HUD, улучшенный ResetCharge (15 с), синхронизация ветвей пакетами.

## Архитектура пакетов

```
com.tva.multiverse
├── MultiverseTVA.java        @Mod, точка входа, сборка шин и подписок
├── Constants.java            modid, id измерений, пороги, тайминги
├── registry/
│   ├── ModDataComponents.java   DataComponentType<Integer> TEMPAD_ENERGY
│   ├── ModItems.java           _agent_tempad, he_who_remains_tempad, BlockItems
│   ├── ModBlocks.java           tva_monitor, reset_charge
│   ├── ModBlockEntities.java    ResetChargeBlockEntity
│   ├── ModCreativeTabs.java     вкладка УВИ (unique item доступен только здесь)
│   ├── ModEntityTypes.java      time_door
│   └── ModAttachments.java      AttachmentType<VariantData> VARIANT_DATA
├── data/
│   ├── VariantData.java         убийства, isVariant, причина, ветка, роль агента
│   └── NexusEvent.java          record события (для GUI/пакетов)
├── events/
│   └── NexusEventHandler.java   LivingDeathEvent (5000) + EntityJoinLevelEvent (дракон)
├── items/
│   ├── TemPadBaseItem.java      общая логика заряда и ПКМ
│   ├── AgentTemPadItem.java     обычный темпад (25 заряда за портал)
│   └── HeWhoRemainsTemPadItem.java  бесконечный заряд, уникальный предмет
├── blocks/
│   ├── TvaMonitorBlock.java     список ветвей по ПКМ
│   └── ResetChargeBlock.java    10 с сферы + prune ветки
├── blockentity/
│   └── ResetChargeBlockEntity.java  id ветки и счётчик тиков
├── dimensions/
│   └── DimensionManager.java    реестр ветвей; реальный ServerLevel — в 0.0.2
├── entities/
│   └── TimeDoorEntity.java      портал 15 с (рендер/телепорт — в 0.0.2)
└── network/
    ├── ModPayloads.java         PayloadRegistrar
    ├── NexusAlertPayload.java   звук + сообщение с координатами Варианта
    ├── OpenTemPadScreenPayload.java
    └── OpenMonitorPayload.java
```

## Data Attachments

`ModAttachments.VARIANT_DATA` — `AttachmentType<VariantData>`:

- `.persistent(CODEC, STREAM_CODEC)` — сохранение и синхронизация;
- `.copyOnDeath()` — статус Варианта переживает возрождение;
- `.defaultData(VariantData::new)` — `getData()` не возвращает null.

## События Нексуса

| Триггер | Условие | Результат |
|---|---|---|
| LivingDeathEvent | 5000 убийств игроком | `isVariant = true`, новая ветка, уведомление УВИ |
| EntityJoinLevelEvent | появление EnderDragon (4 кристалла) | атрибуция через кристаллы, ветка, уведомление УВИ |

Уведомление получают игроки в `multiverse_tva:tva` или с ролью `tvaAgent`.

## Измерения

- `minecraft:overworld` — Священная линия времени.
- `multiverse_tva:tva` — датапак, `minecraft:flat` + `the_void`, `fixed_time: 6000` (нет дня и ночи).
- `multiverse_tva:branch_<id>` — создаются менеджером при Событии Нексуса.

## Сборка

```bat
gradlew build
gradlew runClient
```

> Версии `neoforge_version` и `parchment_version` в `gradle.properties` — пример;
> при необходимости обнови их для своей сборки NeoForge 21.1.x.

## План 0.0.2

- Реальные `ServerLevel` для ветвей (сид на основе Overworld) и корректный prune.
- GUI темпадов (`TemPadScreen`), рендер `TimeDoorEntity`, телепортация.
- Полноценный HUD-монитор и копирование координат в темпад.
- Управление временем и мгновенная телепортация для Темпада Того, Кто Остаётся.
