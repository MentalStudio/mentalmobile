# Руководство по подготовке медиаконтента для MentalPRO

## Обзор

Это руководство описывает процесс подготовки и интеграции медиаконтента (анимации, изображения, иконки) в приложение MentalPRO.

## Структура медиафайлов

```
app/src/main/
├── res/
│   ├── drawable/           # Векторные изображения (SVG -> XML)
│   │   ├── ic_logo_mentalpro.xml
│   │   └── ...
│   └── mipmap-*/          # Иконки приложения
└── assets/                 # Lottie анимации и другие ресурсы
    └── animations/         # Lottie анимации для эмоций
        ├── neutral.json
        ├── happy.json
        ├── sad.json
        ├── anxious.json
        └── angry.json
```

---

## 1. Подготовка Lottie анимаций для эмоций

### 1.1 Источники бесплатных Lottie анимаций

1. **LottieFiles** (https://lottiefiles.com/)
   - Самая большая коллекция бесплатных Lottie анимаций
   - Регистрация бесплатна
   - Поиск по запросам: "emoji", "emotion", "happy", "sad", "angry", "anxious", "neutral"

2. **Рекомендуемые поисковые запросы:**
   - `happy emoji animation`
   - `sad face animation`
   - `angry emoji lottie`
   - `anxiety emotion animation`
   - `neutral face animation`

### 1.2 Требования к Lottie файлам

- **Формат**: JSON (Lottie формат)
- **Размер файла**: Максимум 50-100 KB на анимацию (для оптимизации)
- **Разрешение**: Рекомендуется 200x200px - 400x400px
- **Длительность**: 2-5 секунд на цикл
- **Цикл**: Анимация должна быть loopable (зацикленная)

### 1.3 Процесс добавления Lottie анимации

#### Шаг 1: Скачивание анимации
1. Зайдите на https://lottiefiles.com/
2. Найдите подходящую анимацию (например, поиск "happy emoji")
3. Скачайте файл в формате JSON

#### Шаг 2: Оптимизация (опционально)
1. Используйте онлайн-оптимизатор Lottie: https://lottiefiles.com/tools/optimizer
2. Уменьшите размер файла, если он превышает 100KB
3. Проверьте, что анимация работает корректно

#### Шаг 3: Размещение в проекте
1. В проекте уже есть папка `app/src/main/assets/`
2. Создайте подпапку `animations/` внутри `assets/`
3. Разместите файлы:
   ```
   app/src/main/assets/animations/
   ├── neutral.json
   ├── happy.json
   ├── sad.json
   ├── anxious.json
   └── angry.json
   ```

#### Шаг 4: Наименование файлов
Используйте следующие имена:
- `neutral.json` - для нейтральной эмоции
- `happy.json` - для счастливой эмоции
- `sad.json` - для грустной эмоции
- `anxious.json` - для тревожной эмоции
- `angry.json` - для злой эмоции

#### Шаг 5: Включение Lottie в коде
После добавления файлов, измените `useLottie = true` в компоненте `AnimatedEmotion`.

**Текущая реализация:**
По умолчанию используется анимированное эмодзи через Compose анимации (пульсация, масштабирование). Это работает сразу и не требует дополнительных файлов.

**Для включения Lottie анимаций:**
1. Откройте файл `AnimatedEmotion.kt`
2. Найдите все места, где используется `AnimatedEmotion`
3. Добавьте параметр `useLottie = true`:

```kotlin
AnimatedEmotion(
    emotionType = EmotionType.HAPPY,
    emoji = "😊",
    useLottie = true,  // Включить Lottie
    size = 32f
)
```

**Важно:** Если Lottie файлы не найдены, компонент автоматически использует Compose анимации как fallback.

---

## 2. Подготовка векторных изображений (SVG/XML)

### 2.1 Создание SVG логотипа

#### Инструменты:
- **Figma** (https://figma.com) - бесплатно, веб-версия
- **Inkscape** (https://inkscape.org) - бесплатный векторный редактор
- **Adobe Illustrator** - платный профессиональный инструмент

#### Процесс:
1. Создайте логотип в векторном редакторе
2. Экспортируйте в SVG формат
3. Конвертируйте SVG в Android Vector Drawable XML

### 2.2 Конвертация SVG в Vector Drawable

#### Онлайн-конвертеры:
- **Shape Shifter** (https://shapeshifter.design/)
- **Android Studio**: ПКМ на папке drawable → New → Vector Asset → Local SVG file

#### Ручная конвертация:
1. Откройте SVG файл в текстовом редакторе
2. Скопируйте содержимое `<path>` элементов
3. Создайте новый XML файл в `res/drawable/`
4. Используйте структуру:
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FF6200EE"
        android:pathData="..."/>
</vector>
```

### 2.3 Требования к Vector Drawable

- **Размеры viewport**: Рекомендуется 24x24, 48x48, или 96x96
- **Цвета**: Используйте темы приложения или `@android:color/...`
- **Оптимизация**: Минимизируйте количество точек в path

---

## 3. Подготовка иконок приложения

### 3.1 Создание Adaptive Icon

#### Требования:
- **Foreground**: 108x108dp (безопасная зона 72x72dp)
- **Background**: 108x108dp (полный размер)
- **Формат**: PNG с альфа-каналом или Vector Drawable

#### Процесс через Android Studio:
1. ПКМ на `res/mipmap-anydpi-v26/`
2. New → Image Asset
3. Выберите:
   - **Asset Type**: Launcher Icons (Adaptive and Legacy)
   - **Foreground Layer**: Ваш логотип
   - **Background Layer**: Цвет фона
4. Настройте размеры и цвета
5. Нажмите Next → Finish

### 3.2 Генерация всех размеров

Android Studio автоматически создаст все необходимые размеры:
- `mipmap-mdpi/` - 48x48px
- `mipmap-hdpi/` - 72x72px
- `mipmap-xhdpi/` - 96x96px
- `mipmap-xxhdpi/` - 144x144px
- `mipmap-xxxhdpi/` - 192x192px

---

## 4. Оптимизация медиаконтента

### 4.1 Оптимизация Lottie файлов

**Инструменты:**
- Lottie Optimizer: https://lottiefiles.com/tools/optimizer
- Ручная оптимизация через After Effects плагин

**Рекомендации:**
- Удалите неиспользуемые слои
- Уменьшите количество ключевых кадров
- Используйте простые формы вместо сложных
- Ограничьте количество цветов

### 4.2 Оптимизация изображений

**Векторные изображения:**
- Используйте Vector Drawable вместо PNG где возможно
- Минимизируйте количество точек в path
- Используйте простые формы

**Растровые изображения:**
- Используйте WebP формат (лучше сжатие чем PNG)
- Используйте правильные размеры для разных плотностей экрана
- Сжимайте изображения через инструменты типа TinyPNG

### 4.3 Проверка размера APK

```bash
# Проверка размера ресурсов
./gradlew app:analyzeBundleDebug
```

**Целевые размеры:**
- Lottie анимации: < 100KB каждая
- Иконки: < 50KB все вместе
- Логотипы: < 10KB каждый

---

## 5. Альтернативные источники медиаконтента

### 5.1 Бесплатные ресурсы

**Анимации:**
- LottieFiles: https://lottiefiles.com/
- Motion Array: https://motionarray.com/ (бесплатный план)
- Mixkit: https://mixkit.co/free-stock-art/

**Иконки:**
- Material Icons: https://fonts.google.com/icons
- Material Design Icons: https://materialdesignicons.com/
- Flaticon: https://www.flaticon.com/ (с атрибуцией)

**Изображения:**
- Unsplash: https://unsplash.com/
- Pexels: https://www.pexels.com/
- Pixabay: https://pixabay.com/

### 5.2 Платные ресурсы (для профессионального контента)

- **Adobe Stock**: Премиум анимации и изображения
- **Shutterstock**: Большая библиотека контента
- **Icons8**: Иконки и иллюстрации

---

## 6. Интеграция в код

### 6.1 Использование Lottie анимаций

```kotlin
// В компоненте AnimatedEmotion уже реализовано
AnimatedEmotion(
    emotionType = EmotionType.HAPPY,
    emoji = "😊",
    useLottie = true,
    size = 32f
)
```

### 6.2 Использование Vector Drawable

```kotlin
Icon(
    painter = painterResource(id = R.drawable.ic_logo_mentalpro),
    contentDescription = "Logo",
    modifier = Modifier.size(48.dp),
    tint = MaterialTheme.colorScheme.primary
)
```

---

## 7. Рекомендуемый порядок действий

1. **Определите потребности**: Какие анимации/изображения нужны?
2. **Найдите источники**: Используйте бесплатные ресурсы из раздела 5
3. **Подготовьте файлы**: Оптимизируйте и конвертируйте в нужный формат
4. **Разместите в проекте**: Следуйте структуре из раздела 1
5. **Интегрируйте в код**: Используйте компоненты из раздела 6
6. **Тестируйте**: Проверьте на разных устройствах и темах
7. **Оптимизируйте**: Уменьшите размеры файлов при необходимости

---

## 8. Чеклист перед релизом

- [ ] Все Lottie файлы оптимизированы (< 100KB)
- [ ] Все изображения используют правильные форматы (Vector Drawable или WebP)
- [ ] Все иконки созданы для всех плотностей экрана
- [ ] Медиаконтент работает в светлой и темной темах
- [ ] Размер APK в пределах нормы
- [ ] Все анимации плавно работают на разных устройствах
- [ ] Все лицензии и атрибуции соблюдены (для бесплатных ресурсов)

---

## 9. Примеры готовых решений

### Пример 1: Добавление Lottie анимации для "Счастлив"

1. Скачайте анимацию с LottieFiles: поиск "happy emoji animation"
2. Сохраните как `happy.json`
3. Разместите в `app/src/main/assets/animations/happy.json`
4. Включите `useLottie = true` в компоненте `AnimatedEmotion`
5. Код автоматически подхватит файл

### Пример 2: Создание нового логотипа

1. Создайте SVG в Figma
2. Экспортируйте как SVG
3. Конвертируйте через Android Studio (Image Asset)
4. Замените `ic_logo_mentalpro.xml`

---

## 10. Поддержка и обновления

При добавлении нового медиаконтента:
1. Обновите этот документ
2. Проверьте лицензии используемых ресурсов
3. Обновите версию приложения если необходимо
4. Протестируйте на реальных устройствах

---

**Последнее обновление**: [Текущая дата]
**Версия приложения**: 1.0

