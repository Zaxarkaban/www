# 📚 Детальная структура проекта "Дни рождения"

## 🗂️ Общая архитектура

Приложение использует **MVVM (Model-View-ViewModel)** архитектуру с разделением на слои:

```
app/src/main/java/com/example/a2_vers/
├── 📱 MainActivity.kt              # Точка входа в приложение
├── 🎂 BirthdayApp.kt               # Application класс (инициализация)
├── 🏭 ViewModelFactory.kt          # Фабрика для создания ViewModels
│
├── 📊 data/                        # СЛОЙ ДАННЫХ
│   ├── local/                      # Локальное хранение (Room)
│   │   ├── entity/                 # Модели для БД
│   │   ├── dao/                    # Интерфейсы доступа к БД
│   │   └── database/               # Настройка БД
│   ├── mapper/                     # Преобразование Entity ↔ Domain
│   ├── repository/                 # Репозиторий (единая точка доступа)
│   └── datastore/                  # DataStore (не используется)
│
├── 🎯 domain/                      # СЛОЙ БИЗНЕС-ЛОГИКИ
│   └── model/                      # Domain модели
│
├── 🎨 ui/                          # СЛОЙ ПРЕДСТАВЛЕНИЯ
│   ├── screen/                     # Экраны приложения
│   ├── components/                 # Переиспользуемые компоненты
│   ├── viewmodel/                  # ViewModels (логика UI)
│   └── theme/                      # Темизация
│
├── 🔔 notifications/               # СИСТЕМА УВЕДОМЛЕНИЙ
│   ├── NotificationHelper.kt       # Создание уведомлений
│   ├── NotificationScheduler.kt    # Планирование проверок
│   └── BirthdayReminderWorker.kt  # Фоновая задача
│
└── 🧭 navigation/                  # НАВИГАЦИЯ
    └── NavGraph.kt                 # Граф навигации
```

---

## 📱 ТОЧКА ВХОДА

### `MainActivity.kt`
**Назначение:** Главная активность приложения, точка входа

**Что делает:**
- Запрашивает разрешение на уведомления (Android 13+)
- Включает Edge-to-Edge режим (полноэкранный)
- Устанавливает Compose UI
- Создает ViewModels через фабрику
- Передает управление навигации

**Ключевые части:**
```kotlin
// Запрос разрешения на уведомления
requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)

// Получение Application класса
val app = application as BirthdayApp

// Создание ViewModels с зависимостями
val listViewModel: BirthdayListViewModel = viewModel(
    factory = ViewModelFactory(...)
)
```

---

## 🎂 ИНИЦИАЛИЗАЦИЯ ПРИЛОЖЕНИЯ

### `BirthdayApp.kt`
**Назначение:** Application класс, инициализирует компоненты при старте

**Что делает:**
- Создает базу данных (lazy - только при первом обращении)
- Создает репозиторий (lazy)
- Создает планировщик уведомлений (lazy)
- Запускает периодическую проверку уведомлений

**Паттерн Singleton:**
- Все компоненты создаются один раз и переиспользуются
- `by lazy` - отложенная инициализация (создается при первом обращении)

**Жизненный цикл:**
```
onCreate() → startPeriodicCheck() → WorkManager запускается каждый час
```

---

## 🏭 ФАБРИКА VIEWMODELS

### `ViewModelFactory.kt`
**Назначение:** Создает ViewModels с передачей зависимостей

**Проблема, которую решает:**
- ViewModels не могут иметь конструкторы с параметрами напрямую
- Нужно передать Repository и NotificationScheduler

**Как работает:**
```kotlin
// ViewModelProvider.Factory - стандартный интерфейс Android
override fun <T : ViewModel> create(modelClass: Class<T>): T {
    return when {
        modelClass.isAssignableFrom(BirthdayListViewModel::class.java) -> {
            BirthdayListViewModel(repository) as T
        }
        // ...
    }
}
```

