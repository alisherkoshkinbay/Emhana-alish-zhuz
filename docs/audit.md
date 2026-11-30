# Pattern audit — 13-апта (v0.2 бойынша)

Біз v0.2 кодын 1- және 7-дәрістердегі иістер (code smells) бойынша тексердік.
Жолдардың нөмірлері `v0.2` тегіндегі файлдарға сәйкес.

| # | Иіс (code smell) | Қай жерде (файл:жол) | Не істейміз |
|---|------------------|-----------------------|-------------|
| 1 | **Шашыраған күй тексерулері (Switch statements)** — жазылудың күйі `if (status != …)` арқылы әр әдісте бөлек тексеріледі | `domain/Appointment.java:30, 37, 46, 53, 60, 72` | M3: **State** үлгісі |
| 2 | **Ұзын әдіс (Long method)** — жазылу алдындағы тексерістер бір әдісте тізіліп тұр, жаңа ереже қосылған сайын әдіс ұзарады | `service/BookingService.java:83–97` | M3: **Chain of Responsibility** |
| 3 | **Қатты кодталған ереже** — кезек тек келу реті бойынша (FIFO) сұрыпталады | `service/QueueService.java:45` | M3: **Strategy** үлгісі |
| 4 | **UI тым көп біледі** — консоль мәзірі 8 параметр алады және 6 түрлі класқа тәуелді | `ui/ConsoleUi.java:33` | M3: **Facade** үлгісі |
| 5 | **Рұқсат тексерілмейді** — кез келген пайдаланушы кез келген жазылудан бас тарта алады (US-09) | `service/BookingService.java:108` (`cancel`) | M3: **Proxy** үлгісі |
| 6 | **Өлі код (Dead code)** — ешкім шақырмайтын әдістер | `service/BookingService.java:45` (`patients()`), `:49` (`doctor()`), `:66` (`slotsOf()`) | **Алынды** (PR #24) |
| 7 | **Артық абстракция (Speculative Generality)** — «болашақта керек болар» деп жазылған, тек тесттер қолданатын мүмкіндіктер | `service/event/EventPublisher.java:12, 18, 33` (`failedDeliveries`, `unsubscribe()`); `service/notify/ReminderChannelFactory.java:30` (`supportedCodes()`) | **Алынды** (PR #24) |

## Осы аудитте не жеңілдетілді
- 6 және 7-иістер жойылды: 5 артық әдіс пен 1 өріс алынды, тесттер жасыл күйде қалды (PR #24).
- Builder мен Decorator үлгілерін енгізбедік (YAGNI) — себебі `PATTERN_REGISTER.md` → Rejected patterns.
- Шешім мен себебі: [ADR-0006](adr/0006-week13-pattern-audit.md).

## Кейінге қалдырылғандар
1–5-иістерді M3 кезеңінде State, Chain of Responsibility, Strategy, Facade және Proxy үлгілерімен жоямыз.
