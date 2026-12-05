# TikTok P-EGE

![TikTok P-EGE с кубической овечкой. 600 заданий ФИПИ](assets/github-cover.jpg)

**[Скачать P-EGE для TikTok You и TikTok](https://github.com/gl1st4321/TikTok-P-EGE/releases/download/v0.4.1/TikTok-P-EGE.apk)** · [Официальный TikTok в Google Play](https://play.google.com/store/apps/details?id=com.zhiliaoapp.musically)

Если TikTok ещё не установлен, открой P-EGE и нажми **«Скачать TikTok You»**. Загрузка откроется в браузере по ссылке авторов мода. После установки вернись в P-EGE, выбери предметы и включи счётчик в специальных возможностях Android. Карточка покажет кнопку **«Открыть TikTok»**, когда клиент появится на телефоне.

В этой же карточке есть переход на страницу TikTok You с другими способами загрузки. Для входа через Google остаётся доступен официальный TikTok из Google Play. Android может сообщить о конфликте подписей при смене клиента. Перед ручным удалением установленного TikTok сохрани нужные черновики.

**[Архивная объединённая версия для Android ARM64 · 406 МБ](https://github.com/gl1st4321/TikTok-P-EGE/releases/download/v0.3.1-preview/TikTok-P-EGE-0.3.1.apk)**　·　[Страница выпуска](https://github.com/gl1st4321/TikTok-P-EGE/releases/tag/v0.3.1-preview)　·　[Исходный код](app/src/main/java/app/pege)

Листаешь рекомендации в TikTok You. После десятого свайпа появляется вопрос ЕГЭ. Можно ответить сразу, посмотреть разбор и вернуться к ролику или собрать задания в очередь на вечер.

## Какие задания внутри

| Предмет | Карточек |
| :--- | ---: |
| Математика · база | 405 |
| Математика · профиль | 93 |
| Русский язык | 50 |
| Обществознание | 52 |
| **Всего** | **600** |

В банк входят **553 карточки из открытого банка ФИПИ** и **47 из демоверсий 2027 года**. У карточек открытого банка указан поисковый номер ФИПИ. Ответы и объяснения для них подготовлены в проекте. Задания хранятся в APK и доступны офлайн. [Открытый банк ФИПИ](https://fipi.ru/ege/otkrytyy-bank-zadaniy-ege) · [Демоверсии](https://fipi.ru/ege/demoversii-specifikacii-kodifikatory) · [Все карточки в JSON](app/src/main/assets/bank.json)

## Первое включение объединённой версии

1. Установи объединённый APK. В него уже входят TikTok You 5.2 (47.9.3) и P-EGE. Если установлен TikTok с другой подписью, Android отклонит обновление. Перед удалением старого клиента сохрани нужные черновики.
2. Открой ленту и нажми кнопку **ЕГЭ**. Выбери один или несколько предметов.
3. Оставь интервал в 10 свайпов или укажи свой. В режиме **Сразу** откроется вопрос, в режиме **Копить** его можно решить позже во вкладке заданий.

Объединённая версия работает в одном пакете. Счётчик учитывает вертикальные свайпы в главном окне, поэтому прокрутка внутри другого раздела этого окна тоже может засчитаться. Запуск и работа рекомендаций на физическом телефоне для этого выпуска пока не проверены.

## Для разработчиков

| Часть проекта | Где смотреть |
| :--- | :--- |
| Предметы, очередь и проверка ответов | [Study.java](app/src/main/java/app/pege/Study.java) |
| Кнопка ЕГЭ и обработка свайпов внутри клиента | [Integrated.java](app/src/main/java/app/pege/Integrated.java) |
| Настройки и экран задания | [Home.java](app/src/main/java/app/pege/Home.java) |
| Сборка единого APK | [integration](integration/) |

<details>
<summary><strong>Как собрать проект</strong></summary>

Нужны JDK 17, Android SDK Platform 35 и Build Tools 36.0.0. Укажи расположение SDK через ANDROID_HOME или sdk.dir в local.properties.

~~~sh
./gradlew testDebugUnitTest assembleRelease
python integration/build.py TikTokYou.apk app/build/outputs/apk/release/app-release-unsigned.apk APKEditor-1.4.9.jar combined.apk
~~~

На Windows используй gradlew.bat. Второй шаг принимает оригинальный APK TikTok You 5.2 и APKEditor 1.4.9. Выровняй combined.apk через zipalign с параметром -P 16, затем подпиши через apksigner. Для отдельного приложения-компаньона достаточно задачи assembleDebug.

</details>

Код P-EGE и пояснения проекта доступны по [лицензии MIT](LICENSE). Условия заданий принадлежат их авторам. Проект независим от TikTok, TikTok You и ФИПИ.