**Использование:**
- В MainActivity создается фабрика с зависимостями
- Передается в `viewModel(factory = ...)`
- Compose автоматически создает ViewModel через фабрику

---

## 📊 СЛОЙ ДАННЫХ (DATA LAYER)

### 🗄️ `data/local/entity/BirthdayEntity.kt`
**Назначение:** Модель для базы данных Room

**Что это:**
- `@Entity` - аннотация Room для создания таблицы
- `tableName = "birthdays"` - имя таблицы в БД
- `@PrimaryKey(autoGenerate = true)` - автоинкремент ID

**Поля:**
- `id: Long` - уникальный идентификатор (автогенерация)
- `name: String` - имя человека
- `birthday: Long` - дата рождения (timestamp в миллисекундах)
- `note: String?` - заметка (nullable, может быть null)
- `reminderDays: Int` - за сколько дней напоминать

**Почему Long для даты?**
- Room не поддерживает Date напрямую
- Храним timestamp (миллисекунды с 1970 года)
- Преобразуем в Date через Mapper

---

### 🔌 `data/local/dao/BirthdayDao.kt`
**Назначение:** Интерфейс для работы с базой данных (Data Access Object)

**Что делает:**
- Определяет SQL-запросы через аннотации Room
- Room автоматически создает реализацию этого интерфейса

**Методы:**

1. **`getAllBirthdays(): Flow<List<BirthdayEntity>>`**
   - Получает все записи
   - `Flow` - реактивный поток (автоматически обновляется при изменении БД)
   - Сортировка: `ORDER BY birthday ASC`

2. **`getBirthdayById(id: Long): BirthdayEntity?`**
   - Получает одну запись по ID
   - `suspend` - асинхронная функция (корутина)
   - Возвращает `null` если не найдено

3. **`insertBirthday(entity): Long`**
   - Добавляет новую запись
   - `onConflict = REPLACE` - при конфликте заменяет
   - Возвращает ID новой записи

4. **`updateBirthday(entity)`**
   - Обновляет существующую запись
   - Ищет по ID и обновляет поля

5. **`deleteBirthday(entity)`**
   - Удаляет запись из БД

**Почему Flow?**
- Автоматически уведомляет UI об изменениях
- Не нужно вручную обновлять список после добавления/удаления

---

### 🗃️ `data/local/database/BirthdayDatabase.kt`
**Назначение:** Настройка и создание базы данных Room

**Что делает:**
- Настраивает Room Database
- Реализует паттерн Singleton (один экземпляр на все приложение)
- Предоставляет доступ к DAO

**Аннотации:**
```kotlin
@Database(
    entities = [BirthdayEntity::class],  // Какие таблицы есть
    version = 1,                         // Версия схемы БД
    exportSchema = false                  // Не экспортируем схему
)
```

**Паттерн Singleton:**
```kotlin
@Volatile
private var INSTANCE: BirthdayDatabase? = null

fun getDatabase(context: Context): BirthdayDatabase {
    return INSTANCE ?: synchronized(this) {
        // Создаем только если еще не создан
        val instance = Room.databaseBuilder(...).build()
        INSTANCE = instance
        instance
    }
}
```

**Почему Singleton?**
- База данных тяжелая, создавать несколько раз дорого
- Room не поддерживает несколько экземпляров одной БД

**`fallbackToDestructiveMigration()`:**
- При изменении версии БД удаляет старую и создает новую
- ⚠️ В продакшене нужно делать миграции правильно!

---

### 🔄 `data/mapper/BirthdayMapper.kt`
**Назначение:** Преобразование между Entity (БД) и Domain (приложение)

**Проблема, которую решает:**
- Entity использует `Long` для даты (timestamp)
- Domain использует `Date` для удобства
- Нужно преобразовывать при каждом обращении

**Методы:**

1. **`toDomain(entity): Birthday`**
   - Entity → Domain
   - `Date(entity.birthday)` - создает Date из timestamp

