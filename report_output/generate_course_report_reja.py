from __future__ import annotations

import importlib.util
import json
from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION_START
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import (
    WD_ALIGN_PARAGRAPH,
    WD_BREAK,
    WD_LINE_SPACING,
    WD_TAB_ALIGNMENT,
    WD_TAB_LEADER,
)
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor


ROOT = Path(__file__).resolve().parents[1]
OLD_SCRIPT = ROOT / "report_output" / "generate_course_report.py"
OUT_DIR = ROOT / "report_output" / "final_report_reja"
DOCX_PATH = OUT_DIR / "КР_Арзимуротов_АМ_АРМ_администратора_гостиницы_новая_структура.docx"
TOC_JSON = OUT_DIR / "toc_pages.json"

OUT_DIR.mkdir(parents=True, exist_ok=True)

spec = importlib.util.spec_from_file_location("base_report_tools", OLD_SCRIPT)
base = importlib.util.module_from_spec(spec)
spec.loader.exec_module(base)


TOC_ENTRIES = [
    "Введение",
    "1 Анализ технического задания",
    "1.1 Общая характеристика предметной области",
    "1.2 Стейкхолдеры",
    "1.3 Ключевые сущности и бизнес-процессы предметной области",
    "2 Разработка алгоритмов",
    "2.1 Архитектура приложения",
    "2.2 Проектирование базы данных",
    "2.3 Хранимые процедуры и функции БД",
    "2.4 Алгоритмы аутентификации, аудита и логирования",
    "2.5 Структура пользовательского интерфейса",
    "3 Руководство программиста",
    "3.1 Структура программного проекта",
    "3.2 Реализация пользовательского интерфейса",
    "3.3 Механизм работы с базой данных",
    "3.4 Конфигурация системы",
    "3.5 Документирование программного кода",
    "4 Руководство пользователя",
    "4.1 Назначение и основные функции программы",
    "4.2 Запуск приложения и авторизация",
    "4.3 Структура пользовательского интерфейса",
    "4.4 Выполнение основных операций",
    "5 Тестирование программного продукта",
    "5.1. Функциональное тестирование пользовательского интерфейса",
    "5.2. Чек-листы функционального тестирования приложения",
    "Заключение",
    "Список используемой литературы",
    "Приложение А",
    "Приложение Б",
    "Приложение В",
]


DEFAULT_TOC_PAGES = {
    "Введение": 5,
    "1 Анализ технического задания": 8,
    "1.1 Общая характеристика предметной области": 9,
    "1.2 Стейкхолдеры": 11,
    "1.3 Ключевые сущности и бизнес-процессы предметной области": 13,
    "2 Разработка алгоритмов": 16,
    "2.1 Архитектура приложения": 17,
    "2.2 Проектирование базы данных": 20,
    "2.3 Хранимые процедуры и функции БД": 23,
    "2.4 Алгоритмы аутентификации, аудита и логирования": 25,
    "2.5 Структура пользовательского интерфейса": 27,
    "3 Руководство программиста": 30,
    "3.1 Структура программного проекта": 31,
    "3.2 Реализация пользовательского интерфейса": 33,
    "3.3 Механизм работы с базой данных": 35,
    "3.4 Конфигурация системы": 37,
    "3.5 Документирование программного кода": 39,
    "4 Руководство пользователя": 41,
    "4.1 Назначение и основные функции программы": 42,
    "4.2 Запуск приложения и авторизация": 44,
    "4.3 Структура пользовательского интерфейса": 46,
    "4.4 Выполнение основных операций": 48,
    "5 Тестирование программного продукта": 53,
    "5.1. Функциональное тестирование пользовательского интерфейса": 54,
    "5.2. Чек-листы функционального тестирования приложения": 57,
    "Заключение": 61,
    "Список используемой литературы": 64,
    "Приложение А": 66,
    "Приложение Б": 72,
    "Приложение В": 76,
}


def apply_styles(doc: Document) -> None:
    base.configure_document(doc)
    for style_name in ("Normal", "Heading 1", "Heading 2", "Heading 3"):
        style = doc.styles[style_name]
        style.font.name = "Times New Roman"
        style._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        style.font.color.rgb = RGBColor(0, 0, 0)
    normal = doc.styles["Normal"]
    normal.font.size = Pt(14)
    normal.paragraph_format.first_line_indent = Cm(1.25)
    normal.paragraph_format.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE
    normal.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    normal.paragraph_format.space_after = Pt(0)
    for name in ("Heading 1", "Heading 2", "Heading 3"):
        style = doc.styles[name]
        style.font.size = Pt(14)
        style.font.bold = True
        style.paragraph_format.first_line_indent = Cm(0)
        style.paragraph_format.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE
        style.paragraph_format.space_before = Pt(12)
        style.paragraph_format.space_after = Pt(6)


def para(
    doc: Document,
    text: str,
    *,
    align=None,
    bold: bool = False,
    italic: bool = False,
    size: int = 14,
) -> None:
    p = doc.add_paragraph()
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.line_spacing_rule = (
        WD_LINE_SPACING.SINGLE if align is not None else WD_LINE_SPACING.ONE_POINT_FIVE
    )
    p.paragraph_format.first_line_indent = Cm(0 if align is not None else 1.25)
    p.alignment = align if align is not None else WD_ALIGN_PARAGRAPH.JUSTIFY
    r = p.add_run(text)
    r.font.name = "Times New Roman"
    r._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    r.font.size = Pt(size)
    r.bold = bold
    r.italic = italic


def heading(doc: Document, text: str, level: int = 1) -> None:
    p = doc.add_heading(text, level=level)
    p.paragraph_format.first_line_indent = Cm(0)
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    for run in p.runs:
        run.font.name = "Times New Roman"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        run.font.size = Pt(14)
        run.font.bold = True
        run.font.color.rgb = RGBColor(0, 0, 0)


def page_break(doc: Document) -> None:
    doc.add_paragraph().add_run().add_break(WD_BREAK.PAGE)


def remove_table_borders(table) -> None:
    for row in table.rows:
        for cell in row.cells:
            borders = OxmlElement("w:tcBorders")
            for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
                element = OxmlElement(f"w:{edge}")
                element.set(qn("w:val"), "nil")
                borders.append(element)
            cell._tc.get_or_add_tcPr().append(borders)


