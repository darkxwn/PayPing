# PayPing

[![Build & Release PayPing](https://github.com/darkxwn/PayPing/actions/workflows/android-ci.yml/badge.svg)](https://github.com/darkxwn/PayPing/actions/workflows/android-ci.yml)
[![Latest Release](https://img.shields.io/github/v/release/darkxwn/PayPing?label=Release&color=0E7C66)](https://github.com/darkxwn/PayPing/releases/latest)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![License: GPLv3](https://img.shields.io/badge/License-GPLv3-blue.svg)

Простое и полностью автономное Android-приложение для напоминаний о предстоящих списаниях — подписках, кредитах, аренде, связи и налогах, чтобы вы всегда успевали вовремя пополнить счёт.

Все данные о платежах и история хранятся локально на вашем устройстве и не передаются на сторонние серверы. Доступ к сети используется только при переходе по ссылкам и для будущих сетевых функций (проверка обновлений, курсы валют).

## Скачать APK

[![Download Universal](https://img.shields.io/badge/APK-Universal-0E7C66?logo=android&logoColor=white)](https://github.com/darkxwn/PayPing/releases/latest/download/payping-universal.apk)
[![Download ARM64](https://img.shields.io/badge/APK-ARM64%20armv8-2E7D32?logo=android&logoColor=white)](https://github.com/darkxwn/PayPing/releases/latest/download/payping-arm64-v8a.apk)
[![Download ARMv7](https://img.shields.io/badge/APK-ARMv7-388E3C?logo=android&logoColor=white)](https://github.com/darkxwn/PayPing/releases/latest/download/payping-armeabi-v7a.apk)
[![Download x86_64](https://img.shields.io/badge/APK-x86__64%20x64-455A64?logo=android&logoColor=white)](https://github.com/darkxwn/PayPing/releases/latest/download/payping-x86_64.apk)

- **ARM64 (armv8)** — подойдёт для большинства современных смартфонов.
- **ARMv7** — для более старых 32-битных устройств.
- **x86_64 (x64)** — для эмуляторов и планшетов/устройств на x64.
- **Universal** — универсальный файл, если не знаете архитектуру устройства.

Все версии и описания изменений также доступны на странице [Releases](https://github.com/darkxwn/PayPing/releases).

## Основные возможности

- **Понятный список и сводка:** списания автоматически делятся на *Просрочено*, *Сегодня*, *Ближайшие* и *Позже*, а сверху видно общую сумму на ближайшие 7 дней и до конца месяца (отдельно по каждой валюте).
- **Гибкие напоминания:** настройка разовых или повторяющихся списаний (*ежедневно / еженедельно / ежемесячно / ежегодно*), выбор точного времени уведомления (`ЧЧ:ММ`) и предварительных напоминаний (в день списания, за 1, 2, 3, 5, 7 или 14 дней).
- **Отметка оплаты и история:** кнопка **«Готово»** на карточке или прямо в уведомлении переносит платёж в историю и сдвигает повторяемое списание на следующую дату.
- **Удобство и сохранность данных:** поддержка русского и английского языков, светлая/тёмная/системная тема, выбор валюты по умолчанию и резервное копирование в файл `.json`.

## Лицензия

[GNU General Public License v3.0](LICENSE)
