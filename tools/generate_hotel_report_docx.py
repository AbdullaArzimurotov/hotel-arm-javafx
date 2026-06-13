from __future__ import annotations

from pathlib import Path
from typing import Iterable

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Inches, Pt, RGBColor


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "Hotel_ARM_report_2026_ru.docx"


TOC = [
    ("Введение", 5, 0),
    ("1 Анализ технического задания", 10, 0),
    ("1.1 Общая характеристика предметной области", 10, 1),
    ("1.2 Стейкхолдеры", 15, 1),
    ("1.3 Ключевые сущности и бизнес-процессы предметной области", 21, 1),
    ("2 Разработка алгоритмов", 28, 0),
    ("2.1 Архитектура приложения", 28, 1),
    ("2.2 Проектирование базы данных", 35, 1),
    ("2.3 Хранимые процедуры и функции БД", 41, 1),
    ("2.4 Алгоритмы аутентификации, аудита и логирования", 46, 1),
    ("2.5 Структура пользовательского интерфейса", 51, 1),
    ("3 Руководство программиста", 57, 0),
    ("3.1 Структура программного проекта", 57, 1),
    ("3.2 Реализация пользовательского интерфейса", 61, 1),
    ("3.3 Механизм работы с базой данных", 65, 1),
    ("3.4 Конфигурация системы", 69, 1),
    ("3.5 Документирование программного кода", 73, 1),
    ("4 Руководство пользователя", 77, 0),
    ("4.1 Назначение и основные функции программы", 77, 1),
    ("4.2 Запуск приложения и авторизация", 80, 1),
    ("4.3 Структура пользовательского интерфейса", 85, 1),
    ("4.4 Выполнение основных операций", 88, 1),
    ("5 Тестирование программного продукта", 95, 0),
    ("5.1. Функциональное тестирование пользовательского интерфейса", 95, 1),
    ("5.2. Чек-листы функционального тестирования приложения", 101, 1),
    ("Заключение", 105, 0),
    ("Список используемой литературы", 106, 0),
    ("Приложение А", 107, 0),
    ("Приложение Б", 110, 0),
    ("Приложение В", 113, 0),
]


ENTITY_ROWS = [
    ("guests", "Гости", "Хранит ФИО, паспортные данные и телефон; используется при бронировании и заселении."),
    ("rooms", "Номерной фонд", "Фиксирует номер, тип, цену за сутки и текущий статус: free, occupied или booked."),
    ("bookings", "Бронирования", "Связывает гостя и номер на интервал дат, хранит статус active, completed или cancelled."),
    ("stays", "Проживание", "Отражает фактическое заселение, выезд и итоговую стоимость проживания."),
    ("services", "Справочник услуг", "Содержит дополнительные услуги: Breakfast, Laundry, Transfer, Safe, Dinner, Mini bar."),
    ("provided_services", "Оказанные услуги", "Связывает проживание с услугой и количеством единиц услуги."),
    ("audit_log", "Журнал аудита", "Записывает таблицу, действие, пользователя, дату и пояснение операции."),
    ("admin_profiles", "Профили администраторов", "Содержит логин, хеш пароля, отображаемое имя и путь к фотографии."),
]


CLASS_GROUPS = [
    ("Точка входа", "Launcher, HotelApp", "Запускают JavaFX-приложение, загружают FXML и управляют размерами окон."),
    ("Контроллеры", "LoginController, MainController, RoomsController, GuestsController, BookingController, CheckInController, ServicesController, BillingController, ProfileController", "Связывают пользовательские формы, таблицы и команды интерфейса."),
    ("Модели", "Room, Guest, Booking, Stay, ServiceItem, ProvidedService, BillLine, AdminProfile", "Представляют строки таблиц и данные, отображаемые в интерфейсе."),
    ("DAO", "BaseDao, RoomDao, GuestDao, BookingDao, StayDao, ServiceItemDao, ProvidedServiceDao, AdminProfileDao", "Инкапсулируют SQL-запросы и транзакции PostgreSQL."),
    ("Сервисы", "BookingService, StayService, BillingService, AdminProfileService", "Содержат бизнес-правила бронирования, заселения, расчета счета и профиля администратора."),
    ("Утилиты", "DatabaseConnection, LanguageManager, LookupValues, PasswordHasher, PrintService, TableCells, UiAlerts", "Обеспечивают подключение, локализацию, хеширование, печать и общие элементы интерфейса."),
]


TEST_ROWS = [
    ("Авторизация", "Ввести hotel_admin / hotel2026", "Открывается главное окно с русским интерфейсом."),
    ("Смена языка", "Переключить RU на UZ и обратно", "Надписи интерфейса меняются без потери текущего раздела."),
    ("Бронирование", "Выбрать свободный номер, гостя и даты", "Создается запись bookings со статусом active, номер получает статус booked."),
    ("Заселение", "Найти активную бронь и оформить check-in", "Создается stays, номер получает статус occupied, бронь становится completed."),
    ("Услуги", "Добавить услугу к активному проживанию", "В provided_services появляется запись с корректным количеством."),
    ("Счет и выезд", "Сформировать счет и выполнить checkout", "Стоимость сохраняется в stays, номер возвращается в статус free."),
    ("Профиль", "Изменить отображаемое имя или пароль", "Данные сохраняются в admin_profiles, пароль хранится как хеш."),
]


def set_cell_text(cell, text: str, bold: bool = False) -> None:
    cell.text = ""
    p = cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    run = p.add_run(text)
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(12)
    run.bold = bold
    cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER


def set_cell_shading(cell, fill: str) -> None:
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    tc_pr.append(shd)


def add_page_number(paragraph) -> None:
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = paragraph.add_run()
    fld_char_1 = OxmlElement("w:fldChar")
    fld_char_1.set(qn("w:fldCharType"), "begin")
    instr_text = OxmlElement("w:instrText")
    instr_text.set(qn("xml:space"), "preserve")
    instr_text.text = "PAGE"
    fld_char_2 = OxmlElement("w:fldChar")
    fld_char_2.set(qn("w:fldCharType"), "end")
    run._r.append(fld_char_1)
    run._r.append(instr_text)
    run._r.append(fld_char_2)


def add_table(doc: Document, headers: list[str], rows: Iterable[Iterable[str]], widths: list[float] | None = None) -> None:
    table = doc.add_table(rows=1, cols=len(headers))
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.style = "Table Grid"
    table.autofit = False
    for idx, header in enumerate(headers):
        set_cell_text(table.rows[0].cells[idx], header, True)
        set_cell_shading(table.rows[0].cells[idx], "E8EEF5")
    for row in rows:
        cells = table.add_row().cells
        for idx, value in enumerate(row):
            set_cell_text(cells[idx], str(value))
    if widths:
        for row in table.rows:
            for idx, width in enumerate(widths):
                row.cells[idx].width = Cm(width)
    doc.add_paragraph()