def add_title_page(doc: Document) -> None:
    top_lines = [
        "Министерство науки и высшего образования Российской Федерации",
        "Муромский институт (филиал)",
        "федерального государственного бюджетного образовательного учреждения высшего образования",
        "«Владимирский государственный университет",
        "имени Александра Григорьевича и Николая Григорьевича Столетовых»",
        "(МИ ВлГУ)",
    ]
    for index, line in enumerate(top_lines):
        para(doc, line, align=WD_ALIGN_PARAGRAPH.CENTER, bold=index in {1, 3, 4}, size=13)
    doc.add_paragraph()
    para(doc, "Факультет ____________ ИТР ____________", align=WD_ALIGN_PARAGRAPH.CENTER, size=15)
    para(doc, "Кафедра   ____________ ПИН ____________", align=WD_ALIGN_PARAGRAPH.CENTER, size=15)
    for _ in range(2):
        doc.add_paragraph()
    para(doc, "КУРСОВАЯ РАБОТА", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=22)
    doc.add_paragraph()
    para(
        doc,
        "по дисциплине «Разработка кроссплатформенных приложений»",
        align=WD_ALIGN_PARAGRAPH.CENTER,
        size=15,
    )
    para(
        doc,
        "на тему: «Разработка АРМ администратора гостиницы на JavaFX с использованием PostgreSQL»",
        align=WD_ALIGN_PARAGRAPH.CENTER,
        size=15,
    )
    for _ in range(2):
        doc.add_paragraph()

    table = doc.add_table(rows=1, cols=2)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.allow_autofit = False
    left, right = table.rows[0].cells
    for cell in (left, right):
        cell.text = ""
    left_lines = [
        "Работа допущена к защите",
        "",
        "____________________________",
        "                 (оценка)",
        "",
        "Члены комиссии",
        "",
        "____________________________",
        "(подпись)                         (дата)",
        "",
        "____________________________",
        "(подпись)                         (дата)",
    ]
    right_lines = [
        "Руководитель",
        "",
        "Доц. каф. ПИН __________________",
        "       (уч. степень, звание)",
        "Кульков Я. Ю. __________________",
        "",
        "_______________________________",
        "(подпись)                         (дата)",
        "Студент ______ ПИн-123 ______",
        "              (группа)",
        "Арзимуротов А. М. ______________",
        "",
        "_______________________________",
        "(подпись)                         (дата)",
    ]
    for cell, lines in ((left, left_lines), (right, right_lines)):
        for text in lines:
            p = cell.add_paragraph(text)
            p.paragraph_format.first_line_indent = Cm(0)
            p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
            p.paragraph_format.space_after = Pt(0)
            for run in p.runs:
                run.font.name = "Times New Roman"
                run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
                run.font.size = Pt(
                    9
                    if text.strip().startswith("(")
                    or "степень" in text
                    or "группа" in text
                    or "оценка" in text
                    else 13
                )
    remove_table_borders(table)
    doc.add_paragraph()
    para(doc, "Муром 2026", align=WD_ALIGN_PARAGRAPH.CENTER, size=15)


def add_toc(doc: Document, pages: dict[str, int]) -> None:
    heading(doc, "Содержание", 1)
    for title in TOC_ENTRIES:
        p = doc.add_paragraph()
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
        p.paragraph_format.space_after = Pt(0)
        p.paragraph_format.tab_stops.add_tab_stop(
            Cm(17), WD_TAB_ALIGNMENT.RIGHT, WD_TAB_LEADER.DOTS
        )
        r = p.add_run(title)
        r.font.name = "Times New Roman"
        r._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        r.font.size = Pt(14)
        p.add_run("\t")
        r2 = p.add_run(str(pages.get(title, DEFAULT_TOC_PAGES[title])))
        r2.font.name = "Times New Roman"
        r2.font.size = Pt(14)


def add_table(doc: Document, caption: str, headers: list[str], rows: list[list[str]], widths=None) -> None:
    base.add_table(doc, caption, headers, rows, widths)


def add_figure(doc: Document, caption: str, path: Path, width_cm: float = 15.7) -> None:
    base.add_figure(doc, caption, path, width_cm)


def paragraphs_for(title: str, focus: str, implementation: str, result: str) -> list[str]:
    return [
        f"{title} рассматривается как самостоятельная часть разработки приложения «АРМ администратора гостиницы». В данном пункте важно показать не только наличие функции в программе, но и ее место в общей логике предметной области, где администратор постоянно переходит от данных гостя к номеру, бронированию, проживанию, услугам и итоговому счету.",
        f"Практический смысл данного этапа состоит в том, чтобы {focus}. Если эта задача не будет решена на этапе проектирования, дальнейшая реализация станет менее устойчивой: интерфейс начнет дублировать бизнес-логику, SQL-запросы окажутся разбросаны по контроллерам, а пользовательские операции будет сложнее проверять.",
        f"В разработанном проекте используется следующее решение: {implementation}. Оно согласуется с выбранной технологической основой Java 17, JavaFX 17, Maven, JDBC и PostgreSQL, а также с требованием сохранить приложение кроссплатформенным и удобным для запуска в учебной среде.",
        "Для администратора гостиницы это выражается в более понятном рабочем процессе. Пользователь не должен помнить внутреннюю структуру базы данных или последовательность SQL-команд. Он работает с формами, таблицами, фильтрами и кнопками, а приложение преобразует эти действия в корректные операции с данными.",
        "Для разработчика это решение дает понятную структуру сопровождения. При изменении внешнего вида достаточно редактировать FXML и CSS, при изменении бизнес-правил — сервисный слой, при изменении запросов — DAO-классы или SQL-скрипт. Такое разделение уменьшает риск случайно нарушить соседний функциональный блок.",
        f"Результатом является {result}. Данный результат можно проверить в исходном проекте по файлам pom.xml, schema.sql, README.md, FXML-описаниям экранов, Java-пакетам controller, service, dao, model и util, а также по тестам в каталоге src/test/java.",
        "Отдельное значение имеет переносимость проекта. Работа ранее выполнялась в другой операционной системе, а затем была перенесена на Windows. Поэтому в отчете зафиксированы Maven-запуск, параметры подключения к PostgreSQL и полный SQL-скрипт, позволяющий восстановить базу данных без ручного создания таблиц.",
    ]


