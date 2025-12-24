# 📊 Log Service (Spring Boot)

## 📌 Описание проекта
**Log Service** — это централизованный сервис логирования, предназначенный для сбора,
хранения и предоставления логов от других микросервисов в системе.

Сервис:
- принимает лог-события через REST и RabbitMQ
- сохраняет их в базу данных
- предоставляет защищённый API для просмотра логов
- использует AOP для детального логирования выполнения кода
- интегрирован с JWT, Docker и Kubernetes

Проект является частью **микросервисной архитектуры**.

---

## ⚙️ Стек технологий
- Java 17+
- Spring Boot
- Spring Security
- JWT (jjwt)
- Spring Data JPA
- Hibernate
- RabbitMQ (AMQP)
- MapStruct
- Lombok
- AOP (AspectJ)
- Docker
- Kubernetes
- Minikube
- PostgreSQL / MySQL (совместим)

---



---

## RabbitMQ

### Exchanges
- `log.exchange`
- `auth.exchange`
- `home.exchange`

### Queues
- `log.travel.agency.queue`
- `auth.travel.agency.queue`
- `home.travel.agency.queue`

### Routing keys
- `log.#`
- `auth.#`
- `home.#`

### Назначение
- 📥 приём логов от Auth, Home и других сервисов
- 📢 асинхронная обработка событий
- 📊 централизованное хранение логов

---

## 🔐 Безопасность (JWT)

### SecurityConfig
- Stateless-сессии
- CSRF отключён
- JWT проверяется в `JwtFilter`
- Доступ:
    - `/api/logs/**` → **только `ROLE_ADMIN`**
    - остальные эндпоинты — публичные

### JwtFilter
- Извлекает JWT из:
    - `Authorization: Bearer <token>`
- Валидирует токен
- Достаёт:
    - email
    - authorities
- Заполняет `SecurityContext`

---

## 📊 Логирование (AOP)

### LoggingAspect
- Логирует:
    - вход и выход из методов
    - параметры
    - результат
    - время выполнения
- Работает для:
    - `service`
    - `rest` слоёв
- Защищает чувствительные данные:
    - password
    - token
    - secret

---

### DetailedLoggingAspect
Расширенное логирование:
- вложенные вызовы (call depth)
- визуальные блоки (`┌───`, `└───`)
- предупреждения о медленных методах
- подробная информация об ошибках

