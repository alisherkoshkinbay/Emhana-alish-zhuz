# ADR-0004: Хабарлама арналары үшін Factory және Adapter

- Status: accepted
- Date: 2026-11-30
- Deciders: Әлішер Кошкинбай, Жұлдызхан Таханов

## Context
Әр пациент хабарламаны өз арнасымен алады: SMS немесе email (`Patient.preferredChannel`). Сыртқы SMS
қызметі (`KazSmsGatewayClient`) біздің жүйеден басқаша жұмыс істейді: нөмірді `7XXXXXXXXXX` түрінде
күтеді және нәтижені сан кодымен береді.

## Options considered
1. **Сервисте `switch (patient.preferredChannel())` және SMS қызметін тікелей шақыру** — Pros: қарапайым. Cons: әр жаңа арна сервисті өзгертеді, жүйе бір SMS жеткізушіге байланады.
2. **Abstract Factory** — Pros: өнімдер жанұясын жасайды. Cons: бізде жанұя жоқ, тек бір өнім түрі (арна) бар — артық.
3. **Factory (тіркелген жасаушылар) + Adapter** — Pros: арна кодынан объект жасалады, жаңа арна = жаңа класс + `App`-та бір жол; SMS қызметінің ерекшеліктері тек адаптердің ішінде. Cons: белгісіз арна коды тек бағдарлама жұмыс істеп тұрғанда анықталады.

## Decision
We chose 3-нұсқа: `ReminderChannelFactory` (Factory), `SmsChannelAdapter` (Adapter), `EmailChannel`.

## Consequences
Good: SMS жеткізушіні ауыстыру тек жаңа адаптер жазуды талап етеді; M3-те Telegram арнасы (US-10)
дәл осы жолмен қосылады (`ChannelFactoryAndAdapterTest`, `NotificationTest`).
Bad / cost: белгісіз арна коды `IllegalArgumentException` береді — тестпен тексерілген.