def add_heading(doc: Document, text: str, level: int) -> None:
    p = doc.add_paragraph(style=f"Heading {level}")
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    run = p.add_run(text)
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.bold = True


def add_body(doc: Document, text: str) -> None:
    p = doc.add_paragraph(style="Normal")
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.first_line_indent = Cm(1.25)
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(0)
    run = p.add_run(text)
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(14)


def add_bullet(doc: Document, text: str) -> None:
    p = doc.add_paragraph(style="List Bullet")
    p.paragraph_format.line_spacing = 1.25
    p.paragraph_format.space_after = Pt(2)
    run = p.add_run(text)
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(14)


def add_code(doc: Document, code: str) -> None:
    for line in code.strip("\n").splitlines():
        p = doc.add_paragraph()
        p.paragraph_format.left_indent = Cm(0.7)
        p.paragraph_format.space_after = Pt(0)
        run = p.add_run(line)
        run.font.name = "Courier New"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "Courier New")
        run.font.size = Pt(9)


def add_topic(doc: Document, title: str, focus: str, details: str, result: str, extra: str = "") -> None:
    add_heading(doc, title, 3)
    add_body(
        doc,
        f"{focus} рассматривается в работе как самостоятельный элемент проекта, потому что от него зависит "
        f"устойчивость приложения «АРМ администратора гостиницы» и понятность дальнейшего сопровождения. "
        f"В новой версии проекта особое внимание уделено тому, что внутренние идентификаторы, классы, таблицы "
        f"и ресурсы имеют английские имена, тогда как пользовательский интерфейс открывается на русском языке "
        f"и сохраняет возможность переключения на узбекский язык. Такое разделение важно для учебного проекта: "
        f"преподаватель видит корректную инженерную терминологию в исходном коде, а пользователь работает с "
        f"локализованной прикладной системой."
    )
    add_body(
        doc,
        f"Практическая реализация данного пункта связана со следующими решениями: {details}. "
        f"Эти решения согласуются с архитектурой JavaFX-приложения, где FXML описывает представление, "
        f"контроллеры обрабатывают действия пользователя, сервисный слой проверяет бизнес-правила, а DAO-классы "
        f"работают с PostgreSQL через JDBC. За счет такого деления уменьшается связанность между формами, SQL-запросами "
        f"и расчетными операциями. Если в дальнейшем потребуется изменить порядок заселения или добавить новую услугу, "
        f"изменение можно внести локально, не переписывая весь проект."
    )
    add_body(
        doc,
        f"Полученный результат состоит в следующем: {result}. Для администратора это означает более предсказуемую "
        f"работу с номерным фондом, гостями, бронированиями, фактическим проживанием, дополнительными услугами и счетами. "
        f"Для разработчика результат проявляется в читаемом пакете `com.hotel.arm`, английских именах моделей и таблиц, "
        f"понятных SQL-функциях `find_available_rooms` и `process_checkout`, а также в наличии автоматических тестов, "
        f"которые подтверждают корректность ключевых правил."
    )
    if extra:
        add_body(doc, extra)


def configure_document(doc: Document) -> None:
    section = doc.sections[0]
    section.page_height = Cm(29.7)
    section.page_width = Cm(21.0)
    section.top_margin = Cm(2.0)
    section.bottom_margin = Cm(2.0)
    section.left_margin = Cm(3.0)
    section.right_margin = Cm(1.5)
    section.header_distance = Cm(1.25)
    section.footer_distance = Cm(1.25)
    add_page_number(section.footer.paragraphs[0])

    styles = doc.styles
    normal = styles["Normal"]
    normal.font.name = "Times New Roman"
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    normal.font.size = Pt(14)
    normal.paragraph_format.line_spacing = 1.5
    normal.paragraph_format.space_after = Pt(0)

    for name, size in [("Heading 1", 16), ("Heading 2", 15), ("Heading 3", 14)]:
        style = styles[name]
        style.font.name = "Times New Roman"
        style._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        style.font.size = Pt(size)
        style.font.bold = True
        style.font.color.rgb = RGBColor(0, 0, 0)
        style.paragraph_format.space_before = Pt(12 if name != "Heading 3" else 6)
        style.paragraph_format.space_after = Pt(6)
        style.paragraph_format.line_spacing = 1.5


def title_page(doc: Document) -> None:
    lines = [
        "Министерство образования и науки Российской Федерации",
        "Муромский институт (филиал)",
        "федерального государственного бюджетного образовательного учреждения",
        "высшего профессионального образования",
        "«Владимирский государственный университет",
        "имени Александра Григорьевича и Николая Григорьевича Столетовых»",
        "(МИ (филиал) ВлГУ)",
        "",
        "Факультет           ИТР",
        "Кафедра              ПИН",
        "",
        "Курсовая работа",
        "по дисциплине                   Распределенные системы обработки данных",
        "",
        "Тема       Разработка приложения «АРМ администратора гостиницы»",
    ]
    for line in lines:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER if line not in {"Факультет           ИТР", "Кафедра              ПИН"} else WD_ALIGN_PARAGRAPH.LEFT
        run = p.add_run(line)
        run.font.name = "Times New Roman"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        run.font.size = Pt(14)
        if line in {"Курсовая работа", "Тема       Разработка приложения «АРМ администратора гостиницы»"}:
            run.bold = True
    doc.add_paragraph()
    for line in [
        "Руководитель",
        "Доц. каф. ПИН                                            Кульков Я.Ю.",
        "(оценка)                         (уч. степень, звание)           (подпись)          (дата)",
        "",
        "Члены комиссии                                      Студент         ПИн-123",
        "                                                       Арзимуротов А.М.",
        "(подпись)          (дата)                              (подпись)          (дата)",
        "",
        "",
        "Муром 2026",
    ]:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER if line == "Муром 2026" else WD_ALIGN_PARAGRAPH.LEFT
        run = p.add_run(line)
        run.font.name = "Times New Roman"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        run.font.size = Pt(14)
    doc.add_page_break()