2. **`toEntity(domain): BirthdayEntity`**
   - Domain → Entity
   - `domain.birthday.time` - получает timestamp из Date

3. **`toDomainList(entities): List<Birthday>`**
   - Преобразует список через `map`

**Почему нужен Mapper?**
- Разделение слоев: БД не знает о Domain моделях
- Легко изменить структуру БД без изменения логики приложения

---

### 📦 `data/repository/BirthdayRepository.kt`
**Назначение:** Единая точка доступа к данным (Repository Pattern)

**Что делает:**
- Скрывает детали работы с БД от ViewModels
- Преобразует Entity в Domain через Mapper
- Предоставляет простой интерфейс для работы с данными

**Методы:**

1. **`getAllBirthdays(): Flow<List<Birthday>>`**
   - Получает все дни рождения
   - Преобразует Entity → Domain
   - Возвращает Flow для реактивности

2. **`getBirthdayById(id): Birthday?`**
   - Получает один день рождения
   - `suspend` - асинхронная функция

3. **`saveBirthday(birthday): Long`**
   - Сохраняет или обновляет
   - Если `id == 0` → добавляет новый
   - Иначе → обновляет существующий
   - Возвращает ID

4. **`deleteBirthday(birthday)`**
   - Удаляет день рождения

**Почему Repository?**
- ViewModel не знает о Room, Entity, Mapper
- Легко заменить БД на другое хранилище
- Централизованная логика работы с данными

---

## 🎯 СЛОЙ БИЗНЕС-ЛОГИКИ (DOMAIN LAYER)

### `domain/model/Birthday.kt`
**Назначение:** Domain модель с бизнес-логикой

**Что это:**
- Чистая модель без зависимостей от Android
- Содержит логику вычислений

**Поля:**
- `id: Long` - идентификатор
- `name: String` - имя
- `birthday: Date` - дата рождения (Date, не timestamp!)
- `note: String?` - заметка
- `reminderDays: Int` - за сколько дней напоминать

**Методы с логикой:**

1. **`getNextBirthday(): Date`**
   - Вычисляет дату следующего дня рождения
   - Если день рождения уже прошел в этом году → берет следующий год
   - Иначе → берет текущий год

2. **`getAgeOnNextBirthday(): Int`**
   - Вычисляет возраст на следующий день рождения
   - `год_следующего_дня_рождения - год_рождения`

3. **`getDaysUntilBirthday(): Long`**
   - Количество дней до следующего дня рождения
   - `(дата_следующего_дня_рождения - текущая_дата) / (24 часа)`

4. **`getReminderTime(): Date?`**
   - Дата и время для напоминания
   - `следующий_день_рождения - reminderDays`
   - Возвращает `null` если время уже прошло

**Почему Domain модель?**
- Вся бизнес-логика в одном месте
- Легко тестировать без Android
- Не зависит от фреймворков

---

## 🎨 СЛОЙ ПРЕДСТАВЛЕНИЯ (UI LAYER)

### 📺 ЭКРАНЫ

#### `ui/screen/BirthdayListScreen.kt`
**Назначение:** Экран списка всех дней рождения

**Структура:**
```
Scaffold
├── TopAppBar ("Дни рождения")
├── FloatingActionButton (+)
└── Content
    ├── Loading → CircularProgressIndicator
    ├── Empty → EmptyState (кнопка "Добавить")
    └── List → LazyColumn с BirthdayCard
```

**Что делает:**
- Подписывается на `viewModel.birthdays` (Flow)
- Автоматически обновляется при изменении данных
- Показывает индикатор загрузки
- Показывает пустое состояние если список пуст
- При клике на карточку → редактирование
- При клике на FAB → добавление

**Ключевые моменты:**
```kotlin
val birthdays by viewModel.birthdays.collectAsState()
// collectAsState() - подписывается на Flow и обновляет UI
```

---

