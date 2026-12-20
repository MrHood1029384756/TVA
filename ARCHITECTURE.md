# Multiverse & TVA — архитектура мода (NeoForge 1.21.1, Java 21)

Мод вдохновлён сериалом «Локи»: Священная линия времени, Агентство временной
вариативности (TVA), События Нексуса, ветвящиеся временные линии.

---

## 1. Общая схема

```
minecraft:overworld                — Священная линия времени
multiversetva:tva                  — штаб-квартира TVA (JSON-измерение, фиксированное время,
                                     пустота/офисный лабиринт)
multiversetva:branch_<id>          — динамические ветки, создаются BranchDimensionManager
```

Поток данных События Нексуса:

```
NexusEventHandler (NeoForge.EVENT_BUS)
   └─► NexusManager.onNexusEvent(type, culprit)
         ├─► PlayerTimelineData: isVariant = true, branchId, причина
         ├─► BranchDimensionManager.createBranch()  → modid:branch_<id>
         └─► NexusAlertPayload → все игроки в TVA-измерении / агенты TVA
               └─► ClientPayloadHandler: звук + сообщение в чат (координаты, ник)
```

---

## 2. Структура пакетов

```
src/main/java/com/multiversetva/
│
├── MultiverseTvaMod.java              — @Mod-класс: регистры, шина событий, PayloadRegistrar
│
├── registry/                          — весь DeferredRegister
│   ├── ModItems.java                  — AgentTemPadItem, HeWhoRemainsTemPadItem, BlockItem'ы
│   ├── ModBlocks.java                 — TvaMonitorBlock, ResetChargeBlock
│   ├── ModCreativeTabs.java           — креативная вкладка мода
│   ├── ModDataComponents.java         — TEMPAD_ENERGY (заряд Темпада, Data Component 1.21)
│   └── ModAttachments.java            — TIMELINE_DATA (AttachmentType для игрока)
│
├── item/                              — предметы
│   ├── TemPadItem.java                — базовый Темпад: заряд (DataComponent), use()
│   ├── AgentTemPadItem.java           — Темпад агента: тратит энергию
│   └── HeWhoRemainsTemPadItem.java    — Темпад Того, Кто Остаётся: бесконечная энергия,
│                                        стирание веток, управление временем (без рецепта)
│
├── block/                             — блоки
│   ├── TvaMonitorBlock.java           — терминал TVA: список веток, копирование координат
│   └── ResetChargeBlock.java          — заряд перезагрузки: таймер 10 с, сфера, зачистка
│
├── attachment/                        — Data Attachments
│   └── PlayerTimelineData.java        — killCount, isVariant, isTvaAgent, branchId, причина;
│                                        сериализация в NBT (INBTSerializable<CompoundTag>)
│
├── event/                             — слушатели NeoForge.EVENT_BUS
│   └── NexusEventHandler.java         — LivingDeathEvent (счёт 5000 убийств),
│                                        кристаллы Края / EntityJoinLevelEvent (дракон)
│
├── nexus/                             — ядро механики Нексуса
│   ├── NexusEventType.java            — DRAGON_REVIVAL, KILL_LIMIT (+ключи локализации)
│   └── NexusManager.java              — генерация события: вариант, ветка, уведомление TVA
│
├── dimension/                         — измерения
│   └── TvaDimensions.java             — ResourceKey<Level> для modid:tva (+branch_<id>)
│
├── branch/                            — менеджер ветвлений (динамические измерения)
│   └── BranchDimensionManager.java    — createBranch() / requestPrune() / список активных
│
└── network/                           — сеть (PayloadRegistrar, SimpleChannel-стиль)
    ├── ModNetworking.java             — регистрация payload'ов, версия "1"
    ├── NexusAlertPayload.java         — сервер → клиент: тревога TVA
    └── ClientPayloadHandler.java      — клиент: звук + HUD-сообщение
```

## 3. Ресурсы (датапак внутри ресурсов)

```
src/main/resources/
├── META-INF/neoforge.mods.toml
├── assets/multiversetva/
│   ├── lang/{en_us,ru_ru}.json
│   └── models/...                     — модели предметов и блоков
└── data/multiversetva/
    ├── dimension/tva.json             — генератор minecraft:flat (пустые слои воздуха),
    │                                    биом the_void
    └── dimension_type/tva.json        — fixed_time 18000 → смена дня/ночи отключена
```

---

## 4. Ключевые механики

### 4.1 События Нексуса (`NexusEventHandler` + `NexusManager`)