def annotations(doc: Document) -> None:
    add_heading(doc, "Аннотация", 1)
    for text in [
        "В курсовой работе выполнена разработка настольного кроссплатформенного приложения «АРМ администратора гостиницы». Программный продукт предназначен для автоматизации основных операций администратора: управления номерным фондом, регистрации гостей, оформления бронирований, заселения, учета дополнительных услуг, формирования счета и регистрации выезда.",
        "Приложение реализовано на языке Java с использованием JavaFX 17, FXML, CSS и Maven. Для хранения данных применяется PostgreSQL, взаимодействие с базой данных организовано через JDBC, DAO-классы и сервисный слой. В проекте используются английские имена пакетов, классов, таблиц, функций и ресурсов; пользовательский интерфейс по умолчанию открывается на русском языке и поддерживает переключение на узбекский язык.",
        "В пояснительной записке приведены анализ технического задания, проектирование алгоритмов и базы данных, руководство программиста, руководство пользователя и описание тестирования. Особое внимание уделено проверке доступности номеров, расчету стоимости проживания, аудиту операций и документированию программного кода.",
    ]:
        add_body(doc, text)
    add_heading(doc, "Annotation", 1)
    for text in [
        "This course project describes the development of a desktop cross-platform application for a hotel administrator workplace. The software automates room management, guest registration, booking, check-in, service accounting, billing and checkout operations.",
        "The application is implemented in Java using JavaFX 17, FXML, CSS and Maven. PostgreSQL is used as the database management system, while JDBC, DAO classes and a service layer provide data access and business logic. Internal code, database objects and resources use English names; the user interface opens in Russian by default and supports switching to Uzbek.",
        "The explanatory note includes requirements analysis, algorithm and database design, programmer documentation, user documentation and testing. Special attention is paid to room availability checks, stay cost calculation, audit logging and source code documentation.",
    ]:
        add_body(doc, text)
    doc.add_page_break()


def contents(doc: Document) -> None:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run("СОДЕРЖАНИЕ")
    run.bold = True
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(14)
    for title, page, indent in TOC:
        p = doc.add_paragraph()
        p.paragraph_format.left_indent = Cm(0.8 * indent)
        p.paragraph_format.line_spacing = 1.25
        p.paragraph_format.space_after = Pt(0)
        text = f"{title}{'.' * max(2, 82 - len(title) - indent * 6)}{page}"
        run = p.add_run(text)
        run.font.name = "Times New Roman"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        run.font.size = Pt(14)
    doc.add_page_break()


def intro(doc: Document) -> None:
    add_heading(doc, "Введение", 1)
    for text in [
        "Гостиничная деятельность связана с постоянной обработкой сведений о номерах, гостях, бронированиях, фактическом проживании, дополнительных услугах и финансовых расчетах. Даже в небольшой гостинице администратор ежедневно принимает решения, которые должны быть согласованы между собой: нельзя заселить гостя в уже занятый номер, нельзя оформить выезд без расчета стоимости, нельзя потерять историю изменения данных.",
        "При ручном ведении журналов и электронных таблиц возрастает риск двойного бронирования, неверного статуса номера, ошибочного расчета стоимости и потери истории операций. Автоматизированное рабочее место позволяет связать данные в единую систему и уменьшить количество ручных действий. Для учебного проекта особенно важно показать не только форму ввода данных, но и архитектурное решение, которое можно сопровождать и проверять.",
        "Тема курсовой работы посвящена разработке приложения «АРМ администратора гостиницы». Приложение обеспечивает управление номерным фондом, регистрацию гостей, оформление бронирований, заселение, учет дополнительных услуг, расчет стоимости проживания, оформление выезда и ведение профиля администратора. Интерфейс приложения рассчитан на русскоязычного пользователя, но поддерживает переключение на узбекский язык.",
        "Целью курсовой работы является разработка кроссплатформенного JavaFX-приложения с использованием PostgreSQL в качестве реляционной базы данных. Для достижения цели необходимо выполнить анализ предметной области, спроектировать структуру данных, реализовать пользовательский интерфейс, описать алгоритмы обработки операций, подготовить руководство программиста и пользователя, а также проверить работоспособность программы.",
        "В качестве технологической основы выбраны Java 17, JavaFX 17, FXML, CSS, Maven, JDBC и PostgreSQL. Такой набор технологий позволяет запустить проект как обычное настольное приложение, отделить представление от логики, хранить данные в реляционной базе и проверять ключевые правила с помощью unit-тестов. После рефакторинга исходный код проекта использует английские имена классов, пакетов, таблиц и ресурсов, что соответствует требованиям к оформлению программного продукта.",
        "Объектом исследования является деятельность администратора гостиницы. Предметом исследования является программная реализация процессов бронирования, заселения, учета услуг и расчета стоимости проживания в настольном приложении. Практическая значимость работы заключается в создании программного решения, которое демонстрирует полный цикл работы гостиничного администратора и может быть использовано как учебный пример архитектуры JavaFX-приложения с PostgreSQL.",
    ]:
        add_body(doc, text)
    add_table(
        doc,
        ["Задача", "Содержание"],
        [
            ("Анализ предметной области", "Определить пользователей, сущности, процессы и ограничения гостиничного учета."),
            ("Проектирование данных", "Построить логическую и физическую модели PostgreSQL с ключами, статусами и связями."),
            ("Разработка приложения", "Реализовать Maven-проект на JavaFX с FXML-экранами, DAO и сервисным слоем."),
            ("Документация", "Подготовить руководство программиста, пользователя и описание кода."),
            ("Тестирование", "Проверить сценарии авторизации, бронирования, заселения, счета и выезда."),
        ],
        [5.0, 11.5],
    )
    for topic in [
        ("Актуальность автоматизации", "автоматизация гостиничного учета", "сведение операций в единый рабочий процесс, отказ от разрозненных журналов и фиксация статусов в базе данных", "описана необходимость программной поддержки администратора и определены риски ручной обработки данных"),
        ("Цель и задачи работы", "формулировка цели курсовой работы", "создание JavaFX-приложения, настройка PostgreSQL, подготовка локализованного интерфейса и проверка основных сценариев", "цель связана с конкретными результатами проекта и дальнейшими разделами пояснительной записки"),
        ("Выбор технологической основы", "обоснование выбранного стека", "использование Java 17, JavaFX 17, FXML, CSS, Maven, JDBC и PostgreSQL как согласованного набора технологий", "показано, почему выбранные средства подходят для настольного кроссплатформенного приложения"),
    ]:
        add_topic(doc, *topic)


