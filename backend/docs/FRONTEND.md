# StarLift: передача фронтенду, боту и парсеру

Базовый URL для локальной разработки: `http://localhost:8080`.
Контракт в машиночитаемом виде: `openapi.yaml`. Политики и отличия от исходного PDF: `DECISIONS.md`.

## 1. Авторизация

Регистрация (анонимно):
```http
POST /users
Content-Type: application/json

{"name":"Иван Петров","email":"ivan@example.com","password":"your-password","city":"Москва","position":"Java developer"}
```
Возвращается User без passwordHash. Одновременно создаётся профиль Speaker. Регистрация всегда SPEAKER, присланное поле role не повышает права. Администратор меняет роль служебного аккаунта через БД.

```http
POST /api/auth/login
Content-Type: application/json

{"email":"ivan@example.com","password":"your-password"}
```
Ответ: `{"token":"..."}`. Передавайте `Authorization: Bearer <token>` в защищённых запросах. JWT живёт 60 минут. `GET /api/auth/me` возвращает `userId`, `email`, `role`. При 401 предложить повторный вход, при 403 показать отсутствие прав.

CORS по умолчанию разрешает localhost/127.0.0.1 на портах 3000 и 5173. Другие origins задаются в `app.cors.allowed-origins` через запятую.

## 2. Карточки и ID

`GET /api/speakers` (алиас `/speakers`) возвращает массив:
```json
[{"id":12,"userId":71,"name":"Иван Петров","fullName":"Иван Петров","email":"ivan@example.com","sberId":null,"isVerified":false,"city":"Москва","position":"Java developer","topics":["Backend"],"regionMoscow":true,"externalTalksCount":1,"nps":9.0,"potential":true,"promotionCandidate":true,"rating":8.5,"createdAt":"2026-09-10T10:00:00"}]
```
`id` — ID профиля спикера, `userId` — ID учётной записи. Они могут различаться. **Во все новые API-поля speakerId/speaker_id передавайте id профиля.**

Фильтры: `city`, `topic`, `regionMoscow`, `minNps`, `potential`, `promotionCandidate` (последние два — boolean). Значение potential=HIGH больше не используется.
`GET /api/speakers/{id}` — карточка. `PATCH /api/speakers/{id}` (ADMIN/DEVREL) меняет city, position, sberId, isVerified. Вычисляемые показатели менять нельзя.
Экспертиза: `POST /api/speaker-topics` с `{"speakerId":12,"topic":"Backend"}`. Управляют ADMIN/DEVREL/COMMUNICATOR.

## 3. Выступления: точный контракт бота/парсера

```http
POST /api/performances
Authorization: Bearer <service-devrel-token>
Content-Type: application/json

{"full_name":"Иван Петров","title":"HighLoad++","event_date":"2026-06-15","city":"Москва","venue_type":"external","source_url":null,"reported_by_self":false,"source":"bot"}
```
Ответ 200 содержит `id`, `status=pending_verification` и дополнительные поля выступления. При reported_by_self=true статус self_reported.

Парсер:
```json
{"full_name_hint":"Иван Петров","title":"Доклад на конференции","event_date":null,"source_url":"https://example.com/talk","source":"parser"}
```
Ответ 200, status=parsed_unverified. Не нужны существующая конференция, город или известный ID спикера. Matching запускается внутри транзакции создания, автоматического присвоения спикера нет.

Веб может передать `speaker_id` (ID профиля) и необязательный `conference_id` существующей конференции. Значения camelCase speakerId/conferenceId принимаются как алиасы. Для source=manual по-прежнему нужны title и full_name, либо speaker_id для получения имени. Source=parser не принимает speaker_id.

`GET /api/performances` — список, `GET /api/performances/{id}` — запись. Фильтровать список по speaker_id/status/source можно на клиенте. `PATCH /api/performances/{id}` (ADMIN/DEVREL) меняет title, city, event_date, venue_type, source_url у неподтверждённых записей. Null очищает необязательное поле. Подтверждённые/отклонённые записи не редактируются.

## 4. Очередь и подтверждение

`GET /api/verification-queue` (ADMIN/DEVREL): массив выступлений в трёх начальных статусах. `id` — ID выступления, НЕ кандидата.
Поля из PDF сохранены: full_name, title, event_date, city, venue_type, source, match_score. Добавлены status, full_name_hint, source_url, candidates.

```json
{"id":42,"full_name":"Иван Петров","title":"Доклад","event_date":null,"city":null,"venue_type":null,"source":"parser","match_score":0.91,"status":"parsed_unverified","candidates":[{"id":5,"performance_id":42,"speaker_id":12,"full_name":"Иван Петров","score":0.91,"status":"pending"}]}
```
Если кандидатов нет, запись всё равно в очереди, candidates=[], match_score=null.

