# Pattern Register

One row per pattern **actually used**. Each row points to real classes and a test.
`scripts/check-deliverables.sh` counts rows.

| # | Pattern | Lecture | Problem in this project (the smell it removes) | Key classes | Test | Alternative considered |
|---|---------|---------|-----------------------------------------------|-------------|------|------------------------|
| 1 | Factory Method (Creational) | 3-дәріс | Әр пациент хабарламаны өз арнасымен алады: SMS немесе email. Factory пациенттің таңдауына қарай керек арнаны жасайды, ал жаңа арна жаңа класпен қосылады | `ReminderChannelFactory`, `ReminderChannel` | `ChannelFactoryAndAdapterTest` | **Сервисте switch (арна түрі бойынша).** Алмадық, себебі әр жаңа арна сервисті өзгертеді |
| 2 | Adapter (Structural) | 4-дәріс | Сыртқы SMS қызметі біздің жүйеден басқаша жұмыс істейді: нөмірді басқа форматта күтеді, жауапты сан кодымен береді. Adapter оны біздің хабарлама арнасына сай етеді | `SmsChannelAdapter`, `KazSmsGatewayClient` | `ChannelFactoryAndAdapterTest` | **SMS қызметін сервистен тікелей шақыру.** Алмадық, себебі жүйе бір SMS жеткізушіге байланып қалады |
| 3 | Observer (Behavioral) | 5-дәріс | Бір оқиға болғанда (жазылды, бас тартылды, шақырылды) кезек экраны жаңаруы және пациентке хабарлама кетуі керек. Сервис тек «оқиға болды» деп хабарлайды, ал экран мен хабарлама өздері жаңарады | `EventPublisher`, `ClinicEventListener`, `QueueBoard`, `PatientNotifier` | `ObserverTest`, `ServiceEventsTest` | **Сервистен экранды және SMS-ті тікелей шақыру.** Алмадық, себебі сервис бәрін біліп кетеді, ал жаңа тыңдаушы қосу сервисті өзгертеді |
| 4 | Command (Behavioral) | 5-дәріс | Тіркеуші қателесіп жазылудан бас тартса, оны дәл бұрынғыдай қайтару керек: күйі, талоны, слоты. Command әр әрекетті жеке объект етеді, ол бұрынғы күйді есте сақтайды | `Command`, `CancelAppointmentCommand`, `BookAppointmentCommand`, `CommandHistory` | `CommandUndoTest` | **Сервисте «соңғы бас тартылған жазылу» өрісін сақтау.** Алмадық, себебі ол тек бір әрекетті қайтарады, ал талон жоғалады |
| 5 | Template Method (Behavioral) | 6-дәріс | Дәрігер кестесі екі түрде шығады: мәтін және CSV. Екеуінде де қадамдар бірдей (тақырып → жолдар → қорытынды). Ортақ қаңқа бір жерде, әр формат тек өз бөлігін жазады | `ScheduleReport`, `TextScheduleReport`, `CsvScheduleReport` | `ScheduleReportTest` | **Әр форматты бөлек толық жазу.** Алмадық, себебі бірдей код қайталанады |
| 6 | Proxy (Structural) | 4-дәріс | US-09: кез келген адам кез келген жазылудан бас тарта алатын және бөтен дәрігердің кезегін шақыра алатын. Proxy нақты орындаушымен бірдей интерфейсті іске асырады, бірақ алдымен рөлді тексереді: пациент — тек өз жазылуы, дәрігер — тек өз кезегі | `ClinicActions`, `AccessProxy`, `DirectClinicActions`, `CurrentUser` | `AccessProxyTest`, `AppConsoleTest` | **Рұқсатты `BookingService`/`QueueService` ішінде тексеру.** Алмадық, себебі сервистер «кім кірді» дегенді білмеуі керек және бұл тексерулер әр әдісте қайталанар еді |
| 7 | Chain of Responsibility (Behavioral) | 5-дәріс | Жазылу алдындағы тексерістер (слот бос, өткен уақыт емес, уақыт қақтығысы жоқ) `book()` ішінде `if`-тер болып тізіліп тұрды; жаңа ереже қосу әдісті ұзартатын. Енді әр тексеріс — жеке ереже, олар тізбекке жалғанады, біреуі құласа тізбек тоқтайды | `BookingRule`, `SlotIsFreeRule`, `NotInPastRule`, `NoTimeClashRule` | `BookingRuleChainTest`, `BookingServiceTest` | **`book()` ішінде `if`-терді қалдыру.** Алмадық, себебі әр жаңа ереже `BookingService`-ті өзгертеді, ал ережелерді бөлек тестілеу мүмкін емес |
| 8 | State (Behavioral) | 5-дәріс | Жазылу күйі `Appointment` ішінде 5 әдістің әрқайсысында `if (status != …)` арқылы бөлек тексерілетін (аудит #1); оқытушы 60-жолдан қате тапқан. Енді әр күй — жеке класс, ол қандай әрекетке рұқсат барын және келесі күйді өзі біледі | `AppointmentState`, `BookedState`, `WaitingState`, `InProgressState`, `FinishedState` | `AppointmentStateTest`, `DomainModelTest` | **enum + `switch` әр әдісте.** Алмадық, себебі ережелер бәрібір әр әдіске шашылып қалады, ал жаңа күй қосу барлық `switch`-ті өзгертеді |
| 9 | Strategy (Behavioral) | 5-дәріс | Кезек тек келу реті бойынша сұрыпталатын, бұл `QueueService` ішіне қатты жазылған (аудит #3); ал емханада басымдығы бар пациенттер кезектен тыс кіреді. Енді сұрыптау тәртібі — ауыстырылатын объект, оны `App` таңдайды | `QueueOrder`, `FifoQueueOrder`, `PriorityQueueOrder` | `QueueOrderTest`, `QueueServiceTest` | **`QueueService`-те `if (priorityMode)` тармағы.** Алмадық, себебі әр жаңа тәртіп сервисті өзгертеді, ал тәртіптерді бөлек тестілеу қиын |
| 10 | Facade (Structural) | 4-дәріс | `ConsoleUi` 8 параметр алып, 8 түрлі класқа тәуелді болды (аудит #4): мәзір жазылуды, кезекті, undo тарихын, рұқсатты өзі ұйымдастыратын. Енді UI тек `ClinicFacade`-ті біледі, ал фасад ішкі сервистерді біріктіреді | `ClinicFacade` | `ClinicFacadeTest`, `AppConsoleTest` | **UI-ға сервистерді бұрынғыдай жеке-жеке беру.** Алмадық, себебі әр жаңа сервис `ConsoleUi` конструкторын өзгертеді, ал UI бизнес-ағынды (мысалы, жазылу → undo тарихына қосу) өзі білуі керек болады |

## Combination
**Facade + Proxy.** `ClinicFacade` рұқсат қажет әрекеттерді (бас тарту, пациентті шақыру) сервиске тікелей емес, `ClinicActions` интерфейсі арқылы жібереді, ал оның артында `AccessProxy` тұр. Сонда UI бір кіру нүктесін ғана біледі, ал рұқсат тексерісі фасадқа да, сервиске де араласпайды. Тест: `ClinicFacadeTest.facadeSendsProtectedActionsThroughProxy`.

## Architecture pattern
### Repository
Repository бизнес-логиканы деректердің қайда және қалай сақталатынынан бөледі. Сервис тек интерфейсті біледі, сондықтан InMemory сақтауды кейін дерекқорға ауыстырсақ, сервис өзгермейді.

Негізгі кластар:
- `AppointmentRepository`, `DoctorRepository`, `PatientRepository`, `SlotRepository` — domain қабатындағы интерфейстер.
- `InMemoryAppointmentRepository`, `InMemoryDoctorRepository`, `InMemoryPatientRepository`, `InMemorySlotRepository` — infra қабатында деректерді жадта сақтайды.
- `BookingService`, `QueueService` — бизнес-логика, тек интерфейстерді қолданады.

Repository GoF паттерндерінен бөлек, архитектуралық паттерн ретінде қарастырылады ([ADR-0001](adr/0001-layered-architecture.md)).
## Rejected patterns
At least two patterns you considered and decided NOT to use, with the reason (YAGNI). Link the ADR.

| Pattern | Why rejected | ADR |
|---------|--------------|-----|
| Abstract Factory | Бізде өзара байланысты объектілер тобын бірге құру қажеттілігі жоқ. Хабарлама арнасын таңдауға Factory Method жеткілікті | [ADR-0001](adr/0001-layered-architecture.md) |
| Decorator | Хабарлама арналарына логтау қосу үшін қарастырдық. Алмадық, себебі журналды ешкім оқымайды. Керек болса, Observer тыңдаушысы ретінде қосуға болады (YAGNI) | [ADR-0001](adr/0001-layered-architecture.md) |
| Singleton | Ортақ жасырын объект тесттерді бір-біріне тәуелді етеді. Әр объектінің бір ғана данасын `App` класы өзі құрып, конструктор арқылы береді | [ADR-0001](adr/0001-layered-architecture.md) |
| Builder | Appointment объектісін жасау үшін қарастырдық. Алмадық: ол тек бір жерде (`BookingService.book`) жасалады, параметрлерді шатастыру қаупін тесттер ұстайды (YAGNI) | [ADR-0001](adr/0001-layered-architecture.md) |