def add_section(
    doc: Document,
    title: str,
    focus: str,
    implementation: str,
    result: str,
    *,
    extra: list[str] | None = None,
    level: int = 2,
    page_after: bool = True,
) -> None:
    heading(doc, title, level)
    for text in paragraphs_for(title, focus, implementation, result):
        para(doc, text)
    for text in extra or []:
        para(doc, text)
    if page_after:
        page_break(doc)


def add_annotation_ru(doc: Document) -> None:
    heading(doc, "Аннотация", 1)
    for text in [
        "В курсовой работе выполнена разработка настольного кроссплатформенного приложения «АРМ администратора гостиницы». Программный продукт предназначен для автоматизации основных операций администратора: управления номерным фондом, ведения базы гостей, оформления бронирований, заселения, учета дополнительных услуг, расчета счета и оформления выезда.",
        "Приложение реализовано на языке Java с использованием JavaFX 17, FXML, CSS и Maven. Для хранения данных применяется PostgreSQL, взаимодействие с базой данных организовано через JDBC, DAO-классы и сервисный слой. В проекте предусмотрены таблицы для гостей, номеров, бронирований, проживаний, услуг, оказанных услуг, журнала аудита и профиля администратора.",
        "В пояснительной записке приведены анализ технического задания, проектирование алгоритмов и базы данных, руководство программиста, руководство пользователя и описание тестирования. Особое внимание уделено проверке доступности номеров по датам, расчету стоимости проживания, настройке Maven-проекта, локализации интерфейса и безопасному изменению профиля администратора.",
        "Ключевые слова: Java, JavaFX, Maven, PostgreSQL, JDBC, FXML, АРМ администратора, гостиница, бронирование, заселение, счет, локализация, профиль администратора.",
    ]:
        para(doc, text, bold=text.startswith("Ключевые"))


def add_annotation_en(doc: Document) -> None:
    heading(doc, "Annotation", 1)
    for text in [
        "This course project describes the development of a desktop cross-platform application for a hotel administrator workplace. The software automates the main front-desk operations: room management, guest registration, booking, check-in, additional service accounting, invoice calculation and check-out processing.",
        "The application is implemented in Java using JavaFX 17, FXML, CSS and Maven. PostgreSQL is used as the database management system, while JDBC, DAO classes and a service layer provide data access and business logic. The database contains tables for guests, rooms, bookings, stays, services, provided services, audit records and administrator profiles.",
        "The explanatory note includes requirements analysis, algorithm and database design, programmer documentation, user documentation and testing. Special attention is paid to room availability checking, stay cost calculation, Maven configuration, interface localization and secure administrator profile management.",
        "Keywords: Java, JavaFX, Maven, PostgreSQL, JDBC, FXML, hotel administrator workplace, booking, check-in, invoice, localization, administrator profile.",
    ]:
        para(doc, text, bold=text.startswith("Keywords"))


def add_front_matter(doc: Document) -> None:
    base.configure_section(doc.sections[0], border=True)
    add_title_page(doc)
    annotation_section = doc.add_section(WD_SECTION_START.NEW_PAGE)
    base.configure_section(annotation_section, border=False)
    annotation_section.header.is_linked_to_previous = False
    annotation_section.footer.is_linked_to_previous = False
    add_annotation_ru(doc)
    page_break(doc)
    add_annotation_en(doc)
    main = doc.add_section(WD_SECTION_START.NEW_PAGE)
    base.configure_section(main, border=True, main=True)
    main.header.is_linked_to_previous = False
    main.footer.is_linked_to_previous = False
    base.add_footer_stamp(main)


def add_intro(doc: Document) -> None:
    heading(doc, "Введение", 1)
    for text in [
        "Гостиничная деятельность связана с постоянной обработкой сведений о номерах, гостях, бронированиях, фактическом проживании, дополнительных услугах и финансовых расчетах. Даже в небольшой гостинице администратор ежедневно выполняет повторяющиеся операции, требующие точности и быстрого доступа к актуальной информации.",
        "При ручном ведении журналов и электронных таблиц возрастает риск двойного бронирования, неверного статуса номера, ошибочного расчета стоимости и потери истории операций. Автоматизированное рабочее место позволяет связать основные процессы в единой программе и сократить зависимость от ручной обработки данных.",
        "Тема курсовой работы посвящена разработке приложения «АРМ администратора гостиницы». Приложение должно обеспечивать управление номерным фондом, регистрацию гостей, оформление бронирований, заселение, учет дополнительных услуг, оформление выезда, печать документов и управление профилем администратора.",
        "Целью курсовой работы является разработка кроссплатформенного JavaFX-приложения с использованием PostgreSQL в качестве реляционной базы данных. Для достижения цели необходимо выполнить анализ предметной области, спроектировать базу данных, реализовать слоистую архитектуру, разработать пользовательский интерфейс и выполнить тестирование основных сценариев.",
        "В качестве технологической основы выбраны Java 17, JavaFX 17, FXML, CSS, Maven, JDBC и PostgreSQL. Такой набор технологий соответствует дисциплине «Разработка кроссплатформенных приложений» и позволяет запустить проект как из IntelliJ IDEA, так и из терминала командой mvn javafx:run.",
        "Объектом исследования является деятельность администратора гостиницы. Предметом исследования является программная реализация процессов бронирования, заселения, учета услуг и расчета стоимости проживания в настольном приложении.",
    ]:
        para(doc, text)
    add_table(
        doc,
        "Таблица 1 - Задачи курсовой работы",
        ["Задача", "Содержание"],
        [
            ["Анализ предметной области", "Определить пользователей, сущности, процессы и ограничения гостиничного учета."],
            ["Проектирование данных", "Построить логическую и физическую модели PostgreSQL с ключами и связями."],
            ["Разработка приложения", "Реализовать Maven-проект на JavaFX с FXML-экранами, DAO и сервисами."],
            ["Документация", "Подготовить руководство программиста и пользователя."],
            ["Тестирование", "Проверить сценарии авторизации, бронирования, заселения, счета и выезда."],
        ],
        [5.0, 11.0],
    )
    page_break(doc)
    add_section(
        doc,
        "Цель, задачи и структура пояснительной записки",
        "связать цель курсовой работы с конкретными разделами отчета и проектными результатами",
        "пояснительная записка построена по логике анализа, разработки алгоритмов, руководств и тестирования",
        "структура отчета, соответствующая заданному плану и демонстрирующая полный цикл разработки",
    )