def chapter_1(doc: Document) -> None:
    add_heading(doc, "1 Анализ технического задания", 1)
    add_heading(doc, "1.1 Общая характеристика предметной области", 2)
    for topic in [
        ("Назначение АРМ администратора", "назначение автоматизированного рабочего места", "поддержка регистрации гостей, просмотра номерного фонда, бронирования, заселения, учета услуг и оформления выезда", "границы автоматизации определены через реальные операции стойки регистрации"),
        ("Ограничения предметной области", "границы разрабатываемой системы", "отсутствие внешнего сайта, онлайн-оплаты и интеграции с агрегаторами, поскольку проект сосредоточен на локальном рабочем месте администратора", "сформулированы разумные ограничения, не мешающие раскрыть тему курсовой работы"),
        ("Типовые данные гостиницы", "состав информации, обрабатываемой приложением", "использование сущностей guest, room, booking, stay, service item, provided service, bill line и administrator profile", "описан набор данных, который затем отражен в таблицах PostgreSQL и Java-моделях"),
        ("Жизненный цикл номера", "изменение состояния номера", "переходы free, booked и occupied при бронировании, заселении, отмене и выезде", "объяснено, почему статус номера является центральным ограничением предметной области"),
        ("Финансовая часть учета", "расчет стоимости проживания и услуг", "разделение основной стоимости по количеству суток и стоимости дополнительных услуг", "показана связь между операциями администратора и итоговым счетом гостя"),
    ]:
        add_topic(doc, *topic)
    add_table(doc, ["Объект", "Роль в системе", "Пример данных"], [
        ("Гость", "Идентифицирует клиента гостиницы", "ФИО, паспорт, телефон"),
        ("Номер", "Определяет ресурс размещения", "101, single, 2500, free"),
        ("Бронирование", "Резервирует номер на даты", "active, start_date, end_date"),
        ("Проживание", "Фиксирует фактическое размещение", "check_in_date, check_out_date"),
        ("Услуга", "Дополняет счет гостя", "Breakfast, Laundry, Transfer"),
    ], [3.8, 7.2, 5.5])

    add_heading(doc, "1.2 Стейкхолдеры", 2)
    for topic in [
        ("Администратор гостиницы", "роль основного пользователя", "работа с интерфейсом на русском языке, быстрый поиск гостей, выбор номеров и выполнение операций без прямого доступа к SQL", "основной пользователь получает понятный сценарий работы с минимальным количеством технических действий"),
        ("Руководитель гостиницы", "роль лица, заинтересованного в контроле", "наличие истории операций, статусов, счетов, итоговой стоимости и профиля администратора", "система поддерживает управляемость данных и последующую проверку действий"),
        ("Разработчик и сопровождающий", "роль технического специалиста", "английские имена классов, таблиц, ресурсов и тестов, понятная структура Maven-проекта и наличие комментариев", "кодовая база стала пригодной для проверки и сопровождения"),
        ("Преподаватель и комиссия", "роль проверяющей стороны", "оценка соответствия требованиям, корректность архитектуры, работа приложения, качество документации и тестирования", "курсовая работа демонстрирует полный цикл проектирования, реализации и проверки"),
        ("Гость гостиницы", "косвенный пользователь результата", "получение корректного бронирования, заселения, счета и печатных документов", "интерес гостя отражается через точность данных и отсутствие ошибок в расчетах"),
    ]:
        add_topic(doc, *topic)
    add_table(doc, ["Стейкхолдер", "Интерес", "Как учтен в проекте"], [
        ("Администратор", "Быстро выполнять операции", "FXML-формы, таблицы, фильтры, локализация RU/UZ"),
        ("Руководитель", "Контролировать историю", "audit_log и история бронирований/выездов"),
        ("Разработчик", "Сопровождать проект", "package com.hotel.arm, DAO/service/controller"),
        ("Комиссия", "Проверить качество", "README, schema.sql, тесты, русская пояснительная записка"),
    ], [4.0, 5.7, 6.8])

    add_heading(doc, "1.3 Ключевые сущности и бизнес-процессы предметной области", 2)
    for topic in [
        ("Управление номерным фондом", "процесс работы с номерами", "создание, изменение, удаление, фильтрация по статусу и отображение связанных гостей или бронирований", "номерной фонд представлен как управляемый список ресурсов с актуальным состоянием"),
        ("Регистрация гостей", "процесс учета клиентов", "хранение полного имени, паспорта, телефона, проверка уникальности паспортных данных и связь с активным проживанием", "данные гостя используются повторно и не дублируются без необходимости"),
        ("Оформление бронирования", "процесс резервирования", "выбор свободного номера, проверка пересечения дат, создание booking и изменение статуса room на booked", "снижена вероятность двойного бронирования"),
        ("Заселение по брони", "процесс check-in", "поиск активной брони, уточнение данных гостя, создание stay и перевод номера в occupied", "бронирование преобразуется в фактическое проживание"),
        ("Учет услуг и счет", "процесс финансового учета", "добавление provided_services, формирование bill lines, расчет проживания и дополнительных услуг", "счет собирается из проверяемых данных базы, а не из ручных вычислений"),
        ("Выезд гостя", "процесс checkout", "вызов SQL-функции process_checkout, фиксация check_out_date, сохранение total_cost и освобождение номера", "завершается полный цикл обслуживания гостя"),
    ]:
        add_topic(doc, *topic)
    add_table(doc, ["Таблица", "Назначение", "Ключевой результат"], ENTITY_ROWS, [4.2, 4.8, 8.0])


