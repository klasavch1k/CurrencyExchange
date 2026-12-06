# CurrencyExchange

Третий проект из roadmap Сергея Жукова.

## Локальный запуск

Понадобятся JDK 17 или новее, Maven и Apache Tomcat 11.

### 1. Создайте тестовую базу SQLite

В корне проекта откройте новую базу данных и выполните SQL:

```sql
CREATE TABLE currencies (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    code TEXT NOT NULL UNIQUE CHECK (length(code) = 3),
    full_name TEXT NOT NULL,
    sign TEXT NOT NULL
);

CREATE TABLE exchange_rates (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    base_currency_id INTEGER NOT NULL REFERENCES currencies(id),
    target_currency_id INTEGER NOT NULL REFERENCES currencies(id),
    rate REAL,
    UNIQUE (base_currency_id, target_currency_id)
);
```

### 2. Настройте пул соединений

Создайте файл `src/main/resources/hikari.properties`. Maven включит его в WAR. Файл игнорируется Git.

```properties
driverClassName=org.sqlite.JDBC
maximumPoolSize=10
minimumIdle=2
connectionTimeout=30000
connectionInitSql=PRAGMA foreign_keys=ON
```

Укажите путь к SQLite в переменной окружения `DB_PATH` для процесса Tomcat. Без файла свойств или заданного пути запросы к базе возвращают `500`.

### 3. Соберите WAR и запустите Tomcat

## API

[Описание эндпоинтов с примерами](https://zhukovsd.github.io/java-backend-learning-course/projects/currency-exchange/)