def add_main_content(doc: Document, images: dict[str, Path]) -> None:
    heading(doc, "1 Анализ технического задания", 1)
    para(doc, "Анализ технического задания определяет границы приложения, состав пользователей, основные сущности и бизнес-процессы гостиничного учета.")
    page_break(doc)
    add_section(
        doc,
        "1.1 Общая характеристика предметной области",
        "описать деятельность администратора гостиницы и определить, какие операции должны быть автоматизированы",
        "система рассматривается как локальный АРМ, работающий с базой hotel_arm и поддерживающий полный цикл от брони до счета",
        "формализованное описание предметной области и границ автоматизации",
        extra=[
            "В рамках проекта не реализуются внешний сайт бронирования, онлайн-оплата и интеграция с агрегаторами. Это осознанное ограничение: курсовая работа сосредоточена на настольном рабочем месте администратора и локальной базе данных.",
            "Основными объектами учета являются гость, номер, бронирование, проживание, услуга, оказанная услуга, журнал аудита и профиль администратора. Эти объекты затем переходят в логическую и физическую модели данных.",
        ],
    )
    add_table(
        doc,
        "Таблица 2 - Основные объекты предметной области",
        ["Объект", "Назначение", "Пример данных"],
        [
            ["Гость", "Персональные данные клиента", "ФИО, паспорт, телефон"],
            ["Номер", "Единица номерного фонда", "101, одноместный, 1200.00, свободен"],
            ["Бронирование", "Предварительное закрепление номера", "Дата заезда, дата выезда, статус"],
            ["Проживание", "Фактическое пребывание гостя", "Время заезда, выезда, сумма"],
            ["Услуга", "Дополнительная платная услуга", "Завтрак, трансфер, прачечная"],
        ],
        [3.3, 6.3, 6.2],
    )
    page_break(doc)
    add_section(
        doc,
        "1.2 Стейкхолдеры",
        "выделить заинтересованные стороны и определить их ожидания от программного продукта",
        "основной пользователь системы — администратор, а интересы гостя, руководства и разработчика учитываются через требования к удобству, прозрачности и сопровождаемости",
        "таблица стейкхолдеров и набор приоритетов проектирования",
        extra=[
            "Главный пользователь работает с системой ежедневно, поэтому интерфейс должен быть понятным без длительного обучения. Для руководства важна история операций и корректность статусов, а для разработчика — структура проекта, которую можно сопровождать и расширять.",
            "В учебной версии приложения не вводится сложная система ролей, но наличие профиля администратора создает основу для дальнейшего развития механизма учетных записей.",
        ],
        page_after=False,
    )
    add_table(
        doc,
        "Таблица 3 - Стейкхолдеры и их интересы",
        ["Стейкхолдер", "Интерес", "Как учитывается в проекте"],
        [
            ["Администратор", "Быстрое оформление операций", "Единая навигация по разделам гостиничного учета"],
            ["Гость", "Корректная регистрация и понятный счет", "Печать карточки гостя и расчет итоговой суммы"],
            ["Руководство", "Контроль загрузки и истории", "Статусы номеров, история броней и выездов"],
            ["Разработчик", "Сопровождение и расширение", "Слоистая архитектура, Maven, тесты и SQL-скрипт"],
        ],
        [3.1, 5.9, 7.0],
    )
    page_break(doc)
    add_section(
        doc,
        "1.3 Ключевые сущности и бизнес-процессы предметной области",
        "описать основные сущности и пользовательские процессы от авторизации до оформления выезда",
        "сущности перенесены в таблицы PostgreSQL, а процессы реализуются сервисами BronService, TurarService, HisobService и AdminProfileService",
        "основа для проектирования алгоритмов, базы данных и тестовых сценариев",
        extra=[
            "Бронирование начинается с выбора гостя, дат и типа номера. Система исключает номера, которые уже заняты активным бронированием или фактическим проживанием. Это предотвращает двойное резервирование.",
            "Заселение переводит предварительную бронь в фактическое проживание. Оформление выезда закрывает проживание, рассчитывает итоговую сумму и возвращает номер в свободный статус.",
        ],
        page_after=False,
    )
    add_table(
        doc,
        "Таблица 4 - Бизнес-процессы приложения",
        ["Процесс", "Входные данные", "Результат"],
        [
            ["Авторизация", "Логин и пароль", "Переход в главное окно"],
            ["Поиск номера", "Даты, тип номера", "Список свободных номеров"],
            ["Бронирование", "Гость, номер, период", "Активная бронь"],
            ["Заселение", "Активная бронь", "Запись проживания"],
            ["Учет услуг", "Проживание, услуга, количество", "Строка услуги в счете"],
            ["Выезд", "Активное проживание", "Итоговый счет и освобождение номера"],
        ],
        [4.0, 5.8, 6.2],
    )
    page_break(doc)

    heading(doc, "2 Разработка алгоритмов", 1)
    para(doc, "Разработка алгоритмов включает архитектуру приложения, проектирование базы данных, функции PostgreSQL, алгоритмы авторизации, аудита и структуру пользовательского интерфейса.")
    page_break(doc)
    add_section(
        doc,
        "2.1 Архитектура приложения",
        "распределить ответственность между интерфейсом, контроллерами, сервисами, DAO, моделями и утилитами",
        "проект разделен на пакеты controller, service, dao, model и util, а запуск выполняется через IshgaTushiruvchi",
        "слоистая архитектура, пригодная для сопровождения и тестирования",
        page_after=False,
    )
    add_figure(doc, "Рисунок 1 - Архитектура приложения", images["architecture"], 15.5)
    page_break(doc)
    add_table(
        doc,
        "Таблица 5 - Слои архитектуры",
        ["Слой", "Примеры", "Ответственность"],
        [
            ["Интерфейс", "FXML, CSS", "Структура экранов и визуальное оформление"],
            ["Контроллеры", "KirishController, BoshController", "Обработка действий пользователя"],
            ["Сервисы", "BronService, TurarService, HisobService", "Бизнес-операции"],
            ["DAO", "XonaDao, MehmonDao, BandQilishDao", "SQL-запросы и маппинг данных"],
            ["Модели", "Mehmon, Xona, Turar", "Передача предметных данных"],
            ["Утилиты", "MaBaseUlanish, ParolHasher, ChopEtish", "Подключение, безопасность, печать"],
        ],
        [3.0, 5.5, 7.5],
    )
    page_break(doc)
    add_section(
        doc,
        "2.2 Проектирование базы данных",
        "перевести сущности гостиничной предметной области в таблицы, поля, ключи и ограничения",
        "schema.sql создает таблицы mehmonlar, xonalar, band_qilishlar, turarlar, xizmatlar, korsatilgan_xizmatlar, audit_jurnal и admin_profillar",
        "физическая модель PostgreSQL с внешними ключами, ограничениями и demo-данными",
        page_after=False,
    )
    add_figure(doc, "Рисунок 2 - Физическая модель базы данных PostgreSQL", images["physical"], 15.7)
    page_break(doc)
    add_table(
        doc,
        "Таблица 6 - Таблицы базы данных",
        ["Таблица", "Назначение", "Ключевые поля"],
        [
            ["mehmonlar", "Гости", "id_guest, fio, passport_data, phone_number"],
            ["xonalar", "Номера", "id_room, room_number, type, price_per_day, status"],
            ["band_qilishlar", "Бронирования", "id_booking, id_guest, id_room, dates, status"],
            ["turarlar", "Проживания", "id_stay, id_guest, id_room, check_in_date, total_cost"],
            ["xizmatlar", "Каталог услуг", "id_service, service_name, price"],
            ["korsatilgan_xizmatlar", "Оказанные услуги", "id_provided_service, id_stay, id_service, quantity"],
            ["audit_jurnal", "Аудит", "id_audit, jadval_nomi, amal, foydalanuvchi, vaqt"],
            ["admin_profillar", "Профиль администратора", "id_admin, login, password_hash, display_name"],
        ],
        [4.0, 5.4, 7.2],
    )
    page_break(doc)
    add_section(
        doc,
        "2.3 Хранимые процедуры и функции БД",
        "описать операции, которые целесообразно выполнять на стороне PostgreSQL",
        "функция bosh_xona_topish ищет свободные номера, а chiqish_rasmiylashtirish закрывает проживание и рассчитывает сумму",
        "централизованные алгоритмы поиска свободной комнаты и оформления выезда",
        page_after=False,
    )
    add_table(
        doc,
        "Таблица 7 - Функции PostgreSQL",
        ["Функция", "Параметры", "Назначение"],
        [
            ["bosh_xona_topish", "p_start, p_end, p_type", "Возвращает свободные номера выбранного типа на заданный период"],
            ["chiqish_rasmiylashtirish", "p_id_stay", "Рассчитывает сумму, закрывает проживание и освобождает номер"],
        ],
        [4.5, 4.5, 7.0],
    )
    page_break(doc)
    add_section(
        doc,
        "2.4 Алгоритмы аутентификации, аудита и логирования",
        "обеспечить вход администратора, изменение профиля и подготовку журнала операций",
        "учетная запись хранится в admin_profillar, пароль проверяется через ParolHasher, а audit_jurnal предназначен для фиксации операций",
        "базовый механизм безопасности и контроля действий пользователя",
    )
    add_section(
        doc,
        "2.5 Структура пользовательского интерфейса",
        "спроектировать понятную навигацию и разделить сложные формы на читаемые панели",
        "главное окно bosh.fxml содержит боковую навигацию, а каждый раздел описан отдельным FXML-файлом и контроллером",
        "dashboard-интерфейс с разделами «Номера», «Гости», «Бронирование», «Заселение», «Услуги», «Выезд и счет», «Профиль»",
        page_after=False,
    )
    add_figure(doc, "Рисунок 3 - Схема пользовательского процесса", images["process"], 15.5)
    page_break(doc)

    heading(doc, "3 Руководство программиста", 1)
    para(doc, "Руководство программиста описывает структуру Maven-проекта, реализацию интерфейса, механизм работы с PostgreSQL, конфигурацию и документирование кода.")
    page_break(doc)
    add_section(
        doc,
        "3.1 Структура программного проекта",
        "показать каталоговую структуру проекта и назначение основных пакетов",
        "исходные классы размещены в src/main/java, ресурсы FXML/CSS/i18n в src/main/resources, тесты в src/test/java",
        "стандартная Maven-структура, понятная для IntelliJ IDEA и терминального запуска",
        page_after=False,
    )
    add_table(
        doc,
        "Таблица 8 - Структура Maven-проекта",
        ["Путь", "Назначение"],
        [
            ["src/main/java/uz/hotel/arm/controller", "Контроллеры JavaFX-экранов"],
            ["src/main/java/uz/hotel/arm/dao", "JDBC-доступ к данным"],
            ["src/main/java/uz/hotel/arm/model", "Модели предметной области"],
            ["src/main/java/uz/hotel/arm/service", "Бизнес-логика"],
            ["src/main/java/uz/hotel/arm/util", "Утилиты подключения, печати, локализации и паролей"],
            ["src/main/resources/fxml", "FXML-описания экранов"],
            ["src/main/resources/i18n", "Локализация RU/UZ"],
            ["src/test/java", "JUnit-тесты"],
        ],
        [7.0, 9.0],
    )
    page_break(doc)
    add_section(
        doc,
        "3.2 Реализация пользовательского интерфейса",
        "описать, как FXML-экраны связаны с JavaFX-контроллерами и стилями CSS",
        "каждый экран имеет отдельный FXML и контроллер, а общее оформление задано в stil.css",
        "поддерживаемый интерфейс, где внешний вид отделен от логики обработки событий",
        page_after=False,
    )
    add_table(
        doc,
        "Таблица 9 - Экраны и контроллеры",
        ["Экран", "FXML", "Контроллер"],
        [
            ["Авторизация", "kirish.fxml", "KirishController"],
            ["Главное окно", "bosh.fxml", "BoshController"],
            ["Номера", "xonalar.fxml", "XonalarController"],
            ["Гости", "mehmonlar.fxml", "MehmonlarController"],
            ["Бронирование", "band_qilish.fxml", "BandQilishController"],
            ["Заселение", "turar.fxml", "TurarController"],
            ["Услуги", "xizmatlar.fxml", "XizmatlarController"],
            ["Выезд и счет", "hisob.fxml", "HisobController"],
            ["Профиль", "profil.fxml", "ProfilController"],
        ],
        [4.3, 5.7, 5.7],
    )
    page_break(doc)
    add_section(
        doc,
        "3.3 Механизм работы с базой данных",
        "описать подключение через JDBC, DAO-классы и сервисы",
        "MaBaseUlanish создает соединение, DAO выполняют SQL-запросы, сервисы координируют несколько DAO в рамках бизнес-операции",
        "понятный механизм обмена данными между интерфейсом и PostgreSQL",
    )
    add_section(
        doc,
        "3.4 Конфигурация системы",
        "зафиксировать версии, зависимости, параметры подключения и команды запуска",
        "pom.xml содержит JavaFX, PostgreSQL JDBC, JUnit, maven-compiler-plugin, javafx-maven-plugin и maven-surefire-plugin",
        "воспроизводимая сборка и запуск командой mvn javafx:run",
        page_after=False,
    )
    add_table(
        doc,
        "Таблица 10 - Параметры конфигурации",
        ["Параметр", "Значение"],
        [
            ["Java", "17"],
            ["JavaFX", "17.0.11"],
            ["Maven goal", "mvn javafx:run"],
            ["Main class", "uz.hotel.arm.IshgaTushiruvchi"],
            ["Database URL", "jdbc:postgresql://localhost:5432/hotel_arm"],
            ["Database user", "hotel_admin"],
            ["Demo password", "hotel2026"],
        ],
        [5.5, 10.5],
    )
    page_break(doc)
    add_section(
        doc,
        "3.5 Документирование программного кода",
        "показать материалы, которые помогают сопровождать и проверять проект",
        "README.md описывает запуск, schema.sql восстанавливает базу, структура пакетов показывает слои приложения",
        "комплект документации, достаточный для переноса проекта и демонстрации на защите",
        page_after=False,
    )
    add_figure(doc, "Рисунок 4 - Диаграмма Java-классов модели", images["classes"], 15.6)
    page_break(doc)

    heading(doc, "4 Руководство пользователя", 1)
    para(doc, "Руководство пользователя предназначено для администратора гостиницы и описывает назначение программы, запуск, авторизацию, интерфейс и основные операции.")
    page_break(doc)
    add_section(
        doc,
        "4.1 Назначение и основные функции программы",
        "объяснить пользователю, какие задачи решает приложение",
        "функции сгруппированы по разделам номерного фонда, гостей, бронирования, заселения, услуг, счета и профиля",
        "понятное описание возможностей программы для администратора",
        page_after=False,
    )
    add_table(
        doc,
        "Таблица 11 - Основные функции программы",
        ["Раздел", "Действие пользователя"],
        [
            ["Номера", "Просмотр статусов и фильтрация номерного фонда"],
            ["Гости", "Добавление, изменение, удаление и поиск гостей"],
            ["Бронирование", "Поиск свободных номеров и оформление брони"],
            ["Заселение", "Оформление фактического проживания"],
            ["Услуги", "Учет каталога услуг и добавление услуги к проживанию"],
            ["Выезд и счет", "Формирование счета, печать и закрытие проживания"],
            ["Профиль", "Изменение логина, имени, пароля и фотографии"],
        ],
        [5.0, 11.0],
    )
    page_break(doc)
    add_section(
        doc,
        "4.2 Запуск приложения и авторизация",
        "описать подготовку базы, запуск через Maven и вход в систему",
        "пользователь создает базу hotel_arm, выполняет schema.sql и запускает mvn javafx:run",
        "пошаговая инструкция первого запуска и входа hotel_admin / hotel2026",
        page_after=False,
    )
    add_table(
        doc,
        "Таблица 12 - Команды запуска",
        ["Действие", "Команда или значение"],
        [
            ["Компиляция", "mvn clean compile"],
            ["Запуск", "mvn javafx:run"],
            ["Тесты", "mvn test"],
            ["Логин", "hotel_admin"],
            ["Пароль", "hotel2026"],
            ["База данных", "hotel_arm"],
        ],
        [5.5, 10.5],
    )
    page_break(doc)
    add_section(
        doc,
        "4.3 Структура пользовательского интерфейса",
        "объяснить расположение навигации, рабочих областей, таблиц и форм",
        "главное окно содержит sidebar, topbar и центральный контент, а каждый раздел открывается внутри рабочей области",
        "пользователь понимает, где выполнять нужную операцию и где искать историю",
        page_after=False,
    )
    add_figure(doc, "Рисунок 5 - Логическая модель данных и пользовательских связей", images["logical"], 15.6)
    page_break(doc)
    add_section(
        doc,
        "4.4 Выполнение основных операций",
        "описать последовательность действий при бронировании, заселении, добавлении услуг, выезде и изменении профиля",
        "каждая операция запускается из отдельного раздела интерфейса и вызывает соответствующий сервис",
        "практическая инструкция для демонстрации полного пользовательского сценария",
        page_after=False,
    )
    add_table(
        doc,
        "Таблица 13 - Последовательность операций администратора",
        ["Операция", "Действия", "Результат"],
        [
            ["Создание брони", "Заполнить гостя, даты, тип, найти номер и сохранить", "Активная бронь"],
            ["Заселение", "Выбрать активную бронь и подтвердить", "Проживание и статус занят"],
            ["Добавление услуги", "Выбрать проживание, услугу и количество", "Строка услуги в счете"],
            ["Оформление выезда", "Сформировать счет и подтвердить", "Итоговая сумма и свободный номер"],
            ["Изменение профиля", "Изменить логин, имя, пароль или фото", "Обновленный профиль"],
        ],
        [4.0, 7.0, 5.2],
    )
    page_break(doc)

    heading(doc, "5 Тестирование программного продукта", 1)
    para(doc, "Тестирование подтверждает корректность сервисной логики и пользовательских сценариев. В проекте используются JUnit-тесты и ручные чек-листы проверки интерфейса.")
    page_break(doc)
    add_section(
        doc,
        "5.1. Функциональное тестирование пользовательского интерфейса",
        "проверить вход, навигацию, бронирование, заселение, услуги, счет и профиль администратора",
        "после запуска приложения пользователь проходит полный сценарий от авторизации до оформления выезда",
        "подтверждение работоспособности основного пользовательского пути",
        page_after=False,
    )
    add_table(
        doc,
        "Таблица 14 - Реализованные unit-тесты",
        ["Тестовый класс", "Проверяемая логика", "Ожидаемый результат"],
        [
            ["BronServiceTest", "Создание брони и пересечение дат", "Бронь создается только для доступного номера"],
            ["TurarServiceTest", "Заселение и выезд", "Создается проживание и возвращается расчет"],
            ["HisobServiceTest", "Формирование счета", "Строки проживания и услуг объединяются корректно"],
            ["ParolHasherTest", "Хэширование пароля", "Верный пароль принимается, неверный отклоняется"],
        ],
        [4.0, 6.0, 6.0],
    )
    page_break(doc)
    add_section(
        doc,
        "5.2. Чек-листы функционального тестирования приложения",
        "подготовить повторяемый список проверок перед защитой курсовой работы",
        "проверки сгруппированы по окружению, запуску, интерфейсу, данным и расчетам",
        "практический инструмент контроля готовности проекта",
        page_after=False,
    )
    add_table(
        doc,
        "Таблица 15 - Чек-лист перед демонстрацией",
        ["Проверка", "Ожидаемый результат", "Статус"],
        [
            ["schema.sql выполнен", "Созданы таблицы, функции, demo-данные и права", ""],
            ["mvn clean compile", "Сборка без ошибок", ""],
            ["mvn javafx:run", "Открывается окно авторизации", ""],
            ["Вход hotel_admin / hotel2026", "Открывается главное окно", ""],
            ["Поиск свободного номера", "Показаны доступные номера", ""],
            ["Создание бронирования", "Бронь появляется в активных", ""],
            ["Заселение по брони", "Номер становится занятым", ""],
            ["Добавление услуги", "Услуга появляется в счете", ""],
            ["Оформление выезда", "Номер освобождается, сумма рассчитана", ""],
        ],
        [4.8, 7.8, 3.4],
    )
    page_break(doc)
    add_table(
        doc,
        "Таблица 16 - Проверка ошибочных ситуаций",
        ["Ситуация", "Ожидаемая реакция"],
        [
            ["Неверный логин или пароль", "Показывается сообщение об ошибке входа"],
            ["Дата выезда меньше даты заезда", "Бронирование не создается"],
            ["Номер занят на выбранный период", "Номер не попадает в список свободных"],
            ["Пустые обязательные поля", "Система просит заполнить данные"],
            ["Нет подключения к PostgreSQL", "Показывается сообщение о проблеме базы данных"],
            ["Неверное количество услуги", "Операция отклоняется"],
        ],
        [6.5, 9.5],
    )
    page_break(doc)
    add_section(
        doc,
        "Выводы по результатам тестирования",
        "обобщить результаты проверки сервисов и пользовательских сценариев",
        "unit-тесты покрывают бизнес-логику, а ручные проверки подтверждают корректную работу интерфейса",
        "вывод о работоспособности учебного программного продукта",
    )