#### `ui/screen/BirthdayEditScreen.kt`
**Назначение:** Экран добавления/редактирования дня рождения

**Режимы работы:**
- **Добавление:** `birthdayId == null` или `birthdayId == 0`
- **Редактирование:** `birthdayId > 0`

**Структура:**
```
Scaffold
└── TopAppBar
    ├── Назад
    └── Заголовок ("Добавить" / "Редактировать")
└── Content (Column с полями)
    ├── Имя (TextField)
    ├── Дата рождения (TextField + DatePickerDialog)
    ├── Заметка (TextField, многострочное)
    ├── Напоминание (TextField, число)
    └── Кнопка "Сохранить"
```

**Логика:**
1. **Загрузка данных:**
   ```kotlin
   LaunchedEffect(birthdayId) {
       if (birthdayId != null && birthdayId > 0) {
           viewModel.loadBirthday(birthdayId)  // Загружаем для редактирования
       } else {
           viewModel.resetForm()  // Очищаем для добавления
       }
   }
   ```

2. **Валидация:**
   - Кнопка "Сохранить" активна только если:
     - Имя не пустое
     - Дата выбрана

3. **Возврат назад:**
   ```kotlin
   LaunchedEffect(saveSuccess) {
       if (saveSuccess) {
           onBack()  // Возвращаемся после сохранения
       }
   }
   ```

4. **Диалог выбора даты:**
   - Показывается при клике на поле даты
   - Выбор года, месяца, дня
   - Валидация (правильное количество дней в месяце)

---

### 🧩 КОМПОНЕНТЫ

#### `ui/components/BirthdayCard.kt`
**Назначение:** Карточка для отображения дня рождения в списке

**Что показывает:**
- Иконка торта 🎂 + Имя
- Дата рождения
- Следующий день рождения
- Возраст на следующий день рождения
- Оставшееся время (выделено цветом)
- Заметка (если есть)
- Кнопки редактирования и удаления

**Особенности:**
- Клик на карточку → редактирование
- Правильные формы слов (год/года/лет, день/дня/дней)
- Выделение если день рождения сегодня

**Вспомогательные функции:**
```kotlin
getAgeText(age)  // "год", "года", "лет"
getDaysText(days) // "день", "дня", "дней"
```

---

#### `ui/components/DatePickerDialog.kt`
**Назначение:** Диалог для выбора даты рождения

**Структура:**
```
AlertDialog
├── Заголовок ("Выберите дату рождения")
├── Content
│   ├── Год (TextField, 1900-2100)
│   ├── Месяц (DropdownMenu)
│   └── День (TextField, с валидацией)
└── Кнопки (ОК, Отмена)
```

**Валидация:**
- Год: только цифры, 1900-2100
- Месяц: выпадающий список
- День: проверка максимального количества дней в месяце
  ```kotlin
  val maxDay = Calendar.getInstance().apply {
      set(selectedYear, selectedMonth, 1)
  }.getActualMaximum(Calendar.DAY_OF_MONTH)
  ```

---

### 🎛️ VIEWMODELS

#### `ui/viewmodel/BirthdayListViewModel.kt`
**Назначение:** Управление состоянием экрана списка

**Состояние (StateFlow):**
- `birthdays: StateFlow<List<Birthday>>` - список дней рождения
- `isLoading: StateFlow<Boolean>` - идет ли загрузка

**Методы:**
- `loadBirthdays()` - загружает список (вызывается в `init`)
- `deleteBirthday(birthday)` - удаляет день рождения

**Логика загрузки:**
```kotlin
repository.getAllBirthdays()
    .map { list ->
        // Сортировка по ближайшей дате
        list.sortedBy { it.getNextBirthday().time }
    }
    .collect { sortedList ->
        _birthdays.value = sortedList
    }
```

**Почему StateFlow?**
- Автоматически уведомляет UI об изменениях
- Compose подписывается через `collectAsState()`

---

