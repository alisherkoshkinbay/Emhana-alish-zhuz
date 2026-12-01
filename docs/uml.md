# UML диаграммалары

## 1. Архитектура: Facade + Proxy (комбинация)
UI тек `ClinicFacade`-ті біледі. Фасад рұқсат қажет әрекеттерді `AccessProxy` арқылы жібереді.

```mermaid
classDiagram
  class ConsoleUi
  class ClinicFacade {
    +book(patientId, slotId, complaint)
    +cancel(appointmentId)
    +callNext(doctorId)
    +undo()
  }
  class ClinicActions {
    <<interface>>
    +cancel(appointmentId)
    +callNext(doctorId)
  }
  class AccessProxy {
    -CurrentUser user
    +cancel(appointmentId)
    +callNext(doctorId)
  }
  class DirectClinicActions {
    +cancel(appointmentId)
    +callNext(doctorId)
  }
  ConsoleUi --> ClinicFacade
  ClinicFacade --> ClinicActions
  ClinicFacade --> BookingService
  ClinicFacade --> QueueService
  ClinicFacade --> CommandHistory
  ClinicActions <|.. AccessProxy
  ClinicActions <|.. DirectClinicActions
  AccessProxy --> DirectClinicActions : рұқсат болса ғана
```

## 2. State: жазылу күйлері
```mermaid
classDiagram
  class Appointment {
    -AppointmentState state
    +cancel()
    +checkIn(ticket, at)
    +call()
    +complete()
    +markNoShow()
  }
  class AppointmentState {
    <<abstract>>
    +cancel() AppointmentState
    +checkIn() AppointmentState
    +call() AppointmentState
    +complete() AppointmentState
    +markNoShow() AppointmentState
  }
  Appointment --> AppointmentState
  AppointmentState <|-- BookedState
  AppointmentState <|-- WaitingState
  AppointmentState <|-- InProgressState
  AppointmentState <|-- FinishedState
```

```mermaid
stateDiagram-v2
  [*] --> BOOKED
  BOOKED --> WAITING : checkIn
  BOOKED --> CANCELLED : cancel
  BOOKED --> NO_SHOW : markNoShow
  WAITING --> IN_PROGRESS : call
  WAITING --> CANCELLED : cancel
  WAITING --> NO_SHOW : markNoShow
  IN_PROGRESS --> COMPLETED : complete
  COMPLETED --> [*]
  CANCELLED --> [*]
  NO_SHOW --> [*]
```

## 3. Chain of Responsibility: жазылуды тексеру
```mermaid
classDiagram
  class BookingRule {
    <<abstract>>
    -BookingRule next
    +chain(first, rest)$ BookingRule
    +check(patient, slot)
    #verify(patient, slot)*
  }
  BookingRule <|-- SlotIsFreeRule
  BookingRule <|-- NotInPastRule
  BookingRule <|-- NoTimeClashRule
  BookingRule --> BookingRule : next
  BookingService --> BookingRule
```

## 4. Strategy: кезек тәртібі
```mermaid
classDiagram
  class QueueOrder {
    <<interface>>
    +comparator() Comparator
    +name() String
  }
  QueueOrder <|.. FifoQueueOrder
  QueueOrder <|.. PriorityQueueOrder
  QueueService --> QueueOrder
```

## 5. Command: undo
```mermaid
classDiagram
  class Command {
    <<interface>>
    +execute()
    +undo()
    +description() String
  }
  class CommandHistory {
    -Deque~Command~ done
    +run(command)
    +undoLast()
  }
  Command <|.. BookAppointmentCommand
  Command <|.. CancelAppointmentCommand
  CommandHistory --> Command
  BookAppointmentCommand --> BookingService : receiver
  CancelAppointmentCommand --> BookingService : receiver
```

## 6. Observer: оқиғалар
```mermaid
classDiagram
  class EventPublisher {
    +subscribe(listener)
    +publish(event)
  }
  class ClinicEventListener {
    <<interface>>
    +onEvent(event)
  }
  EventPublisher --> ClinicEventListener
  ClinicEventListener <|.. QueueBoard
  ClinicEventListener <|.. PatientNotifier
  BookingService --> EventPublisher
  QueueService --> EventPublisher
```

## 7. Factory + Adapter: хабарлама арналары
```mermaid
classDiagram
  class ReminderChannel {
    <<interface>>
    +code() String
    +send(patient, message) boolean
  }
  class ReminderChannelFactory {
    +register(code, creator)
    +create(code) ReminderChannel
  }
  ReminderChannel <|.. SmsChannelAdapter
  ReminderChannel <|.. EmailChannel
  ReminderChannel <|.. TelegramChannel
  SmsChannelAdapter --> KazSmsGatewayClient : adapts
  ReminderChannelFactory --> ReminderChannel
  PatientNotifier --> ReminderChannelFactory
```

## 8. Template Method: дәрігер кестесі
```mermaid
classDiagram
  class ScheduleReport {
    <<abstract>>
    +render(doctor, lines) String
    +format()* String
    #header(doctor)* String
    #row(line)* String
    #footer(lines) String
  }
  ScheduleReport <|-- TextScheduleReport
  ScheduleReport <|-- CsvScheduleReport
```