def add_conclusion_and_refs(doc: Document) -> None:
    heading(doc, "Заключение", 1)
    for text in [
        "В результате выполнения курсовой работы разработано настольное кроссплатформенное приложение «АРМ администратора гостиницы». Приложение автоматизирует учет номеров, гостей, бронирований, проживаний, дополнительных услуг, счетов и профиля администратора.",
        "На этапе анализа технического задания были определены предметная область, стейкхолдеры, ключевые сущности и бизнес-процессы. На этапе разработки алгоритмов описаны архитектура приложения, база данных, функции PostgreSQL, авторизация, аудит и структура пользовательского интерфейса.",
        "Программная реализация выполнена на Java 17 с использованием JavaFX 17, FXML, CSS, Maven, JDBC и PostgreSQL. Проект имеет стандартную Maven-структуру, содержит SQL-скрипт для создания базы, demo-данные, локализацию RU/UZ и JUnit-тесты.",
        "Руководство пользователя описывает запуск, вход в систему и выполнение основных операций администратора. Тестирование подтверждает корректность ключевых сценариев: бронирования, заселения, добавления услуг, оформления выезда и проверки пароля.",
        "Перспективами развития являются добавление нескольких ролей пользователей, расширение аудита триггерами PostgreSQL, автоматизированные UI-тесты TestFX, аналитические отчеты, экспорт документов в PDF и резервное копирование базы данных.",
    ]:
        para(doc, text)
    page_break(doc)

    heading(doc, "Список используемой литературы", 1)
    refs = [
        "Минакова О. В. Технологии программирования: паттерны проектирования в реализации JavaFX приложений. Воронеж: ВГТУ, 2020.",
        "Блох Дж. Java. Эффективное программирование. Саратов: Профобразование, 2019.",
        "Вязовик Н. А. Программирование на Java. Москва: ИНТУИТ, 2021.",
        "Oracle. The Java Tutorials. URL: https://docs.oracle.com/javase/tutorial/.",
        "OpenJFX Documentation. URL: https://openjfx.io/.",
        "PostgreSQL Documentation. URL: https://www.postgresql.org/docs/.",
        "PostgreSQL JDBC Driver Documentation. URL: https://jdbc.postgresql.org/documentation/.",
        "Apache Maven Project. Maven Documentation. URL: https://maven.apache.org/guides/.",
        "JUnit 5 User Guide. URL: https://junit.org/junit5/docs/current/user-guide/.",
        "ГОСТ Р 2.105-2019. Единая система конструкторской документации. Общие требования к текстовым документам.",
        "ГОСТ 7.32-2017. Отчет о научно-исследовательской работе. Структура и правила оформления.",
        "Методические указания по выполнению курсовой работы по дисциплине «Разработка кроссплатформенных приложений». Муром, 2025.",
        "Требования к оформлению текстовой документации, разработанные на основе ГОСТ Р 2.105-2019.",
        "FXML Introduction. OpenJFX Documentation. URL: https://openjfx.io/javadoc/17/javafx.fxml/javafx/fxml/doc-files/introduction_to_fxml.html.",
        "Maven Surefire Plugin Documentation. URL: https://maven.apache.org/surefire/maven-surefire-plugin/.",
    ]
    for index, ref in enumerate(refs, 1):
        p = doc.add_paragraph()
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.left_indent = Cm(1.0)
        p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE
        p.paragraph_format.space_after = Pt(0)
        r = p.add_run(f"{index}. {ref}")
        r.font.name = "Times New Roman"
        r._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        r.font.size = Pt(14)
    page_break(doc)


