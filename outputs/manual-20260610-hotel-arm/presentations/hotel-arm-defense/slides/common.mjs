
const ASSETS = {
  "logical_model_user": "D:/МиВЛГУ/РКПП/KURS ISHI/Yangi kurs ishi (2)/Yangi kurs ishi/outputs/manual-20260610-hotel-arm/presentations/hotel-arm-defense/assets/logical_model_user.png",
  "physical_model_user": "D:/МиВЛГУ/РКПП/KURS ISHI/Yangi kurs ishi (2)/Yangi kurs ishi/outputs/manual-20260610-hotel-arm/presentations/hotel-arm-defense/assets/physical_model_user.png",
  "use_case_user": "D:/МиВЛГУ/РКПП/KURS ISHI/Yangi kurs ishi (2)/Yangi kurs ishi/outputs/manual-20260610-hotel-arm/presentations/hotel-arm-defense/assets/use_case_user.png",
  "architecture": "D:/МиВЛГУ/РКПП/KURS ISHI/Yangi kurs ishi (2)/Yangi kurs ishi/outputs/manual-20260610-hotel-arm/presentations/hotel-arm-defense/assets/architecture.png",
  "process": "D:/МиВЛГУ/РКПП/KURS ISHI/Yangi kurs ishi (2)/Yangi kurs ishi/outputs/manual-20260610-hotel-arm/presentations/hotel-arm-defense/assets/process.png",
  "classes": "D:/МиВЛГУ/РКПП/KURS ISHI/Yangi kurs ishi (2)/Yangi kurs ishi/outputs/manual-20260610-hotel-arm/presentations/hotel-arm-defense/assets/classes.png"
};
const SLIDES = [
  {
    "k": "cover",
    "title": "Разработка АРМ администратора гостиницы",
    "subtitle": "Курсовая работа по дисциплине «Разработка кроссплатформенных приложений»",
    "meta": [
      "Студент: Арзимуротов А. М., ПИн-123",
      "Руководитель: Кульков Я. Ю.",
      "Муром, 2026"
    ]
  },
  {
    "k": "bullets",
    "title": "Актуальность темы",
    "lead": "Гостинице нужен единый инструмент для быстрого и точного учета операций администратора.",
    "bullets": [
      "ручной учет повышает риск двойного бронирования и потери истории;",
      "статусы номеров должны обновляться сразу после брони, заселения и выезда;",
      "администратору важно быстро искать свободные номера по датам и типу;",
      "печать карточки гостя и счета снижает количество ручных документов."
    ],
    "side": "Проблема: данные о гостях, номерах, услугах и счетах должны быть связаны в одной системе."
  },
  {
    "k": "tasks",
    "title": "Цель и задачи работы",
    "lead": "Цель: разработать кроссплатформенное JavaFX-приложение для автоматизации рабочего места администратора гостиницы.",
    "steps": [
      "Анализ предметной области и требований",
      "Проектирование базы данных PostgreSQL",
      "Разработка интерфейса JavaFX/FXML",
      "Реализация сервисов, DAO и профиля администратора",
      "Тестирование ключевых пользовательских сценариев"
    ]
  },
  {
    "k": "stakeholders",
    "title": "Стейкхолдеры системы",
    "items": [
      [
        "Администратор",
        "оформляет брони, заселение, услуги и выезд"
      ],
      [
        "Гость",
        "получает быструю регистрацию и корректный счет"
      ],
      [
        "Руководство",
        "контролирует загрузку и историю операций"
      ],
      [
        "Разработчик",
        "сопровождает Maven-проект и SQL-схему"
      ]
    ]
  },
  {
    "k": "stack",
    "title": "Технологический стек",
    "items": [
      [
        "Java 17",
        "основной язык реализации"
      ],
      [
        "JavaFX 17",
        "настольный интерфейс"
      ],
      [
        "FXML + CSS",
        "разделение разметки и оформления"
      ],
      [
        "Maven",
        "сборка и запуск javafx:run"
      ],
      [
        "JDBC",
        "доступ к PostgreSQL"
      ],
      [
        "JUnit 5",
        "проверка сервисной логики"
      ]
    ]
  },
  {
    "k": "image",
    "title": "Архитектура приложения",
    "lead": "Приложение построено по слоям: интерфейс, контроллеры, сервисы, DAO/JDBC, PostgreSQL и утилиты.",
    "image": "architecture",
    "caption": "Слоистая архитектура JavaFX-приложения"
  },
  {
    "k": "structure",
    "title": "Структура программного проекта",
    "items": [
      [
        "controller",
        "KirishController, BoshController, BandQilishController, HisobController"
      ],
      [
        "service",
        "BronService, TurarService, HisobService, AdminProfileService"
      ],
      [
        "dao",
        "MehmonDao, XonaDao, BandQilishDao, TurarDao, XizmatDao"
      ],
      [
        "model",
        "Mehmon, Xona, BandQilish, Turar, Xizmat, AdminProfile"
      ],
      [
        "resources",
        "FXML-экраны, CSS-стиль, messages_ru/uz.properties"
      ],
      [
        "test",
        "JUnit-тесты сервисов и ParolHasher"
      ]
    ]
  },
  {
    "k": "db",
    "title": "Проектирование базы данных",
    "lead": "В PostgreSQL реализована полная схема предметной области hotel_arm.",
    "tables": [
      "mehmonlar",
      "xonalar",
      "band_qilishlar",
      "turarlar",
      "xizmatlar",
      "korsatilgan_xizmatlar",
      "audit_jurnal",
      "admin_profillar"
    ],
    "notes": [
      "внешние ключи связывают гостей, номера, брони и проживание;",
      "ограничения CHECK защищают даты и количество услуг;",
      "schema.sql создает роль hotel_admin, demo-данные, OWNER TO и GRANT."
    ]
  },
  {
    "k": "functions",
    "title": "Хранимые функции и алгоритмы БД",
    "items": [
      [
        "bosh_xona_topish",
        "ищет свободные номера по датам и типу, исключая активные брони и текущие проживания"
      ],
      [
        "chiqish_rasmiylashtirish",
        "рассчитывает стоимость проживания и услуг, закрывает проживание и освобождает номер"
      ],
      [
        "Права доступа",
        "роль hotel_admin получает права на таблицы, последовательности и функции"
      ]
    ]
  },
  {
    "k": "security",
    "title": "Аутентификация, профиль и аудит",
    "bullets": [
      "вход выполняется по данным из таблицы admin_profillar;",
      "пароль хранится в виде хэша и проверяется через ParolHasher;",
      "администратор может менять логин, имя, пароль и фотографию;",
      "audit_jurnal предназначен для фиксации важных операций приложения."
    ],
    "side": "Demo-вход: hotel_admin / hotel2026"
  },
  {
    "k": "ui",
    "title": "Пользовательский интерфейс",
    "lead": "Интерфейс сделан как простое dashboard-приложение с боковой навигацией.",
    "modules": [
      "Номера",
      "Гости",
      "Бронирование",
      "Заселение",
      "Услуги",
      "Выезд и счет",
      "Профиль администратора"
    ],
    "notes": [
      "каждый раздел описан отдельным FXML-файлом;",
      "таблицы и фильтры помогают быстро находить нужные записи;",
      "CSS обеспечивает единый аккуратный вид экранов."
    ]
  },
  {
    "k": "localization",
    "title": "Локализация и документы",
    "items": [
      [
        "RU / UZ",
        "подписи интерфейса хранятся в messages_ru.properties и messages_uz.properties"
      ],
      [
        "Печать",
        "регистрационная карточка гостя и счет формируются в едином стиле"
      ],
      [
        "Экспорт",
        "документы сохраняются в папку exports/"
      ],
      [
        "Предпросмотр",
        "администратор видит документ перед печатью"
      ]
    ]
  },
  {
    "k": "image",
    "title": "Основной пользовательский сценарий",
    "lead": "Полный цикл работы: вход → поиск номера → бронь → заселение → услуги → счет → выезд.",
    "image": "process",
    "caption": "Сценарии обработки данных в приложении"
  },
  {
    "k": "image",
    "title": "Логическая модель данных",
    "lead": "Модель показывает сущности предметной области и их связи на уровне бизнес-объектов.",
    "image": "logical_model_user",
    "caption": "Рисунок В.1 — Логическая модель данных"
  },
  {
    "k": "image",
    "title": "Физическая модель данных",
    "lead": "Физическая модель отражает реальные таблицы PostgreSQL, типы полей, ключи и связи.",
    "image": "physical_model_user",
    "caption": "Рисунок В.2 — Физическая модель данных"
  },
  {
    "k": "image",
    "title": "Диаграмма вариантов использования",
    "lead": "Диаграмма показывает, какие действия выполняет администратор и как СУБД участвует в проверке/аудите.",
    "image": "use_case_user",
    "caption": "Рисунок В.3 — Диаграмма вариантов использования"
  },
  {
    "k": "testing",
    "title": "Тестирование программного продукта",
    "items": [
      [
        "BronServiceTest",
        "создание брони и обработка пересечения дат"
      ],
      [
        "TurarServiceTest",
        "заселение и оформление выезда"
      ],
      [
        "HisobServiceTest",
        "формирование строк счета"
      ],
      [
        "ParolHasherTest",
        "проверка хэша и неверного пароля"
      ],
      [
        "Ручные проверки UI",
        "вход, поиск номера, бронь, заселение, услуги, счет"
      ]
    ]
  },
  {
    "k": "launch",
    "title": "Запуск и демонстрация",
    "lead": "Проект запускается стандартным Maven-способом, как лабораторные работы по дисциплине.",
    "steps": [
      "Создать базу hotel_arm в PostgreSQL",
      "Выполнить schema.sql от пользователя postgres",
      "Запустить mvn clean compile",
      "Запустить mvn javafx:run",
      "Войти hotel_admin / hotel2026"
    ]
  },
  {
    "k": "results",
    "title": "Полученные результаты",
    "bullets": [
      "создан Maven-проект на Java 17 и JavaFX 17;",
      "реализованы модули номеров, гостей, бронирования, заселения, услуг, счета и профиля;",
      "подготовлена PostgreSQL-схема с функциями и demo-данными;",
      "добавлена локализация RU/UZ, печать и экспорт документов;",
      "подготовлены JUnit-тесты и чек-листы ручной проверки."
    ]
  },
  {
    "k": "conclusion",
    "title": "Заключение",
    "lead": "Курсовая работа демонстрирует полный цикл разработки кроссплатформенного приложения: от анализа предметной области до запуска и тестирования.",
    "bullets": [
      "цель работы достигнута: АРМ администратора гостиницы разработан;",
      "архитектура разделена на понятные слои и пригодна для сопровождения;",
      "база данных отражает реальные процессы гостиницы;",
      "проект готов к демонстрации и дальнейшему развитию."
    ],
    "final": "Спасибо за внимание!"
  }
];
const NAVY = '#1f4e79';
const BLUE = '#2f75b5';
const TEXT = '#111827';
const MUTED = '#475569';
const LIGHT = '#f3f7fb';
const LINE = '#d8e2ec';
function box(ctx, slide, x, y, w, h, fill = LIGHT, line = LINE) { return ctx.addShape(slide, { x, y, w, h, fill, line: ctx.line(line, 1) }); }
function addTitle(ctx, slide, title, lead = '') {
  ctx.addText(slide, { text: title, x: 60, y: 34, w: 1060, h: 54, fontSize: 34, bold: true, color: NAVY, typeface: 'DejaVu Sans' });
  ctx.addShape(slide, { x: 60, y: 94, w: 1120, h: 2, fill: NAVY, line: ctx.line('#00000000', 0) });
  if (lead) ctx.addText(slide, { text: lead, x: 64, y: 112, w: 1080, h: 58, fontSize: 20, color: MUTED, typeface: 'DejaVu Sans' });
}
function footer(ctx, slide, n) { ctx.addShape(slide, { x: 60, y: 660, w: 1080, h: 1, fill: LINE, line: ctx.line('#00000000', 0) }); ctx.addText(slide, { text: String(n).padStart(2, '0'), x: 1160, y: 644, w: 60, h: 32, fontSize: 18, color: NAVY, align: 'right', typeface: 'DejaVu Sans' }); }
function bullets(ctx, slide, items, x, y, w, fontSize = 24, gap = 44) { items.forEach((item, i) => { ctx.addText(slide, { text: '•', x, y: y + i * gap - 2, w: 24, h: 28, fontSize, color: BLUE, bold: true, typeface: 'DejaVu Sans' }); ctx.addText(slide, { text: item, x: x + 34, y: y + i * gap, w, h: gap - 4, fontSize, color: TEXT, typeface: 'DejaVu Sans' }); }); }
function numbered(ctx, slide, items, x, y, w, gap = 72) { items.forEach((item, i) => { box(ctx, slide, x, y + i * gap, 48, 42, '#ffffff', BLUE); ctx.addText(slide, { text: String(i + 1), x, y: y + i * gap + 7, w: 48, h: 28, fontSize: 20, bold: true, align: 'center', color: NAVY, typeface: 'DejaVu Sans' }); ctx.addText(slide, { text: item, x: x + 68, y: y + i * gap + 5, w, h: 38, fontSize: 24, color: TEXT, typeface: 'DejaVu Sans' }); }); }
function cardGrid(ctx, slide, items, x, y, cols, cardW, cardH, gapX, gapY) { items.forEach((it, idx) => { const col = idx % cols; const row = Math.floor(idx / cols); const cx = x + col * (cardW + gapX); const cy = y + row * (cardH + gapY); box(ctx, slide, cx, cy, cardW, cardH, '#ffffff', LINE); ctx.addText(slide, { text: it[0], x: cx + 18, y: cy + 16, w: cardW - 36, h: 28, fontSize: 21, bold: true, color: NAVY, typeface: 'DejaVu Sans' }); ctx.addText(slide, { text: it[1], x: cx + 18, y: cy + 54, w: cardW - 36, h: cardH - 64, fontSize: 17, color: TEXT, typeface: 'DejaVu Sans' }); }); }
function tableList(ctx, slide, rows, x, y, w, rowH = 46) { rows.forEach((row, i) => { const yy = y + i * rowH; ctx.addShape(slide, { x, y: yy, w, h: rowH, fill: i % 2 === 0 ? '#ffffff' : '#f8fafc', line: ctx.line(LINE, 1) }); ctx.addText(slide, { text: row[0], x: x + 16, y: yy + 10, w: 210, h: 28, fontSize: 18, bold: true, color: NAVY, typeface: 'DejaVu Sans' }); ctx.addText(slide, { text: row[1], x: x + 240, y: yy + 10, w: w - 260, h: 30, fontSize: 17, color: TEXT, typeface: 'DejaVu Sans' }); }); }
async function imageSlide(presentation, ctx, data, n) {
  const slide = presentation.slides.add();
  addTitle(ctx, slide, data.title, data.lead || '');
  const diagramLayouts = {
    logical_model_user: { x: 35, y: 136, w: 1210, h: 472, captionY: 620, captionW: 1100 },
    physical_model_user: { x: 35, y: 136, w: 1210, h: 472, captionY: 620, captionW: 1100 },
    use_case_user: { x: 35, y: 164, w: 1210, h: 420, captionY: 603, captionW: 1100 }
  };
  const layout = diagramLayouts[data.image]
    || { x: 115, y: data.lead ? 175 : 135, w: 1050, h: 390, captionY: 598, captionW: 1040 };
  await ctx.addImage(slide, {
    path: ASSETS[data.image],
    x: layout.x,
    y: layout.y,
    w: layout.w,
    h: layout.h,
    fit: 'contain',
    alt: data.caption || data.title
  });
  ctx.addText(slide, {
    text: data.caption || '',
    x: (1280 - layout.captionW) / 2,
    y: layout.captionY,
    w: layout.captionW,
    h: 34,
    fontSize: 20,
    color: TEXT,
    align: 'center',
    typeface: 'DejaVu Sans'
  });
  footer(ctx, slide, n);
  return slide;
}
export async function makeSlide(presentation, ctx, index) {
  const data = SLIDES[index - 1];
  if (data.k === 'cover') { const slide = presentation.slides.add(); ctx.addText(slide, { text: 'Министерство науки и высшего образования Российской Федерации\nМуромский институт (филиал) ВлГУ\nКафедра ПИН', x: 92, y: 42, w: 1090, h: 70, fontSize: 18, color: MUTED, align: 'center', typeface: 'DejaVu Sans' }); ctx.addText(slide, { text: data.title, x: 110, y: 170, w: 1060, h: 108, fontSize: 40, bold: true, color: NAVY, align: 'center', typeface: 'DejaVu Sans' }); ctx.addShape(slide, { x: 250, y: 296, w: 780, h: 2, fill: NAVY, line: ctx.line('#00000000', 0) }); ctx.addText(slide, { text: data.subtitle, x: 150, y: 326, w: 980, h: 60, fontSize: 22, color: TEXT, align: 'center', typeface: 'DejaVu Sans' }); data.meta.forEach((m, i) => ctx.addText(slide, { text: m, x: 390, y: 470 + i * 38, w: 520, h: 30, fontSize: 20, color: TEXT, align: 'center', typeface: 'DejaVu Sans' })); footer(ctx, slide, index); return slide; }
  if (data.k === 'image') return imageSlide(presentation, ctx, data, index);
  const slide = presentation.slides.add(); addTitle(ctx, slide, data.title, data.lead || '');
  if (['bullets','security','results','conclusion'].includes(data.k)) { bullets(ctx, slide, data.bullets, 90, data.lead ? 190 : 145, 760, 24, 56); if (data.side) { box(ctx, slide, 905, 205, 260, 210, '#ffffff', BLUE); ctx.addText(slide, { text: data.side, x: 930, y: 232, w: 210, h: 150, fontSize: 22, bold: true, color: NAVY, align: 'center', valign: 'middle', typeface: 'DejaVu Sans' }); } if (data.final) ctx.addText(slide, { text: data.final, x: 370, y: 570, w: 540, h: 46, fontSize: 30, bold: true, color: NAVY, align: 'center', typeface: 'DejaVu Sans' }); }
  else if (data.k === 'tasks' || data.k === 'launch') { numbered(ctx, slide, data.steps, 110, 190, 950, 74); }
  else if (['stakeholders','stack','localization','functions','testing'].includes(data.k)) { cardGrid(ctx, slide, data.items, 84, 165, 2, 520, data.k === 'testing' ? 78 : 96, 44, 24); }
  else if (data.k === 'structure') { tableList(ctx, slide, data.items, 110, 150, 1010, 64); }
  else if (data.k === 'db') { const names = data.tables.map(t => [t, 'таблица PostgreSQL схемы hotel_arm']); cardGrid(ctx, slide, names, 82, 168, 4, 260, 72, 24, 20); bullets(ctx, slide, data.notes, 110, 520, 900, 19, 34); }
  else if (data.k === 'ui') { cardGrid(ctx, slide, data.modules.map(m => [m, 'рабочий раздел интерфейса']), 80, 175, 4, 260, 70, 24, 20); bullets(ctx, slide, data.notes, 120, 500, 920, 20, 38); }
  footer(ctx, slide, index); return slide;
}