| Триггер | Детектор | Порог | Реакция |
|---|---|---|---|
| Возрождение Дракона Края | `RightClickBlock` с END_CRYSTAL в Крае (счёт на игрока) + `EntityJoinLevelEvent` (EnderDragon вне Края) | 4 кристалла | Вариант + ветка |
| Массовое уничтожение | `LivingDeathEvent`, убийца — ServerPlayer, цель — Monster | 5000 убийств | Вариант + ветка |

При срабатывании: `isVariant = true`, создаётся `branch_<id>`, сбрасывается счётчик,
пакет `NexusAlertPayload` рассылается всем, кто в `multiversetva:tva` или помечен
`isTvaAgent`.

### 4.2 Заряд Темпада

В 1.21 заряд хранится как **Data Component** (`TEMPAD_ENERGY`, `Codec.intRange(0, 1000)`),
а не в NBT предмета: синхронизируется с клиентом автоматически, переживёт `datafix`-пути
ваниллы. Отсутствие компонента = полный заряд (новый предмет).

- `TemPadItem.MAX_ENERGY = 1000`, `DOOR_COST = 100`
- `HeWhoRemainsTemPadItem#isInfiniteEnergy() = true` — заряд не списывается, доступны
  расширенные функции.

### 4.3 План реализации по шагам

| Шаг | Содержание | Статус |
|---|---|---|
| 1 | Архитектура, регистрация, аттачменты, NexusEventHandler, заготовка сети/веток | ✅ готово |
| 2 | GUI Темпада (`TemPadScreen` + контейнер/меню), спавн сущности Time Door (15 с, телепортация по хитбоксу) | план |
| 3 | GUI TVA Monitor (список веток, копирование координат в Темпад) | план |
| 4 | Динамическая регистрация `branch_<id>` (ServerLevel по копии Overworld с другим сидом) и зачистка веток | план |
| 5 | Reset Charge: полный цикл (эффект сферы 10 с → prune → возврат агентов в TVA), HWR-функции (прун из GUI, заморозка тиков) | план |

### 4.4 Замечания по дизайну

- **Ветки** `branch_<id>` — именно строковый суффикс id, поэтому `BranchDimensionManager`
  строит `ResourceKey<Level>` динамически; сама регистрация ServerLevel выполняется на шаге 4
  (через модификацию реестров измерений сервера).
- **Розыск TVA**: признак `isVariant` в аттачменте + рассылка координат агентам.
- **Время**: `dimension_type/tva.json` с `fixed_time` — день/ночь в TVA не меняется.

---

## 5. Модуль 0.0.2 — Оборудование УВИ (добавлено)

| Компонент | Реализация |
|---|---|
| `MultiverseSavedData` | `SavedData` на DataStorage Overworld (`multiverse_data`): все ветки `TimelineBranch` (UUID, измерение, Вариант, причина, `BlockPos nexusOrigin`, `instabilityLevel 0..100`, timestamp, последняя позиция Варианта) |
| `MultiverseManager` | Серверный фасад: add/remove ветки, рост нестабильности (конфиг, «Красная черта» 100 + тревога при 80%), периодическая синхронизация, следы Трекера, детонация Заряда |
| `SyncBranchesPayload` | S2C: полный список веток всем игрокам (при изменении, при входе, каждые 5 с) → `ClientMultiverseCache` |
| `ProjectorTrackPayload` | C2S: «Передать данные на Темпад/Трекер» из GUI проектора — привязывает `VariantTrackerItem` |
| `TimelineProjectorBlock` + BE + BER | Голограмма над блоком (1.5–2.5): оранжево-белая Священная линия (`RenderType.lines()`), изогнутые фиолетовые ветвления по данным клиентского кэша; >80% — красная мигающая линия. ПКМ — GUI-карта мультивселенной (`TimelineProjectorScreen`): список веток, шкала «Красной черты», координаты Варианта, кнопка передачи на Трекер |
| `VariantTrackerItem` | Цель — Data Component `TRACKED_VARIANT`; HUD-слой: цель, измерение, дистанция, стрелка направления; сервер в 50 блоках подсвечивает Варианта частицами FLAME (только держателю). Привязка: из GUI проектора или `/tva track <player>` |
| `ResetChargeBlockEntity` | Таймер 15 с: тикающий звук + расширяющаяся фиолетовая сфера (клиент). Детонация: игроки без иммунитета (креатив/агент УВИ) уходят по конфигу (`SACRED_SPAWN`/`TVA_VOID`), ветка удаляется из SavedData (исчезает с голограммы), измерение помечается на выгрузку |
| `/tva track <player>`, `/tva untrack` | Команды агентов УВИ (permission 2) |
| `TVAConfig` | `resetDestination` (SACRED_SPAWN / TVA_VOID), `instabilityPerSecond` |