def add_appendices(doc: Document, images: dict[str, Path]) -> None:
    heading(doc, "Приложение А", 1)
    para(doc, "(справочное)", align=WD_ALIGN_PARAGRAPH.CENTER)
    para(doc, "Диаграммы предметной области и архитектуры", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True)
    para(doc, "В приложении А приведены диаграммы, использованные при проектировании приложения.")
    add_figure(doc, "Рисунок А.1 - Диаграмма вариантов использования", images["use_case"], 15.5)
    page_break(doc)
    add_figure(doc, "Рисунок А.2 - Архитектура программного приложения", images["architecture"], 15.5)
    page_break(doc)
    add_figure(doc, "Рисунок А.3 - Логическая модель данных", images["logical"], 15.5)
    page_break(doc)
    add_figure(doc, "Рисунок А.4 - Физическая модель PostgreSQL", images["physical"], 15.7)
    page_break(doc)
    add_figure(doc, "Рисунок А.5 - Диаграмма классов модели", images["classes"], 15.6)
    page_break(doc)
    add_figure(doc, "Рисунок А.6 - Схема пользовательского процесса", images["process"], 15.5)
    page_break(doc)

    heading(doc, "Приложение Б", 1)
    para(doc, "(справочное)", align=WD_ALIGN_PARAGRAPH.CENTER)
    para(doc, "Материалы для демонстрации и защиты", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True)
    add_table(
        doc,
        "Таблица Б.1 - Файлы, которые следует показать на защите",
        ["Файл или каталог", "Что демонстрирует"],
        [
            ["pom.xml", "Maven-конфигурацию и зависимости"],
            ["schema.sql", "Структуру БД, demo-данные, функции, роль и права"],
            ["src/main/java/uz/hotel/arm/controller", "Связь FXML-интерфейса с действиями пользователя"],
            ["src/main/java/uz/hotel/arm/service", "Бизнес-логику бронирования, заселения, счета и профиля"],
            ["src/main/java/uz/hotel/arm/dao", "JDBC-доступ к PostgreSQL"],
            ["src/main/resources/fxml", "Описание экранов"],
            ["src/main/resources/i18n", "Локализацию RU/UZ"],
            ["src/test/java", "JUnit-тесты"],
        ],
        [6.0, 10.0],
    )
    page_break(doc)
    add_table(
        doc,
        "Таблица Б.2 - Быстрая демонстрация сценария",
        ["Шаг", "Действие", "Что сказать при защите"],
        [
            ["1", "Запустить mvn javafx:run", "Проект переведен на Maven"],
            ["2", "Войти hotel_admin / hotel2026", "Профиль администратора хранится в базе"],
            ["3", "Открыть Номера", "Номерной фонд загружается из PostgreSQL"],
            ["4", "Создать бронь", "Система проверяет свободные номера по датам"],
            ["5", "Выполнить заселение", "Бронь переходит в проживание"],
            ["6", "Добавить услугу", "Услуга связывается с активным проживанием"],
            ["7", "Оформить выезд", "Функция БД рассчитывает сумму"],
            ["8", "Открыть профиль", "Администратор может менять логин, имя, пароль и фото"],
        ],
        [2.0, 5.2, 8.8],
    )
    page_break(doc)
    add_section(
        doc,
        "Приложение Б. Пояснение к демонстрации",
        "подготовить короткий сценарий ответа на вопросы преподавателя",
        "демонстрация строится вокруг запуска Maven, schema.sql, бронирования, заселения, счета и профиля администратора",
        "готовый порядок защиты, который можно выполнить за несколько минут",
    )

    heading(doc, "Приложение В", 1)
    para(doc, "(обязательное)", align=WD_ALIGN_PARAGRAPH.CENTER)
    para(doc, "Сведения об исходном коде программного проекта", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True)
    para(doc, "Исходный код проекта в печатном виде в приложение не включается. Полный Maven-проект должен быть размещен в репозитории GitHub, после чего в данное приложение необходимо вставить ссылку на репозиторий.")
    para(doc, "Ссылка на GitHub-репозиторий: ________________________________________________", bold=True)
    para(doc, "В репозитории должны находиться pom.xml, каталог src, файл schema.sql, README.md, ресурсы FXML/CSS/i18n и тесты.")
    add_table(
        doc,
        "Таблица В.1 - Контроль публикации проекта",
        ["Пункт", "Проверка"],
        [
            ["1", "Репозиторий открыт или доступен преподавателю"],
            ["2", "В корне есть README.md с запуском через Maven"],
            ["3", "schema.sql загружен и соответствует версии приложения"],
            ["4", "В pom.xml указан mainClass uz.hotel.arm.IshgaTushiruvchi"],
            ["5", "В репозитории отсутствуют лишние временные файлы IDE и target"],
            ["6", "Приложение запускается командой mvn javafx:run"],
        ],
        [2.0, 14.0],
    )
    page_break(doc)
    add_section(
        doc,
        "Приложение В. Команды для финальной проверки",
        "зафиксировать команды, которые нужно выполнить перед загрузкой проекта",
        "mvn clean compile проверяет компиляцию, mvn test запускает тесты, mvn javafx:run открывает приложение",
        "краткая инструкция контроля проекта перед сдачей",
        page_after=False,
    )


def build_report() -> Path:
    images = base.generate_diagrams()
    pages = DEFAULT_TOC_PAGES.copy()
    if TOC_JSON.exists():
        pages.update(json.loads(TOC_JSON.read_text(encoding="utf-8")))
    doc = Document()
    apply_styles(doc)
    add_front_matter(doc)
    add_toc(doc, pages)
    page_break(doc)
    add_intro(doc)
    add_main_content(doc, images)
    add_conclusion_and_refs(doc)
    add_appendices(doc, images)
    doc.save(DOCX_PATH)
    return DOCX_PATH


if __name__ == "__main__":
    print(build_report())