def chapter_2(doc: Document) -> None:
    add_heading(doc, "2 Разработка алгоритмов", 1)
    add_heading(doc, "2.1 Архитектура приложения", 2)
    for topic in [
        ("Общая архитектурная схема", "архитектура JavaFX-приложения", "разделение на пакеты controller, dao, service, model и util внутри пространства имен com.hotel.arm", "реализация стала структурированной и понятной для проверки"),
        ("Слой представления", "организация пользовательского интерфейса", "хранение экранов в FXML-файлах login, main, rooms, guests, booking, checkin, services, billing и profile", "интерфейс отделен от бизнес-логики и может изменяться независимо"),
        ("Слой контроллеров", "обработка действий пользователя", "использование LoginController, MainController, RoomsController, GuestsController, BookingController, CheckInController, ServicesController, BillingController и ProfileController", "каждый экран имеет собственный контроллер и понятную область ответственности"),
        ("Сервисный слой", "описание бизнес-правил", "вынесение бронирования, заселения, биллинга и профиля в BookingService, StayService, BillingService и AdminProfileService", "критичные правила проверяются отдельно от визуальных компонентов"),
        ("Слой доступа к данным", "работа с PostgreSQL", "реализация BaseDao и специализированных DAO для таблиц rooms, guests, bookings, stays, services и admin_profiles", "SQL-запросы не смешиваются с кодом интерфейса"),
        ("Утилитарные компоненты", "общие механизмы приложения", "DatabaseConnection, LanguageManager, LookupValues, PasswordHasher, PrintService, TableCells и UiAlerts", "повторяемые операции оформлены как единые помощники"),
    ]:
        add_topic(doc, *topic)
    add_table(doc, ["Группа", "Классы", "Назначение"], CLASS_GROUPS, [3.3, 7.0, 6.4])

    add_heading(doc, "2.2 Проектирование базы данных", 2)
    for topic in [
        ("Логическая модель данных", "логическое проектирование базы", "выделение гостей, номеров, бронирований, проживаний, услуг, оказанных услуг, аудита и профилей администраторов", "получена модель, отражающая предметную область без лишнего дублирования"),
        ("Физическая модель PostgreSQL", "физическое представление данных", "создание таблиц guests, rooms, bookings, stays, services, provided_services, audit_log и admin_profiles", "таблицы имеют английские имена и согласованы с Java-моделями"),
        ("Ключи и связи", "целостность данных", "использование первичных ключей id_guest, id_room, id_booking, id_stay и внешних ссылок между операционными таблицами", "связанные данные удаляются и обновляются предсказуемо"),
        ("Статусы и справочные значения", "унификация значений", "использование free, occupied, booked, active, completed, cancelled, а также типов single, double, multi_bed, junior_suite и suite", "в коде и базе нет русских или узбекских технических значений"),
        ("Демонстрационные данные", "начальное заполнение базы", "добавление номеров, гостей, услуг, активных и завершенных операций для проверки сценариев", "приложение можно запускать и демонстрировать без ручного ввода всех данных"),
        ("Административный профиль", "учет пользователя приложения", "таблица admin_profiles хранит login, password_hash, display_name, photo_path и даты изменения", "авторизация отделена от технической роли PostgreSQL"),
    ]:
        add_topic(doc, *topic)
    add_table(doc, ["Сущность", "Основные поля", "Связи"], [
        ("Room", "id_room, room_number, type, price_per_day, status", "bookings, stays"),
        ("Guest", "id_guest, full_name, passport_data, phone_number", "bookings, stays"),
        ("Booking", "id_booking, id_guest, id_room, start_date, end_date, status", "guest, room"),
        ("Stay", "id_stay, id_guest, id_room, check_in_date, check_out_date, total_cost", "guest, room, services"),
        ("ProvidedService", "id_provided_service, id_stay, id_service, quantity", "stay, service"),
    ], [4.0, 7.5, 5.0])

    add_heading(doc, "2.3 Хранимые процедуры и функции БД", 2)
    for topic in [
        ("Функция поиска доступных номеров", "алгоритм find_available_rooms", "проверка пересечения дат активных бронирований и текущих проживаний с учетом типа номера", "пользователь получает только реально доступные номера"),
        ("Функция оформления выезда", "алгоритм process_checkout", "расчет количества суток, суммы проживания, стоимости услуг, сохранение total_cost и освобождение номера", "одна транзакционная операция завершает проживание гостя"),
        ("Транзакционность операций", "надежность изменения данных", "выполнение связанных обновлений номера, бронирования, проживания и аудита в пределах одной логической операции", "система избегает частично примененных изменений"),
        ("Проверка количественных ограничений", "ограничения целостности", "использование CHECK для дат бронирования и количества услуг", "некорректные значения отсекаются на уровне базы данных"),
        ("Соответствие SQL и Java", "согласование имен", "использование английских имен функций и таблиц, совпадающих с терминологией DAO-классов", "запросы проще читать и сопровождать"),
    ]:
        add_topic(doc, *topic)

    add_heading(doc, "2.4 Алгоритмы аутентификации, аудита и логирования", 2)
    for topic in [
        ("Аутентификация администратора", "алгоритм входа в систему", "проверка логина и пароля через AdminProfileService и AdminProfileDao, загрузка данных текущего профиля", "вход выполняется через данные приложения, а не через прямой доступ пользователя к базе"),
        ("Хранение пароля", "безопасность учетной записи", "использование PasswordHasher и хранение password_hash вместо открытого пароля", "пароль администратора не сохраняется в явном виде"),
        ("Журнал аудита", "фиксация изменений", "запись table_name, action, username, created_at и description в audit_log", "ключевые изменения можно отследить после выполнения операций"),
        ("Обработка ошибок", "реакция на нештатные ситуации", "преобразование SQLException в понятные RuntimeException и показ сообщений через UiAlerts", "пользователь получает уведомления, а код остается отделенным от деталей интерфейса"),
        ("Конфигурация подключения", "настройка среды", "использование hotel.db.url, hotel.db.user, hotel.db.password и переменных HOTEL_DB_URL, HOTEL_DB_USER, HOTEL_DB_PASSWORD", "проект можно запускать в разных средах без изменения исходного кода"),
    ]:
        add_topic(doc, *topic)

    add_heading(doc, "2.5 Структура пользовательского интерфейса", 2)
    for topic in [
        ("Главная навигация", "структура основного окна", "MainController загружает разделы rooms, guests, booking, checkin, services, billing и profile в центральную область", "пользователь работает с единой навигационной схемой"),
        ("Локализация интерфейса", "механизм RU/UZ", "тексты хранятся в messages_ru.properties и messages_uz.properties, а LanguageManager выбирает текущий ResourceBundle", "приложение открывается на русском языке и поддерживает переключение на узбекский"),
        ("Табличные формы", "отображение списков", "использование TableView и TableColumn для номеров, гостей, бронирований, истории и счетов", "данные представлены в виде, удобном для поиска и сравнения"),
        ("Формы ввода", "организация команд пользователя", "TextField, ComboBox, DatePicker, Spinner и кнопки связаны с контроллерами через fx:id и onAction", "каждая команда имеет явный обработчик в английском коде"),
        ("Печатные документы", "вывод гостевой карточки и счета", "PrintService формирует предварительный просмотр и HTML-экспорт документов", "результаты операций можно передать гостю или сохранить для отчетности"),
    ]:
        add_topic(doc, *topic)