```http
PATCH /api/performances/42/verify
Content-Type: application/json

{"action":"confirm"}
```
Ответ 200 — выступление, id=42, status=verified. Без ID выбор возможен только при уже известном спикере или единственном точном совпадении ФИО. При неоднозначности 409 с message. Не следует автоматически выбирать первый элемент candidates.

Для ручного выбора повторить с `{"action":"confirm","match_candidate_id":5}` или `{"action":"confirm","speaker_id":12}`. Для отклонения: `{"action":"reject"}`. Отклоняется всё выступление, ответ status=rejected.

Уже рассмотренную запись повторно подтвердить нельзя (409). Старый `/performances/{id}/status` направлен через ту же проверку, обхода нет.

Ручной matching при необходимости: `POST /api/matching` с `{"performanceId":42,"speakerName":"Иван Петров"}`. Список: `GET /api/matching/performance/42`. Score в ответах 0–1, кандидаты упорядочены по убыванию. Повторный matching не создаёт дубль пары выступление/спикер.

## 5. QR и NPS

- `GET /api/performances/{id}/qr` с JWT → PNG (только verified выступление).
- Без Telegram-настройки QR содержит ссылку на `/nps.html?token=...`, готовая форма входит в backend.
- При `app.telegram-bot-username=имя_бота` QR содержит `https://t.me/имя_бота?start=...`.
- `GET /api/performances/by-token/{qr_token}` анонимно → `{"id":42,"speaker_full_name":"Иван Петров","title":"HighLoad++","event_date":"2026-06-15"}`.
- Неизвестный токен или неподтверждённое выступление → 404.
- `POST /api/nps` анонимно, `{"performance_id":42,"score":9,"comment":null}` → 200 с id оценки. Score 0–10, комментарий до 1000 символов.

## 6. Оценки, медиатека, события

`POST /api/evaluations`:
```json
{"performanceId":42,"scoreStructure":5,"scoreExpertise":4,"scoreDelivery":5,"scoreAudience":4,"scoreMaterials":5,"recommend":true,"comment":"Хороший доклад"}
```
Пять критериев 1–5, comment ≤1000. Автор берётся из JWT. Одна оценка от пользователя на выступление. `GET /api/evaluations/performance/{id}` — оценки выступления.

`GET /api/media?q=java&mediaType=slides&performanceId=42` — поиск по названию (без учёта регистра), необязательные фильтры.
`POST /api/media` → 201:
```json
{"performanceId":42,"mediaType":"slides","url":"https://example.com/slides","title":"Java slides"}
```
Типы: video/slides/article/other. Возвращает Media. `GET /api/media/performance/{id}` — материалы выступления.

`POST /api/events` (алиас /conferences):
```json
{"title":"Conference","description":null,"startDate":"2026-06-15","endDate":"2026-06-15","location":"Москва","organizerId":71,"venueType":"external"}
```
organizerId — ID пользователя. `GET /api/events` — список событий.

## 7. Дашборд и экспорт

- `GET /api/dashboard/rating?city=Москва&topic=Backend&regionMoscow=true&minRating=7` → speakerId, speakerName, performancesCount, averageEvaluationScore, averageNpsScore, overallRating. Любой фильтр можно опустить.
- `GET /api/dashboard/candidates` → рекомендованные спикеры, potential/promotionCandidate boolean, сортировка по рейтингу.
- `GET /api/dashboard/blind-spots` → type (city/topic), value, performancesCount; количество меньше 2, включая ноль.
- `GET /api/export/speakers.csv` → CSV UTF-8 с BOM. Использует те же вычисляемые показатели, что карточки.

Значения без оценок null, а не 0. В расчёты входят только verified. nps здесь средняя оценка 0–10.

## 8. Пример клиента

```js
const BASE = 'http://localhost:8080';
async function api(path, {token, method='GET', body}={}) {
  const response = await fetch(BASE + path, {
    method,
    headers: {...(token ? {Authorization: `Bearer ${token}`} : {}),
              ...(body !== undefined ? {'Content-Type':'application/json'} : {})},
    ...(body !== undefined ? {body: JSON.stringify(body)} : {})
  });
  const data = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) {
    const error = new Error(data?.message || `HTTP ${response.status}`);
    error.status = response.status;
    throw error;
  }
  return data;
}
```
Этот helper для JSON. QR получать как blob(), CSV как text()/blob().

## 9. Проверка перед включением реальных клиентов

1. Вход и получение JWT служебного DevRel-аккаунта.
2. Создание сообщения бота и parser-записи с event_date=null.
3. Получение очереди, включая запись без совпадений.
4. Confirm с однозначным именем и выбор при 409.
5. Reject и исчезновение записи из очереди.
6. QR → анонимная NPS → появление данных в карточке.
7. Проверка CSV, тем, фильтров рейтинга и поиска материалов.

Не обещайте полностью автоматическое переключение бота с моков до обработки 409 и проверки его способа получения JWT: исходники клиента не были предоставлены.