#### `ui/viewmodel/BirthdayEditViewModel.kt`
**Назначение:** Управление состоянием формы добавления/редактирования

**Состояние (StateFlow):**
- `name: StateFlow<String>` - имя
- `birthday: StateFlow<Date?>` - дата рождения
- `note: StateFlow<String>` - заметка
- `reminderDays: StateFlow<Int>` - за сколько дней напоминать
- `saveSuccess: StateFlow<Boolean>` - успешно ли сохранено

**Методы:**
- `loadBirthday(id)` - загружает данные для редактирования
- `updateName()`, `updateBirthday()`, `updateNote()`, `updateReminderDays()` - обновляют поля
- `saveBirthday()` - сохраняет день рождения
- `resetForm()` - очищает форму
- `resetSaveSuccess()` - сбрасывает флаг успеха

**Логика сохранения:**
```kotlin
fun saveBirthday() {
    if (_name.value.isBlank() || _birthday.value == null) return
    
    val birthday = Birthday(
        id = _birthdayId.value,  // 0 для нового, >0 для редактирования
        name = _name.value.trim(),
        birthday = _birthday.value!!,
        note = _note.value.takeIf { it.isNotBlank() },
        reminderDays = _reminderDays.value
    )
    
    repository.saveBirthday(birthday)
    _saveSuccess.value = true
}
```

**Почему отдельные методы update?**
- UI вызывает конкретный метод при изменении поля
- ViewModel обновляет соответствующее StateFlow
- Compose автоматически перерисовывает только измененные части

---

### 🎨 ТЕМИЗАЦИЯ

#### `ui/theme/Color.kt`
**Назначение:** Цветовая палитра приложения

**Цвета:**
- `Purple80`, `PurpleGrey80`, `Pink80` - для темной темы
- `Purple40`, `PurpleGrey40`, `Pink40` - для светлой темы

---

#### `ui/theme/Theme.kt`
**Назначение:** Настройка Material Design 3 темы

**Что делает:**
- Определяет светлую и темную цветовые схемы
- Поддерживает Dynamic Color (Android 12+)
- Автоматически определяет темную тему по системным настройкам

**Использование:**
```kotlin
_2_versTheme {
    // Весь UI приложения
}
```

---

#### `ui/theme/Type.kt`
**Назначение:** Типографика (шрифты, размеры текста)

---

## 🔔 СИСТЕМА УВЕДОМЛЕНИЙ

### `notifications/NotificationHelper.kt`
**Назначение:** Создание и показ уведомлений

**Что делает:**
- Создает канал уведомлений (Android 8.0+)
- Показывает уведомление с текстом
- Настраивает клик по уведомлению (открывает приложение)

**Методы:**

1. **`createNotificationChannel()`**
   - Создает канал "Напоминания о днях рождения"
   - Важно для Android 8.0+ (без канала уведомления не показываются)

2. **`showBirthdayReminder(name, daysUntil)`**
   - Создает уведомление
   - Текст зависит от количества дней:
     - "День рождения [Имя] через X дней"
     - "День рождения [Имя] сегодня! 🎉"
   - При клике открывает MainActivity

**Структура уведомления:**
```kotlin
NotificationCompat.Builder(context, CHANNEL_ID)
    .setSmallIcon(...)           // Иконка в статус-баре
    .setContentTitle(...)        // Заголовок
    .setContentText(...)         // Текст
    .setContentIntent(...)       // Что делать при клике
    .setAutoCancel(true)         // Закрывать при клике
    .build()
```

---

### `notifications/NotificationScheduler.kt`
**Назначение:** Планирование периодической проверки дней рождения

**Что делает:**
- Настраивает WorkManager для проверки каждый час
- Запускается при старте приложения

**Методы:**

1. **`startPeriodicCheck()`**
   - Создает периодическую задачу WorkManager
   - Интервал: 1 час
   - Использует `ExistingPeriodicWorkPolicy.KEEP` - не перезаписывает существующую