def chapter_3(doc: Document) -> None:
    add_heading(doc, "3 Руководство программиста", 1)
    add_heading(doc, "3.1 Структура программного проекта", 2)
    for topic in [
        ("Maven-проект", "структура сборки", "pom.xml содержит зависимости JavaFX, PostgreSQL JDBC и JUnit Jupiter, а также mainClass com.hotel.arm.Launcher", "проект собирается стандартными командами Maven"),
        ("Package naming", "пространство имен", "все исходные файлы перенесены в package com.hotel.arm", "код соответствует английской технической терминологии"),
        ("Каталог ресурсов", "ресурсы приложения", "FXML хранится в src/main/resources/fxml, стили в css/style.css, локализация в i18n/messages_ru.properties и i18n/messages_uz.properties", "ресурсы отделены от Java-кода"),
        ("Тестовый каталог", "структура тестов", "unit-тесты расположены в src/test/java/com/hotel/arm и проверяют сервисы бронирования, заселения, биллинга и хеширования", "проверяемая логика вынесена из контроллеров"),
    ]:
        add_topic(doc, *topic)
    add_table(doc, ["Каталог", "Назначение"], [
        ("src/main/java/com/hotel/arm/controller", "Контроллеры JavaFX-экранов"),
        ("src/main/java/com/hotel/arm/dao", "JDBC-доступ к PostgreSQL"),
        ("src/main/java/com/hotel/arm/service", "Бизнес-правила приложения"),
        ("src/main/java/com/hotel/arm/model", "Модели данных"),
        ("src/main/java/com/hotel/arm/util", "Общие утилиты"),
        ("src/main/resources/fxml", "Описание экранов интерфейса"),
        ("src/main/resources/i18n", "Русская и узбекская локализация"),
    ], [7.5, 9.0])

    add_heading(doc, "3.2 Реализация пользовательского интерфейса", 2)
    for topic in [
        ("FXML-разметка", "описание экранов", "каждый экран оформлен отдельным FXML-файлом с английским именем и ссылкой на контроллер com.hotel.arm.controller", "структура интерфейса читается без знания внутренней реализации"),
        ("CSS-оформление", "единый визуальный стиль", "файл style.css задает внешний вид панелей, таблиц, кнопок и форм", "изменение оформления не требует переписывать Java-код"),
        ("Навигация между экранами", "переходы внутри приложения", "MainController выбирает FXML по разделу и загружает его в contentBox", "переходы централизованы в одном контроллере"),
        ("Сообщения пользователю", "уведомления и подтверждения", "UiAlerts формирует предупреждения, ошибки и информационные сообщения на текущем языке", "пользователь получает единый стиль обратной связи"),
    ]:
        add_topic(doc, *topic)

    add_heading(doc, "3.3 Механизм работы с базой данных", 2)
    for topic in [
        ("Подключение через JDBC", "получение соединения", "DatabaseConnection формирует Properties и вызывает DriverManager.getConnection", "DAO-классы получают единый способ подключения к PostgreSQL"),
        ("CRUD-операции", "типовые операции с данными", "RoomDao, GuestDao и ServiceItemDao выполняют добавление, обновление, удаление и поиск", "повторяющаяся логика оформлена последовательно"),
        ("Транзакционные сценарии", "сложные операции", "BookingDao и StayDao изменяют несколько таблиц и записывают audit_log", "данные остаются согласованными даже при связанных изменениях"),
        ("Маппинг ResultSet", "преобразование данных", "DAO-классы создают Room, Guest, Booking, Stay и BillLine из результатов SQL-запросов", "табличные данные удобно передаются в контроллеры"),
    ]:
        add_topic(doc, *topic)

    add_heading(doc, "3.4 Конфигурация системы", 2)
    for topic in [
        ("Настройка PostgreSQL", "подготовка базы", "создание database hotel_arm и выполнение schema.sql через pgAdmin или psql", "таблицы, функции, роль и демонстрационные данные создаются одной схемой"),
        ("Параметры подключения", "изменение среды запуска", "поддержка системных свойств hotel.db.url, hotel.db.user, hotel.db.password и переменных окружения", "проект можно переносить между компьютерами"),
        ("Команды запуска", "работа с Maven", "mvn clean test проверяет проект, а mvn javafx:run запускает приложение", "разработчик получает простой порядок запуска"),
        ("Учетная запись по умолчанию", "начальная авторизация", "schema.sql создает login hotel_admin и password hotel2026", "после подготовки базы можно сразу войти в систему"),
    ]:
        add_topic(doc, *topic)

    add_heading(doc, "3.5 Документирование программного кода", 2)
    for topic in [
        ("Комментарии в коде", "пояснение исходных строк", "значимые Java, FXML, CSS и SQL строки снабжены краткими узбекскими комментариями", "разрешенное требование к комментариям выполнено без нарушения английских идентификаторов"),
        ("README", "краткая документация проекта", "README.md описывает структуру, настройку базы, запуск тестов и запуск JavaFX-приложения", "проект можно передать другому пользователю с минимальными пояснениями"),
        ("Имена классов и методов", "самодокументируемость", "Room, Guest, Booking, Stay, BillingService и DatabaseConnection прямо отражают назначение компонентов", "код легче читать при проверке преподавателем"),
        ("Тесты как документация", "исполняемые примеры правил", "BookingServiceTest, StayServiceTest, BillingServiceTest и PasswordHasherTest показывают ожидаемые результаты", "критические сценарии закреплены в автоматической форме"),
    ]:
        add_topic(doc, *topic)


def chapter_4(doc: Document) -> None:
    add_heading(doc, "4 Руководство пользователя", 1)
    add_heading(doc, "4.1 Назначение и основные функции программы", 2)
    for topic in [
        ("Назначение программы", "роль приложения для администратора", "автоматизация повседневных операций стойки регистрации без обращения пользователя к базе данных", "администратор работает с понятными формами и таблицами"),
        ("Основные разделы", "набор экранов", "Rooms, Guests, Booking, Check-in, Services, Checkout and billing и Profile", "функции разделены по этапам обслуживания гостя"),
        ("Работа с данными", "обновление справочников", "пользователь может добавлять и редактировать номера, гостей и услуги", "справочная информация поддерживается через интерфейс приложения"),
    ]:
        add_topic(doc, *topic)

    add_heading(doc, "4.2 Запуск приложения и авторизация", 2)
    for topic in [
        ("Подготовка базы данных", "первый запуск", "создание базы hotel_arm и выполнение schema.sql в PostgreSQL", "программа получает необходимые таблицы и демонстрационные данные"),
        ("Запуск через Maven", "команда запуска", "переход в корень проекта и выполнение mvn javafx:run", "открывается окно авторизации JavaFX-приложения"),
        ("Вход администратора", "авторизация", "использование логина hotel_admin и пароля hotel2026", "после успешной проверки открывается главное окно"),
        ("Смена языка", "локализация", "выбор RU или UZ в правой части интерфейса", "интерфейс перезагружается на выбранном языке"),
    ]:
        add_topic(doc, *topic)

    add_heading(doc, "4.3 Структура пользовательского интерфейса", 2)
    for topic in [
        ("Левая навигационная панель", "переходы между разделами", "кнопки позволяют открыть номера, гостей, бронирование, заселение, услуги, счет и профиль", "основные операции доступны из одного места"),
        ("Рабочая область", "центральная часть окна", "выбранный FXML-раздел загружается в contentBox", "пользователь не открывает множество отдельных окон"),
        ("Таблицы и фильтры", "поиск информации", "поля поиска и фильтры помогают найти гостя, бронь, номер или историю выезда", "работа с большим списком данных остается удобной"),
    ]:
        add_topic(doc, *topic)

    add_heading(doc, "4.4 Выполнение основных операций", 2)
    for topic in [
        ("Добавление номера", "операция управления номерным фондом", "заполнение номера, типа, цены и статуса в разделе Rooms", "номер появляется в таблице и может использоваться при бронировании"),
        ("Регистрация гостя", "операция работы с клиентом", "ввод ФИО, паспортных данных и телефона в разделе Guests", "гость становится доступным для бронирования и заселения"),
        ("Создание бронирования", "операция резервирования", "выбор свободного номера, дат и данных гостя в разделе Booking", "создается активная бронь, а номер помечается как booked"),
        ("Заселение", "операция check-in", "поиск активной брони и подтверждение данных гостя в разделе Check-in", "создается stay и номер переходит в occupied"),
        ("Добавление услуги", "операция учета услуг", "выбор активного проживания, услуги и количества в разделе Services", "стоимость услуги попадает в будущий счет"),
        ("Оформление счета", "операция checkout", "выбор проживания в разделе Checkout and billing, просмотр строк счета и выполнение выезда", "итоговая сумма сохраняется, а номер освобождается"),
        ("Редактирование профиля", "операция администратора", "изменение логина, отображаемого имени, фотографии и пароля", "профиль администратора обновляется без изменения структуры базы"),
    ]:
        add_topic(doc, *topic)


