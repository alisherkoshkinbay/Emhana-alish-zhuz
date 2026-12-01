# Emhana — Clinic Appointment Booking & Queue

> Capstone project — Application Design Based on Patterns (Design Patterns), 4th year, Information Systems.

**Team:** Alisher Koshkinbay (`@alisherkoshkinbay`), Zhuldyzkhan Takhanov (`@juldyzkhan`)
**Domain:** Емхана пациенттері дәрігердің бос уақытына жазылады, қажет болса бас тартады және еске салғыш алады, ал тіркеуші келген пациентке талон беріп, дәрігер оны кезектен шақырады.

## Requirements
- **JDK 17** немесе жаңарақ (`java -version`)
- **Maven 3.9+** (`mvn -version`) — терминалдан іске қосу үшін
- немесе Maven-сіз: **VS Code** + *Extension Pack for Java* — жобаны ашып, **F5** басу жеткілікті

Windows терминалында қазақ әріптері бұзылса: `chcp 65001`.

## Demo scenario (консоль)
`1` дәрігерлер → `2`, `1` бос слоттар → `3`, `1`, `1`, `бас ауруы` жазылу → `4`, `1` бас тарту → `5` undo →
`6`, `1` келді (талон A-001) → `9` кезек экраны → `7`, `1` шақыру → `8`, `1` аяқтау → `11`, `1`, `csv` кесте →
`13`, `2`, `2` пациент #2 болып кіру → `4`, `1` бөтен жазылудан бас тарту → «Қолжетімділік жоқ» → `0` шығу.
## Quick start
```bash
mvn verify                      # build + tests + coverage gate

# Жад режимі (әдепкі): бағдарлама жабылғанда деректер өшеді
mvn -q compile exec:java -Dexec.mainClass=kz.kaznaru.capstone.App

# Файл режимі: деректер data/ папкасында сақталады, қайта ашқанда жоғалмайды
mvn -q compile exec:java -Dexec.mainClass=kz.kaznaru.capstone.App -Dexec.args="--storage=file"
```

VS Code: **Run and Debug** (Ctrl+Shift+D) → `Run App` (жад) немесе `Run App (file storage)` (файл).

## Test coverage
JaCoCo (CI, `mvn verify`): **97%** instructions, **88%** branches, **98%** lines (851 жолдың 833-і). Минималды шек — 60% (pom.xml).
Есеп: Actions → соңғы жасыл жүргізілім → Summary → Artifacts → `jacoco-report` → `index.html`.
## Architecture
<!-- Insert a Mermaid class/component diagram here. -->
```mermaid
flowchart LR
  UI --> Service --> Domain
  Service --> Repository
  Infra --> Repository
```

## Domain model
```mermaid
classDiagram
  class Doctor {
    long id
    String fullName
    String specialty
    String room
  }
  class Patient {
    long id
    String fullName
    String phone
    String email
    String preferredChannel
  }
  class TimeSlot {
    long id
    long doctorId
    LocalDateTime start
    isFree() boolean
    occupy(appointmentId)
    release()
  }
  class Appointment {
    long id
    long patientId
    long doctorId
    long slotId
    String ticket
    AppointmentStatus status
    cancel()
    checkIn(ticket, at)
    call()
    complete()
  }
  class AppointmentStatus {
    <<enumeration>>
    BOOKED
    WAITING
    IN_PROGRESS
    COMPLETED
    CANCELLED
    NO_SHOW
  }
  Doctor "1" --> "*" TimeSlot : кестесі
  TimeSlot "1" --> "0..1" Appointment : бос емес болса
  Patient "1" --> "*" Appointment : жазылулары
  Appointment --> AppointmentStatus
```

## Patterns used
Барлық үлгінің UML класс диаграммалары: [docs/uml.md](docs/uml.md)
See [docs/PATTERN_REGISTER.md](docs/PATTERN_REGISTER.md). Decisions: [docs/adr](docs/adr).

## Known limitations
- Дәрігерлер мен пациенттер демо деректерден алынады; файл режимінде тек жазылулар мен слоттар сақталады.
- SMS, email және Telegram арналары нақты хабар жібермейді — консольге жазады (оқу жобасы).
- Деректер файлын бір уақытта бір ғана бағдарлама ашуы керек (ADR-0007).
- Undo тарихы мен талон нөмірлері бағдарлама қайта ашылғанда басынан басталады.
## Team workflow
Branch per issue, pull request per branch, one teammate review before merge.