**Почему WorkManager?**
- Надежнее чем AlarmManager
- Работает даже после перезагрузки
- Учитывает энергосбережение

---

### `notifications/BirthdayReminderWorker.kt`
**Назначение:** Фоновая задача, которая проверяет дни рождения

**Что делает:**
- Запускается WorkManager каждый час
- Получает все дни рождения из БД
- Проверяет каждое напоминание
- Показывает уведомление если время пришло

**Логика проверки:**
```kotlin
birthdays.forEach { birthday ->
    val reminderTime = birthday.getReminderTime()
    
    // Если время напоминания наступило (с допуском ±1 час)
    if (reminderTimeMillis <= currentTime && 
        reminderTimeMillis >= currentTime - 3600000) {
        
        notificationHelper.showBirthdayReminder(...)
    }
}
```

**Почему допуск ±1 час?**
- WorkManager не гарантирует точное время
- Может запуститься с задержкой
- Допуск гарантирует, что уведомление не пропустится

**Результат:**
- `Result.success()` - задача выполнена успешно
- `Result.retry()` - повторить при ошибке

---

## 🧭 НАВИГАЦИЯ

### `navigation/NavGraph.kt`
**Назначение:** Граф навигации между экранами

**Экраны (Screen):**
1. **`List`** - `"birthday_list"` - список дней рождения
2. **`Add`** - `"birthday_add"` - добавление
3. **`Edit`** - `"birthday_edit/{id}"` - редактирование (с параметром ID)

**Структура:**
```kotlin
NavHost(
    navController = navController,
    startDestination = Screen.List.route  // Стартовый экран
) {
    composable(Screen.List.route) { ... }
    composable(Screen.Add.route) { ... }
    composable(Screen.Edit.route, arguments = [...]) { ... }
}
```

**Навигация:**
- `navController.navigate(Screen.Add.route)` - переход на экран
- `navController.popBackStack()` - возврат назад
- `Screen.Edit.createRoute(id)` - создание маршрута с параметром

**Передача параметров:**
```kotlin
// Определение
object Edit : Screen("birthday_edit/{id}") {
    fun createRoute(id: Long) = "birthday_edit/$id"
}

// Использование
navController.navigate(Screen.Edit.createRoute(birthday.id))

// Получение
val id = backStackEntry.arguments?.getLong("id")
```

---

## ⚙️ КОНФИГУРАЦИЯ

### `build.gradle.kts` (app)
**Назначение:** Настройка сборки модуля приложения

**Основные настройки:**
- `namespace` - пакет приложения
- `compileSdk = 36` - версия SDK для компиляции
- `minSdk = 24` - минимальная версия Android (7.0)
- `targetSdk = 36` - целевая версия Android

**Зависимости:**
- Core Android (core-ktx, lifecycle)
- Compose (UI, Material3, Navigation)
- Room (база данных)
- WorkManager (уведомления)
- DataStore (настройки, не используется)

---

### `gradle/libs.versions.toml`
**Назначение:** Централизованное управление версиями библиотек

**Структура:**
- `[versions]` - версии библиотек
- `[libraries]` - определения библиотек
- `[plugins]` - плагины Gradle

**Преимущества:**
- Все версии в одном месте
- Легко обновлять
- Нет дублирования

---

### `AndroidManifest.xml`
**Назначение:** Конфигурация приложения для Android

**Что содержит:**
- Разрешения (`POST_NOTIFICATIONS`)
- Application класс (`BirthdayApp`)
- MainActivity (точка входа)
- Иконка, название, тема

---

## 🔄 ПОТОК ДАННЫХ

### Добавление дня рождения:
```
UI (BirthdayEditScreen)
  ↓ updateName(), updateBirthday()...
ViewModel (BirthdayEditViewModel)
  ↓ StateFlow обновляется
UI перерисовывается
  ↓ saveBirthday()
ViewModel
  ↓ repository.saveBirthday()
Repository
  ↓ mapper.toEntity()
Mapper
  ↓ BirthdayEntity
DAO
  ↓ insertBirthday()
Room Database
  ↓ Сохранение в SQLite
```