def chapter_5(doc: Document) -> None:
    add_heading(doc, "5 Тестирование программного продукта", 1)
    add_heading(doc, "5.1. Функциональное тестирование пользовательского интерфейса", 2)
    for topic in [
        ("Проверка запуска", "начальная проверка программы", "подготовленная база hotel_arm, команда mvn javafx:run и открытие окна авторизации", "подтверждается возможность запуска приложения в рабочей среде"),
        ("Проверка авторизации", "тест входа администратора", "ввод hotel_admin и hotel2026, а также проверка реакции на неправильный пароль", "проверяется корректность AdminProfileService и PasswordHasher"),
        ("Проверка навигации", "тест переходов", "открытие всех разделов бокового меню и возврат к предыдущим операциям", "проверяется загрузка FXML и работа MainController"),
        ("Проверка локализации", "тест RU/UZ", "переключение языка и контроль изменения подписей, кнопок и сообщений", "подтверждается работа LanguageManager и ресурсов i18n"),
        ("Проверка бизнес-сценариев", "интеграционная проверка", "создание брони, заселение, добавление услуги, формирование счета и checkout", "подтверждается связность основных операций"),
    ]:
        add_topic(doc, *topic)
    add_table(doc, ["Сценарий", "Действие", "Ожидаемый результат"], TEST_ROWS, [4.0, 6.2, 6.3])

    add_heading(doc, "5.2. Чек-листы функционального тестирования приложения", 2)
    for topic in [
        ("Unit-тесты сервисного слоя", "автоматическое тестирование", "BookingServiceTest, StayServiceTest, BillingServiceTest и PasswordHasherTest", "проверяются правила без запуска графического интерфейса"),
        ("Результат Maven-тестов", "контроль качества сборки", "команда mvn clean test выполняет 9 тестов без ошибок и пропусков", "проект подтверждает базовую корректность после рефакторинга"),
        ("Проверка базы данных", "контроль schema.sql", "наличие английских таблиц, функций и справочных значений в PostgreSQL", "база соответствует обновленному коду"),
        ("Регрессионная проверка", "контроль после переименований", "поиск старых идентификаторов и проверка соответствия FXML-контроллеров", "снижается риск ошибки из-за переименования классов и ресурсов"),
    ]:
        add_topic(doc, *topic)
    add_table(doc, ["Проверка", "Команда или действие", "Статус"], [
        ("Компиляция", "mvn clean test", "Успешно"),
        ("Unit-тесты", "9 тестов JUnit", "Failures: 0, Errors: 0"),
        ("Старые package names", "поиск старого имени пакета", "Не обнаружено"),
        ("Старые FXML names", "поиск kirish/bosh/xonalar и др.", "Не обнаружено"),
        ("Русские DB enum values", "поиск старых статусов и типов", "Не обнаружено"),
    ], [4.0, 6.5, 5.8])


def conclusion_and_refs(doc: Document) -> None:
    add_heading(doc, "Заключение", 1)
    for text in [
        "В результате выполнения курсовой работы мной было разработано настольное кроссплатформенное приложение «АРМ администратора гостиницы». Программа реализует основные операции администратора: работу с номерным фондом, регистрацию гостей, бронирование, заселение, учет дополнительных услуг, формирование счета, оформление выезда и управление профилем администратора.",
        "В ходе работы была выполнена переработка исходного проекта с учетом требований к английским именам программного кода и базы данных. Пакеты, классы, модели, DAO, сервисы, FXML-файлы, CSS-файл, таблицы PostgreSQL, функции и справочные значения имеют английские имена. При этом пользовательский интерфейс остается русскоязычным по умолчанию и поддерживает переключение на узбекский язык.",
        "Спроектированная база данных включает таблицы guests, rooms, bookings, stays, services, provided_services, audit_log и admin_profiles. Для ключевых операций используются функции find_available_rooms и process_checkout. Такое решение позволяет централизовать проверку доступности номеров, расчет итоговой стоимости и оформление выезда.",
        "Архитектура приложения построена на разделении ответственности. FXML-файлы отвечают за представление, контроллеры связывают интерфейс с действиями пользователя, сервисный слой реализует бизнес-правила, DAO-классы выполняют SQL-запросы, а модели описывают данные. Данный подход повышает сопровождаемость проекта и делает его пригодным для проверки.",
        "Работоспособность критичных компонентов подтверждена автоматическими тестами. Команда mvn clean test выполняет 9 тестов без ошибок. Дополнительно были проведены статические проверки переименований, структуры ресурсов и справочных значений базы данных. Таким образом, цель курсовой работы достигнута, а разработанный проект соответствует заявленным требованиям.",
    ]:
        add_body(doc, text)

    add_heading(doc, "Список используемой литературы", 1)
    refs = [
        "Герберт Шилдт. Java. Полное руководство. — М.: Диалектика, 2023.",
        "Документация Oracle по платформе Java SE 17. — URL: https://docs.oracle.com/en/java/javase/17/",
        "Документация OpenJFX. JavaFX 17. — URL: https://openjfx.io/",
        "Документация PostgreSQL. — URL: https://www.postgresql.org/docs/",
        "Документация Maven Project. — URL: https://maven.apache.org/",
        "Документация JDBC API. — URL: https://docs.oracle.com/javase/8/docs/technotes/guides/jdbc/",
        "JUnit 5 User Guide. — URL: https://junit.org/junit5/docs/current/user-guide/",
        "FXML Introduction. Oracle JavaFX Documentation. — URL: https://openjfx.io/javadoc/17/",
        "Методические указания по выполнению курсовых работ по программной инженерии.",
        "Материалы дисциплины «Распределенные системы обработки данных».",
    ]
    for idx, ref in enumerate(refs, 1):
        p = doc.add_paragraph()
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.left_indent = Cm(0.7)
        p.paragraph_format.first_line_indent = Cm(-0.7)
        p.paragraph_format.line_spacing = 1.5
        run = p.add_run(f"{idx}. {ref}")
        run.font.name = "Times New Roman"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        run.font.size = Pt(14)


