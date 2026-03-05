# 🚀 БЫСТРЫЙ СТАРТ - Review Parser

## Что это?

Парсер отзывов с маркетплейсов с полным профилированием производительности.

**Включает:**
- ✅ Spring Boot приложение с REST API
- ✅ Метрики (Micrometer + Prometheus)
- ✅ Профилирование (VisualVM, JFR)
- ✅ Бенчмарки (JMH)
- ✅ Визуализация (Grafana)
- ✅ Подробный отчёт

## Структура проекта

```
parser-project/
├── src/                        # Исходный код
│   ├── main/java/com/parser/
│   │   ├── ReviewParserApplication.java
│   │   ├── model/Review.java
│   │   ├── repository/ReviewRepository.java
│   │   ├── service/ReviewParserService.java
│   │   ├── controller/ParserController.java
│   │   └── benchmark/ParserBenchmark.java
│   └── main/resources/
│       └── application.properties
├── monitoring/                 # Prometheus + Grafana
├── docker-compose.yml         # Docker контейнеры
├── pom.xml                    # Maven зависимости
├── README.md                  # Полная документация
└── ОТЧЁТ_ПРОФИЛИРОВАНИЕ.md   # Детальный отчёт
```

## Шаг 1: Сборка (Maven)

```bash
cd parser-project

# Сборка с Maven
mvn clean package

# Пропустить тесты (быстрее)
mvn clean package -DskipTests
```

## Шаг 2: Запуск приложения

```bash
# Обычный запуск
java -jar target/review-parser-1.0.0.jar

# С JMX для VisualVM
java -Dcom.sun.management.jmxremote \
     -Dcom.sun.management.jmxremote.port=9010 \
     -Dcom.sun.management.jmxremote.authenticate=false \
     -Dcom.sun.management.jmxremote.ssl=false \
     -jar target/review-parser-1.0.0.jar

# С JFR профилированием
java -XX:StartFlightRecording=duration=60s,filename=parser.jfr \
     -jar target/review-parser-1.0.0.jar
```

Приложение: http://localhost:8080

## Шаг 3: Тестирование API

### Запустить парсинг

```bash
curl -X POST http://localhost:8080/api/parse \
  -H "Content-Type: application/json" \
  -d '{"url": "https://example.com/product", "source": "demo"}'
```

### Получить все отзывы

```bash
curl http://localhost:8080/api/reviews
```

### Статистика

```bash
curl http://localhost:8080/api/stats
```

## Шаг 4: Мониторинг (опционально)

```bash
# Запуск Prometheus + Grafana
docker-compose up -d

# Проверка
docker-compose ps
```

**Доступ:**
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000 (admin/admin)
- H2 Console: http://localhost:8080/h2-console

## Шаг 5: Actuator Endpoints

```bash
# Здоровье
curl http://localhost:8080/actuator/health

# Метрики для Prometheus
curl http://localhost:8080/actuator/prometheus

# Thread dump
curl http://localhost:8080/actuator/threaddump

# Heap dump
curl http://localhost:8080/actuator/heapdump -o heap.hprof
```

## Шаг 6: Профилирование

### VisualVM

1. Запустить приложение с JMX (см. Шаг 2)
2. Открыть VisualVM
3. Add JMX Connection → localhost:9010
4. Monitor → CPU/Memory

### Java Flight Recorder

1. Запустить с JFR (см. Шаг 2)
2. Подождать 60 секунд
3. Открыть parser.jfr в JDK Mission Control

## Шаг 7: Бенчмарки (JMH)

```bash
# Запуск бенчмарков
java -cp target/review-parser-1.0.0.jar \
  com.parser.benchmark.ParserBenchmark
```

## Проблемы и решения

### Maven не найден
```bash
# Установить Maven
sudo apt install maven  # Linux
brew install maven      # macOS
# Windows: скачать с maven.apache.org
```

### Порт 8080 занят
```bash
# Изменить в application.properties
server.port=8081
```

### Docker не запускается
```bash
# Проверить статус Docker
systemctl status docker  # Linux
# Или просто запустить приложение без Docker
```

## Следующие шаги

1. Прочитайте **README.md** для полной документации
2. Откройте **ОТЧЁТ_ПРОФИЛИРОВАНИЕ.md** для детального анализа
3. Импортируйте Grafana дашборды из `monitoring/grafana/`
4. Запустите нагрузочные тесты (см. README)

## Контакты

Вопросы? См. полную документацию в README.md

---

**Быстрая проверка работы:**
```bash
# 1. Сборка
mvn clean package -DskipTests

# 2. Запуск
java -jar target/review-parser-1.0.0.jar &

# 3. Тест
curl -X POST http://localhost:8080/api/parse \
  -H "Content-Type: application/json" \
  -d '{"url": "test", "source": "demo"}'

# 4. Проверка
curl http://localhost:8080/api/stats
```

Если всё работает - увидите JSON с статистикой! ✅