### Отображение списка:
```
Room Database
  ↓ getAllBirthdays() (Flow)
DAO
  ↓ Flow<List<BirthdayEntity>>
Repository
  ↓ map { mapper.toDomainList() }
  ↓ Flow<List<Birthday>>
ViewModel
  ↓ map { sortedBy(...) }
  ↓ StateFlow<List<Birthday>>
UI (collectAsState())
  ↓ Автоматическое обновление
```

### Уведомления:
```
Приложение запускается
  ↓ BirthdayApp.onCreate()
NotificationScheduler.startPeriodicCheck()
  ↓ WorkManager каждые 60 минут
BirthdayReminderWorker.doWork()
  ↓ Получает все дни рождения
  ↓ Проверяет getReminderTime()
  ↓ Если время пришло
NotificationHelper.showBirthdayReminder()
  ↓ Показывает уведомление
```

---

## 🎯 КЛЮЧЕВЫЕ ПАТТЕРНЫ

### 1. **MVVM (Model-View-ViewModel)**
- **Model:** Domain модели, Repository
- **View:** Compose экраны
- **ViewModel:** Логика UI, состояние

### 2. **Repository Pattern**
- Единая точка доступа к данным
- Скрывает детали реализации

### 3. **Singleton**
- BirthdayDatabase - один экземпляр
- BirthdayApp - один экземпляр

### 4. **Factory Pattern**
- ViewModelFactory - создание ViewModels

### 5. **Observer Pattern**
- Flow/StateFlow - реактивные обновления UI

### 6. **Mapper Pattern**
- Преобразование между слоями

---

## 📝 ЗАПОМНИТЬ

### Иерархия слоев:
```
UI (Compose) 
  ↓ использует
ViewModel (логика UI)
  ↓ использует
Repository (доступ к данным)
  ↓ использует
DAO (запросы к БД)
  ↓ использует
Room Database (SQLite)
```

### Потоки данных:
- **UI → ViewModel:** Пользователь вводит данные → ViewModel обновляет StateFlow
- **ViewModel → Repository:** ViewModel вызывает методы Repository
- **Repository → DAO:** Repository вызывает DAO
- **DAO → Database:** Room выполняет SQL
- **Database → Repository:** Flow автоматически обновляется
- **Repository → ViewModel:** Flow передается в ViewModel
- **ViewModel → UI:** StateFlow обновляет UI через collectAsState()

### Ключевые технологии:
- **Room** - база данных
- **Flow/StateFlow** - реактивные потоки
- **Coroutines** - асинхронность
- **Compose** - UI
- **WorkManager** - фоновые задачи
- **Navigation Compose** - навигация

---

## 🚀 КАК ЭТО ВСЕ РАБОТАЕТ ВМЕСТЕ

1. **Запуск приложения:**
   - Android создает `BirthdayApp`
   - `onCreate()` запускает `NotificationScheduler`
   - Открывается `MainActivity`
   - Создаются ViewModels через Factory
   - Устанавливается Compose UI
   - Показывается список дней рождения

2. **Добавление дня рождения:**
   - Пользователь нажимает FAB (+)
   - Навигация на экран добавления
   - Пользователь заполняет форму
   - ViewModel обновляет StateFlow
   - UI перерисовывается
   - Пользователь нажимает "Сохранить"
   - ViewModel вызывает Repository
   - Данные сохраняются в БД
   - Flow автоматически обновляется
   - Список обновляется автоматически
   - Возврат на экран списка

3. **Уведомления:**
   - Каждый час WorkManager запускает Worker
   - Worker получает все дни рождения
   - Проверяет время напоминания
   - Если время пришло → показывает уведомление
   - Пользователь видит уведомление
   - При клике открывается приложение

---

Это полная структура проекта! 🎉