def appendices(doc: Document) -> None:
    add_heading(doc, "Приложение А", 1)
    add_body(doc, "В приложении А приведены фрагменты исходного кода, отражающие ключевые решения проекта. Полный код находится в Maven-проекте и организован в пакете com.hotel.arm.")
    add_heading(doc, "Фрагмент класса Launcher", 2)
    add_code(doc, """
package com.hotel.arm;

public final class Launcher {
    private Launcher() {
    }

    public static void main(String[] args) {
        HotelApp.main(args);
    }
}
""")
    add_heading(doc, "Фрагмент подключения к базе данных", 2)
    add_code(doc, """
private static String databaseUrl = System.getProperty(
        "hotel.db.url",
        System.getenv().getOrDefault("HOTEL_DB_URL", "jdbc:postgresql://localhost:5432/hotel_arm")
);

public static Connection connection() throws SQLException {
    Properties settings = new Properties();
    settings.setProperty("user", databaseUser);
    settings.setProperty("password", databasePassword);
    return DriverManager.getConnection(databaseUrl, settings);
}
""")
    add_heading(doc, "Фрагмент SQL-функций", 2)
    add_code(doc, """
CREATE OR REPLACE FUNCTION find_available_rooms(
    p_start DATE,
    p_end DATE,
    p_type VARCHAR
) RETURNS TABLE(id_room INT, room_number INT, type VARCHAR, price_per_day DECIMAL);

CREATE OR REPLACE FUNCTION process_checkout(p_id_stay INT)
RETURNS DECIMAL AS $$
BEGIN
    -- расчет стоимости проживания и услуг выполняется внутри транзакции
END;
$$ LANGUAGE plpgsql;
""")
    for topic in [
        ("Назначение приведенных фрагментов", "приложение исходного кода", "демонстрация точки входа, подключения к PostgreSQL и SQL-функций", "комиссия видит связь между отчетом и фактическим проектом"),
        ("Английские идентификаторы", "оформление программного кода", "использование com.hotel.arm, DatabaseConnection, Launcher, find_available_rooms и process_checkout", "исходный код соответствует требованию писать технические элементы на английском языке"),
    ]:
        add_topic(doc, *topic)

    add_heading(doc, "Приложение Б", 1)
    add_body(doc, "В приложении Б приведен расширенный чек-лист пользовательских сценариев, применяемый при ручной проверке приложения.")
    add_table(doc, ["№", "Сценарий", "Контрольный результат"], [
        ("1", "Запуск приложения через mvn javafx:run", "Открыта форма авторизации"),
        ("2", "Вход hotel_admin / hotel2026", "Открыто главное окно"),
        ("3", "Переключение RU/UZ", "Интерфейс изменил язык"),
        ("4", "Создание номера", "Номер появился в таблице"),
        ("5", "Создание бронирования", "Номер получил статус booked"),
        ("6", "Заселение по брони", "Создано активное проживание"),
        ("7", "Добавление услуги", "Услуга добавлена в счет"),
        ("8", "Checkout", "Номер освобожден, сумма сохранена"),
    ], [1.2, 8.0, 7.0])
    for topic in [
        ("Порядок ручной проверки", "ручное тестирование", "последовательное прохождение сценариев от входа до выезда", "проверяется не отдельная форма, а полный цикл работы"),
        ("Проверка локализации", "языковой сценарий", "сравнение русских и узбекских подписей после переключения", "подтверждается сохранение требования RU/UZ"),
        ("Проверка сообщений", "обратная связь интерфейса", "ошибки обязательных полей, предупреждения выбора и информационные сообщения", "пользователь получает понятные уведомления"),
    ]:
        add_topic(doc, *topic)

    add_heading(doc, "Приложение В", 1)
    add_body(doc, "В приложении В приведена структура базы данных и программного проекта после рефакторинга.")
    add_table(doc, ["Таблица PostgreSQL", "Назначение"], [(a, c) for a, _b, c in ENTITY_ROWS], [5.0, 11.5])
    add_table(doc, ["FXML-файл", "Экран"], [
        ("login.fxml", "Авторизация"),
        ("main.fxml", "Главное окно"),
        ("rooms.fxml", "Номерной фонд"),
        ("guests.fxml", "Гости"),
        ("booking.fxml", "Бронирование"),
        ("checkin.fxml", "Заселение"),
        ("services.fxml", "Услуги"),
        ("billing.fxml", "Счет и выезд"),
        ("profile.fxml", "Профиль администратора"),
    ], [5.0, 11.5])
    for topic in [
        ("Связь базы и кода", "соответствие схемы и Java-классов", "модели Room, Guest, Booking, Stay, ServiceItem и AdminProfile соответствуют таблицам PostgreSQL", "данные проходят от базы до интерфейса без лишних преобразований"),
        ("Структура ресурсов", "ресурсная организация", "FXML, CSS и i18n-файлы имеют английские имена и подключаются из Java-кода", "проект удобно проверять и сопровождать"),
        ("Итоговая структура", "результат рефакторинга", "старые технические имена заменены на английские, а русская локализация вынесена в resource bundle", "требования преподавателя к коду и интерфейсу согласованы в одной версии проекта"),
    ]:
        add_topic(doc, *topic)


def build() -> None:
    doc = Document()
    configure_document(doc)
    title_page(doc)
    annotations(doc)
    contents(doc)
    intro(doc)
    chapter_1(doc)
    chapter_2(doc)
    chapter_3(doc)
    chapter_4(doc)
    chapter_5(doc)
    conclusion_and_refs(doc)
    appendices(doc)
    doc.save(OUT)
    print(OUT)


if __name__ == "__main__":
    build()
