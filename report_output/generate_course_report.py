from __future__ import annotations

import math
import shutil
import zipfile
from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION_START
from docx.enum.table import WD_CELL_VERTICAL_ALIGNMENT, WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK, WD_LINE_SPACING, WD_TAB_ALIGNMENT, WD_TAB_LEADER
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor
from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parents[1]
OUT_DIR = ROOT / "report_output"
ASSET_DIR = OUT_DIR / "assets"
FINAL_DIR = OUT_DIR / "final_report"
DOCX_PATH = FINAL_DIR / "КР_Арзимуротов_АМ_АРМ_администратора_гостиницы.docx"

COMPACT_TEXT_BLOCKS = {
    "1.1.1 Номерной фонд и типы размещения",
    "1.1.2 Гости, регистрация и проживание",
    "1.2.1 Основные проблемы ручной обработки данных",
    "1.3.1 Границы системы",
    "1.4.1 Процесс бронирования номера",
    "1.4.2 Процесс заселения и выезда",
    "2.1.2 Нормализация и связи между сущностями",
    "2.2.1 Ограничения целостности",
    "2.2.3 Роли, права доступа и профиль администратора",
    "2.4.1 Навигация и локализация интерфейса",
    "3.6 Интернационализация и локализация",
    "3.7 Печать и экспорт документов",
    "5.1 Тестирование бронирования",
    "5.2 Тестирование заселения и выезда",
    "5.3 Тестирование счета",
    "5.4 Тестирование паролей администратора",
}


def ensure_dirs() -> None:
    OUT_DIR.mkdir(exist_ok=True)
    ASSET_DIR.mkdir(exist_ok=True)
    FINAL_DIR.mkdir(exist_ok=True)


def font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    candidates = [
        Path("C:/Windows/Fonts/timesbd.ttf" if bold else "C:/Windows/Fonts/times.ttf"),
        Path("C:/Windows/Fonts/arialbd.ttf" if bold else "C:/Windows/Fonts/arial.ttf"),
    ]
    for item in candidates:
        if item.exists():
            return ImageFont.truetype(str(item), size)
    return ImageFont.load_default()


def wrap_text(text: str, draw: ImageDraw.ImageDraw, fnt: ImageFont.FreeTypeFont, width: int) -> list[str]:
    words = text.split()
    lines: list[str] = []
    current = ""
    for word in words:
        candidate = word if not current else f"{current} {word}"
        if draw.textbbox((0, 0), candidate, font=fnt)[2] <= width:
            current = candidate
        else:
            if current:
                lines.append(current)
            current = word
    if current:
        lines.append(current)
    return lines


def draw_box(
    draw: ImageDraw.ImageDraw,
    xy: tuple[int, int, int, int],
    title: str,
    body: list[str] | None = None,
    fill: str = "#F8FAFC",
    outline: str = "#334155",
    title_fill: str = "#E2E8F0",
) -> None:
    x1, y1, x2, y2 = xy
    draw.rounded_rectangle(xy, radius=16, fill=fill, outline=outline, width=3)
    draw.rounded_rectangle((x1, y1, x2, y1 + 44), radius=16, fill=title_fill, outline=outline, width=3)
    draw.rectangle((x1, y1 + 22, x2, y1 + 44), fill=title_fill, outline=title_fill)
    title_font = font(22, True)
    body_font = font(19)
    tw = draw.textbbox((0, 0), title, font=title_font)[2]
    draw.text((x1 + (x2 - x1 - tw) / 2, y1 + 9), title, fill="#0F172A", font=title_font)
    if body:
        y = y1 + 58
        for line in body:
            for wrapped in wrap_text(line, draw, body_font, x2 - x1 - 28):
                draw.text((x1 + 14, y), wrapped, fill="#111827", font=body_font)
                y += 27


def arrow(draw: ImageDraw.ImageDraw, start: tuple[int, int], end: tuple[int, int], color: str = "#1F2937") -> None:
    draw.line((start, end), fill=color, width=4)
    angle = math.atan2(end[1] - start[1], end[0] - start[0])
    size = 14
    p1 = (end[0] - size * math.cos(angle - 0.45), end[1] - size * math.sin(angle - 0.45))
    p2 = (end[0] - size * math.cos(angle + 0.45), end[1] - size * math.sin(angle + 0.45))
    draw.polygon([end, p1, p2], fill=color)


def save_image(name: str, img: Image.Image) -> Path:
    path = ASSET_DIR / name
    img.save(path)
    return path


def generate_diagrams() -> dict[str, Path]:
    ensure_dirs()
    images: dict[str, Path] = {}

    # Use-case diagram.
    img = Image.new("RGB", (1800, 1200), "white")
    d = ImageDraw.Draw(img)
    title_font = font(34, True)
    d.text((520, 38), "Диаграмма вариантов использования", fill="#111827", font=title_font)
    d.line((210, 220, 210, 430), fill="#111827", width=5)
    d.ellipse((180, 160, 240, 220), outline="#111827", width=5)
    d.line((130, 280, 290, 280), fill="#111827", width=5)
    d.line((210, 430, 145, 540), fill="#111827", width=5)
    d.line((210, 430, 275, 540), fill="#111827", width=5)
    d.text((64, 565), "Администратор\nгостиницы", fill="#111827", font=font(26, True), align="center")
    use_cases = [
        ("Авторизоваться", 420, 145),
        ("Просмотреть номера", 850, 145),
        ("Найти свободный номер", 1230, 145),
        ("Зарегистрировать гостя", 420, 340),
        ("Забронировать номер", 850, 340),
        ("Выполнить заселение", 1230, 340),
        ("Управлять услугами", 420, 535),
        ("Добавить услугу к счету", 850, 535),
        ("Оформить выезд и счет", 1230, 535),
        ("Изменить профиль администратора", 625, 735),
        ("Переключить язык RU/UZ", 1065, 735),
    ]
    for _text, x, y in use_cases:
        d.line(((300, 280), (x, y + 46)), fill="#64748B", width=4)
    for text, x, y in use_cases:
        d.ellipse((x, y, x + 330, y + 92), fill="#F8FAFC", outline="#334155", width=3)
        tw = d.textbbox((0, 0), text, font=font(22, True))[2]
        d.text((x + (330 - tw) / 2, y + 31), text, fill="#111827", font=font(22, True))
    images["use_case"] = save_image("01_use_case_clean.png", img)

    # Architecture diagram.
    img = Image.new("RGB", (2000, 1150), "white")
    d = ImageDraw.Draw(img)
    d.text((650, 36), "Архитектура приложения", fill="#111827", font=title_font)
    layers = [
        ("Пользовательский интерфейс", ["FXML-экраны", "JavaFX controls", "CSS-оформление"], 140, 150, "#DBEAFE"),
        ("Контроллеры", ["Обработка событий", "Валидация ввода", "Навигация между окнами"], 560, 150, "#E0F2FE"),
        ("Сервисный слой", ["Бизнес-операции", "Сценарии бронирования", "Расчет счета"], 980, 150, "#DCFCE7"),
        ("DAO / JDBC", ["SQL-запросы", "Вызов функций БД", "Маппинг строк в модели"], 560, 500, "#FEF3C7"),
        ("PostgreSQL hotel_arm", ["Таблицы", "Ограничения", "Функции и права доступа"], 980, 500, "#FEE2E2"),
        ("Утилиты", ["Печать", "Локализация", "Хэширование пароля"], 140, 500, "#F3E8FF"),
    ]
    coords = {}
    for title, body, x, y, fill in layers:
        draw_box(d, (x, y, x + 340, y + 210), title, body, fill=fill)
        coords[title] = (x, y, x + 340, y + 210)
    arrow(d, (480, 255), (560, 255))
    arrow(d, (900, 255), (980, 255))
    arrow(d, (1150, 360), (750, 500))
    arrow(d, (900, 605), (980, 605))
    arrow(d, (310, 500), (560, 605))
    d.text((1410, 190), "Сборка и запуск", fill="#111827", font=font(28, True))
    draw_box(d, (1370, 250, 1810, 430), "Maven", ["pom.xml", "javafx:run", "JUnit 5"], fill="#F1F5F9")
    d.text((1410, 550), "Основной запуск", fill="#111827", font=font(28, True))
    draw_box(d, (1370, 610, 1810, 790), "IshgaTushiruvchi", ["Запускает HotelApp", "Загружает kirish.fxml"], fill="#F1F5F9")
    arrow(d, (1370, 700), (480, 255))
    images["architecture"] = save_image("02_architecture_clean.png", img)

    # Logical model.
    img = Image.new("RGB", (1900, 1300), "white")
    d = ImageDraw.Draw(img)
    d.text((575, 34), "Логическая модель данных", fill="#111827", font=title_font)
    boxes = {
        "Гость": (110, 160, 420, 360, ["ФИО", "Паспорт", "Телефон"]),
        "Номер": (110, 560, 420, 760, ["Номер комнаты", "Тип", "Цена", "Статус"]),
        "Бронирование": (650, 170, 1040, 390, ["Дата заезда", "Дата выезда", "Статус"]),
        "Проживание": (650, 560, 1040, 790, ["Время заезда", "Время выезда", "Итоговая сумма"]),
        "Услуга": (1220, 170, 1550, 360, ["Название", "Стоимость"]),
        "Оказанная услуга": (1220, 560, 1580, 760, ["Количество"]),
        "Профиль администратора": (310, 920, 760, 1140, ["Логин", "Хэш пароля", "Имя", "Фото"]),
        "Журнал аудита": (980, 920, 1380, 1140, ["Таблица", "Операция", "Пользователь", "Время"]),
    }
    for title, (x1, y1, x2, y2, body) in boxes.items():
        draw_box(d, (x1, y1, x2, y2), title, body)
    arrow(d, (420, 260), (650, 260))
    arrow(d, (420, 660), (650, 660))
    arrow(d, (420, 660), (650, 290))
    arrow(d, (1040, 675), (1220, 660))
    arrow(d, (1220, 260), (1400, 560))
    arrow(d, (760, 1030), (980, 1030), "#64748B")
    d.text((460, 238), "оформляет", fill="#111827", font=font(20))
    d.text((455, 635), "используется", fill="#111827", font=font(20))
    d.text((1060, 635), "включает", fill="#111827", font=font(20))
    d.text((800, 1000), "фиксируется", fill="#111827", font=font(20))
    images["logical"] = save_image("03_logical_model_clean.png", img)

    # Physical model.
    img = Image.new("RGB", (2000, 1400), "white")
    d = ImageDraw.Draw(img)
    d.text((590, 34), "Физическая модель PostgreSQL", fill="#111827", font=title_font)
    tables = {
        "mehmonlar": (80, 150, 500, 365, ["id_guest SERIAL PK", "fio VARCHAR(255)", "passport_data UNIQUE", "phone_number VARCHAR(20)"]),
        "xonalar": (80, 510, 500, 740, ["id_room SERIAL PK", "room_number INT UNIQUE", "type VARCHAR(50)", "price_per_day DECIMAL", "status VARCHAR(20)"]),
        "band_qilishlar": (700, 150, 1140, 405, ["id_booking SERIAL PK", "id_guest INT FK", "id_room INT FK", "start_date DATE", "end_date DATE", "status VARCHAR(20)"]),
        "turarlar": (700, 510, 1140, 770, ["id_stay SERIAL PK", "id_guest INT FK", "id_room INT FK", "check_in_date TIMESTAMP", "check_out_date TIMESTAMP", "total_cost DECIMAL"]),
        "xizmatlar": (1370, 150, 1770, 365, ["id_service SERIAL PK", "service_name VARCHAR(100)", "price DECIMAL(10,2)"]),
        "korsatilgan_xizmatlar": (1370, 510, 1910, 740, ["id_provided_service SERIAL PK", "id_stay INT FK", "id_service INT FK", "quantity INT CHECK"]),
        "admin_profillar": (230, 980, 760, 1210, ["id_admin SERIAL PK", "login UNIQUE", "password_hash", "display_name", "photo_path", "updated_at"]),
        "audit_jurnal": (1050, 980, 1510, 1210, ["id_audit SERIAL PK", "jadval_nomi", "amal", "foydalanuvchi", "vaqt", "tavsif"]),
    }
    for title, (x1, y1, x2, y2, body) in tables.items():
        draw_box(d, (x1, y1, x2, y2), title, body, fill="#F8FAFC")
    arrow(d, (500, 255), (700, 255))
    arrow(d, (500, 625), (700, 625))
    arrow(d, (500, 625), (700, 305))
    arrow(d, (1140, 635), (1370, 625))
    arrow(d, (1570, 365), (1570, 510))
    arrow(d, (760, 1095), (1050, 1095), "#64748B")
    images["physical"] = save_image("04_physical_model_clean.png", img)

    # Java classes.
    img = Image.new("RGB", (2100, 1400), "white")
    d = ImageDraw.Draw(img)
    d.text((610, 34), "Диаграмма Java-классов модели", fill="#111827", font=title_font)
    classes = [
        ("Mehmon", ["id:int", "fio:String", "passportMalumoti:String", "telefonRaqami:String"], 90, 150),
        ("Xona", ["id:int", "xonaRaqami:int", "turi:String", "kunlikNarx:BigDecimal", "holati:String"], 90, 500),
        ("BandQilish", ["id:int", "mehmonId:int", "xonaId:int", "boshlanishSanasi:LocalDate", "tugashSanasi:LocalDate"], 650, 150),
        ("Turar", ["id:int", "mehmonId:int", "xonaId:int", "kirishVaqti:LocalDateTime", "umumiyNarx:BigDecimal"], 650, 500),
        ("Xizmat", ["id:int", "xizmatNomi:String", "narx:BigDecimal"], 1230, 150),
        ("KorsatilganXizmat", ["id:int", "turarId:int", "xizmatId:int", "miqdor:int"], 1230, 500),
        ("AdminProfile", ["id:int", "login:String", "passwordHash:String", "displayName:String", "photoPath:String"], 360, 900),
        ("HisobQatori", ["nomi:String", "miqdor:int", "narx:BigDecimal", "jami:BigDecimal"], 1020, 900),
    ]
    for title, body, x, y in classes:
        draw_box(d, (x, y, x + 430, y + 250), title, body, fill="#F8FAFC")
    arrow(d, (520, 250), (650, 250))
    arrow(d, (520, 600), (650, 600))
    arrow(d, (1080, 600), (1230, 600))
    arrow(d, (1450, 400), (1450, 500))
    images["classes"] = save_image("05_java_classes_clean.png", img)

    # Process diagram.
    img = Image.new("RGB", (1700, 1550), "white")
    d = ImageDraw.Draw(img)
    d.text((410, 34), "Сценарии обработки данных", fill="#111827", font=title_font)
    steps = [
        ("1. Поиск свободного номера", "даты, тип номера -> функция bosh_xona_topish"),
        ("2. Бронирование", "создание гостя/обновление данных -> запись band_qilishlar"),
        ("3. Заселение", "активная бронь -> запись turarlar -> статус номера занят"),
        ("4. Услуги", "выбор проживания -> услуга -> количество -> строка счета"),
        ("5. Выезд и счет", "функция chiqish_rasmiylashtirish -> итоговая сумма"),
        ("6. История", "архив бронирований и выездов доступен для фильтрации"),
    ]
    x, y = 300, 160
    prev_mid = None
    for title, body in steps:
        draw_box(d, (x, y, x + 1100, y + 145), title, [body], fill="#F8FAFC")
        if prev_mid:
            arrow(d, prev_mid, (x + 550, y))
        prev_mid = (x + 550, y + 145)
        y += 220
    images["process"] = save_image("06_process_clean.png", img)
    return images


def set_cell_text(cell, text: str, bold: bool = False) -> None:
    cell.text = ""
    p = cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER if bold else WD_ALIGN_PARAGRAPH.LEFT
    r = p.add_run(text)
    r.bold = bold
    r.font.name = "Times New Roman"
    r.font.size = Pt(12)
    cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER


def set_table_borders(table) -> None:
    tbl = table._tbl
    tbl_pr = tbl.tblPr
    borders = tbl_pr.first_child_found_in("w:tblBorders")
    if borders is None:
        borders = OxmlElement("w:tblBorders")
        tbl_pr.append(borders)
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        tag = f"w:{edge}"
        element = borders.find(qn(tag))
        if element is None:
            element = OxmlElement(tag)
            borders.append(element)
        element.set(qn("w:val"), "single")
        element.set(qn("w:sz"), "6")
        element.set(qn("w:space"), "0")
        element.set(qn("w:color"), "000000")


def set_page_border(section) -> None:
    sect_pr = section._sectPr
    old = sect_pr.find(qn("w:pgBorders"))
    if old is not None:
        sect_pr.remove(old)
    borders = OxmlElement("w:pgBorders")
    borders.set(qn("w:offsetFrom"), "page")
    for edge in ("top", "left", "bottom", "right"):
        element = OxmlElement(f"w:{edge}")
        element.set(qn("w:val"), "single")
        element.set(qn("w:sz"), "10")
        element.set(qn("w:space"), "18")
        element.set(qn("w:color"), "000000")
        borders.append(element)
    sect_pr.append(borders)


def clear_page_border(section) -> None:
    sect_pr = section._sectPr
    old = sect_pr.find(qn("w:pgBorders"))
    if old is not None:
        sect_pr.remove(old)


def configure_section(section, *, border: bool = False, main: bool = False) -> None:
    section.page_width = Cm(21)
    section.page_height = Cm(29.7)
    if main:
        section.top_margin = Cm(1.5)
        section.bottom_margin = Cm(2.75)
        section.left_margin = Cm(2.5)
        section.right_margin = Cm(1.0)
        section.header_distance = Cm(0.25)
        section.footer_distance = Cm(0.65)
    else:
        section.top_margin = Cm(2.0)
        section.bottom_margin = Cm(2.0)
        section.left_margin = Cm(3.0)
        section.right_margin = Cm(1.5)
        section.header_distance = Cm(1.25)
        section.footer_distance = Cm(1.25)
    if border:
        set_page_border(section)
    else:
        clear_page_border(section)


def add_page_number(paragraph) -> None:
    paragraph.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    run = paragraph.add_run()
    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = "PAGE"
    fld_sep = OxmlElement("w:fldChar")
    fld_sep.set(qn("w:fldCharType"), "separate")
    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    run._r.append(fld_begin)
    run._r.append(instr)
    run._r.append(fld_sep)
    run._r.append(fld_end)


def clear_container(container) -> None:
    for child in list(container._element):
        container._element.remove(child)


def set_cell_width(cell, width_cm: float) -> None:
    tc_pr = cell._tc.get_or_add_tcPr()
    tc_w = tc_pr.find(qn("w:tcW"))
    if tc_w is None:
        tc_w = OxmlElement("w:tcW")
        tc_pr.append(tc_w)
    tc_w.set(qn("w:w"), str(int(width_cm * 567)))
    tc_w.set(qn("w:type"), "dxa")


def add_footer_stamp(section) -> None:
    section.footer.is_linked_to_previous = False
    clear_container(section.footer)
    table = section.footer.add_table(rows=2, cols=3, width=Cm(17.5))
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.allow_autofit = False
    table.autofit = False
    set_table_borders(table)
    widths = [7.0, 8.5, 2.0]
    for idx, width in enumerate(widths):
        table.columns[idx].width = Cm(width)
    for row in table.rows:
        for idx, cell in enumerate(row.cells):
            set_cell_width(cell, widths[idx])
            cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER

    table.rows[0].height = Cm(0.45)
    table.rows[1].height = Cm(0.75)

    left_top = table.rows[0].cells[0]
    left_top.text = ""
    p = left_top.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    r = p.add_run("Изм.      Лист      № докум.      Подпись      Дата")
    r.font.name = "Times New Roman"
    r.font.size = Pt(9)

    left_bottom = table.rows[1].cells[0]
    left_bottom.text = ""
    p = left_bottom.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    r = p.add_run(" ")
    r.font.name = "Times New Roman"
    r.font.size = Pt(9)

    code_cell = table.cell(0, 1).merge(table.cell(1, 1))
    code_cell.text = ""
    p = code_cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    r = p.add_run("МИВУ.09.03.04-32.001 ПЗ")
    r.font.name = "Times New Roman"
    r.font.size = Pt(14)
    r.italic = True

    label_cell = table.rows[0].cells[2]
    label_cell.text = ""
    p = label_cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    r = p.add_run("Лист")
    r.font.name = "Times New Roman"
    r.font.size = Pt(9)
    page_cell = table.rows[1].cells[2]
    page_cell.text = ""
    p = page_cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    add_page_number(p)
    for run in p.runs:
        run.font.name = "Times New Roman"
        run.font.size = Pt(16)


def configure_document(doc: Document) -> None:
    for section in doc.sections:
        configure_section(section, border=False)

    styles = doc.styles
    normal = styles["Normal"]
    normal.font.name = "Times New Roman"
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    normal.font.size = Pt(14)
    normal.paragraph_format.first_line_indent = Cm(1.25)
    normal.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    normal.paragraph_format.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE
    normal.paragraph_format.space_after = Pt(0)

    for style_name, size in [("Heading 1", 16), ("Heading 2", 15), ("Heading 3", 14)]:
        st = styles[style_name]
        st.font.name = "Times New Roman"
        st._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        st.font.size = Pt(size)
        st.font.bold = True
        st.font.color.rgb = RGBColor(0, 0, 0)
        st.paragraph_format.first_line_indent = Cm(1.25)
        st.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.LEFT
        st.paragraph_format.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE
        st.paragraph_format.space_before = Pt(12)
        st.paragraph_format.space_after = Pt(6)


def paragraph(doc: Document, text: str, style: str | None = None, align=None, bold: bool = False, size: int = 14):
    p = doc.add_paragraph(style=style)
    if align is not None:
        p.alignment = align
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
        p.paragraph_format.space_after = Pt(0)
    r = p.add_run(text)
    r.font.name = "Times New Roman"
    r.font.size = Pt(size)
    r.bold = bold
    return p


def heading(doc: Document, text: str, level: int = 1):
    p = doc.add_heading(text, level=level)
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT if level > 0 else WD_ALIGN_PARAGRAPH.CENTER
    return p


def page_break(doc: Document) -> None:
    doc.add_paragraph().add_run().add_break(WD_BREAK.PAGE)


def add_table(doc: Document, caption: str, headers: list[str], rows: list[list[str]], widths: list[float] | None = None) -> None:
    cap = paragraph(doc, caption, align=WD_ALIGN_PARAGRAPH.LEFT, bold=True)
    cap.paragraph_format.first_line_indent = Cm(0)
    table = doc.add_table(rows=1, cols=len(headers))
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.allow_autofit = False
    set_table_borders(table)
    if widths:
        for i, width in enumerate(widths):
            table.columns[i].width = Cm(width)
    for i, header in enumerate(headers):
        set_cell_text(table.rows[0].cells[i], header, bold=True)
    for row in rows:
        cells = table.add_row().cells
        for i, value in enumerate(row):
            set_cell_text(cells[i], value)
    doc.add_paragraph()


def add_figure(doc: Document, caption: str, path: Path, width_cm: float = 16.0) -> None:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    p.add_run().add_picture(str(path), width=Cm(width_cm))
    c = paragraph(doc, caption, align=WD_ALIGN_PARAGRAPH.CENTER)
    c.paragraph_format.first_line_indent = Cm(0)


def add_title_page(doc: Document) -> None:
    lines_top = [
        "Министерство образования и науки Российской Федерации",
        "Муромский институт (филиал)",
        "федерального государственного бюджетного образовательного учреждения",
        "высшего профессионального образования",
        "«Владимирский государственный университет",
        "имени Александра Григорьевича и Николая Григорьевича Столетовых»",
        "(МИ ВлГУ)",
    ]
    for idx, line in enumerate(lines_top):
        paragraph(doc, line, align=WD_ALIGN_PARAGRAPH.CENTER, bold=idx in {1, 4, 5}, size=15 if idx in {1, 4, 5} else 13)
    doc.add_paragraph()
    paragraph(doc, "Факультет ____________ ИТР ____________", align=WD_ALIGN_PARAGRAPH.CENTER, size=16)
    paragraph(doc, "Кафедра   ____________ ПИН ____________", align=WD_ALIGN_PARAGRAPH.CENTER, size=16)
    for _ in range(2):
        doc.add_paragraph()
    paragraph(doc, "Курсовая работа", align=WD_ALIGN_PARAGRAPH.CENTER, size=40)
    doc.add_paragraph()
    paragraph(doc, "по дисциплине  __________________  Разработка кроссплатформенных приложений", align=WD_ALIGN_PARAGRAPH.LEFT, size=15)
    paragraph(doc, "Тема  __________  Разработка АРМ администратора гостиницы на JavaFX с использованием PostgreSQL", align=WD_ALIGN_PARAGRAPH.LEFT, size=15)
    doc.add_paragraph()
    doc.add_paragraph()

    table = doc.add_table(rows=1, cols=2)
    table.allow_autofit = False
    table.columns[0].width = Cm(8.0)
    table.columns[1].width = Cm(8.5)
    left = table.cell(0, 0)
    right = table.cell(0, 1)
    left.text = ""
    right.text = ""
    for txt in [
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
    ]:
        p = left.add_paragraph(txt)
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
        p.paragraph_format.space_after = Pt(0)
        for run in p.runs:
            run.font.name = "Times New Roman"
            run.font.size = Pt(9 if txt.startswith("(") or "(оценка)" in txt else 13)
    for txt in [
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
    ]:
        p = right.add_paragraph(txt)
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
        p.paragraph_format.space_after = Pt(0)
        for run in p.runs:
            run.font.name = "Times New Roman"
            run.font.size = Pt(9 if txt.strip().startswith("(") or "уч. степень" in txt or "группа" in txt else 13)
    for cell in (left, right):
        tc_pr = cell._tc.get_or_add_tcPr()
        borders = OxmlElement("w:tcBorders")
        for edge in ("top", "left", "bottom", "right"):
            element = OxmlElement(f"w:{edge}")
            element.set(qn("w:val"), "nil")
            borders.append(element)
        tc_pr.append(borders)
    doc.add_paragraph()
    paragraph(doc, "Муром 2026", align=WD_ALIGN_PARAGRAPH.CENTER, size=16)


def add_annotation_ru(doc: Document) -> None:
    heading(doc, "Аннотация", 1)
    texts = [
        "В курсовой работе разработано настольное кроссплатформенное приложение «АРМ администратора гостиницы», предназначенное для автоматизации основных операций администратора: учета номерного фонда, регистрации гостей, оформления бронирований, заселения, учета дополнительных услуг, расчета счета и оформления выезда. Приложение ориентировано на работу в учебной гостиничной предметной области, но структура данных и сценарии обработки близки к практическим задачам малых гостиниц и хостелов.",
        "Программная реализация выполнена на языке Java с использованием платформы JavaFX. Пользовательский интерфейс описан с применением FXML и CSS, что позволяет разделить визуальную структуру окон и логику обработки событий. Для сборки и управления зависимостями используется Maven. В качестве системы управления базами данных выбрана PostgreSQL, взаимодействие с которой выполняется через JDBC и DAO-слой. В базе данных реализованы таблицы для гостей, номеров, бронирований, проживаний, услуг, оказанных услуг, аудита и профиля администратора.",
        "В проекте предусмотрены механизмы поиска свободных номеров по датам и типу, изменение статусов комнат, хранение истории бронирований, печать регистрационной карточки гостя и счета, а также локализация пользовательского интерфейса на русский и узбекский языки. Особое внимание уделено проектированию структуры данных, выделению сервисного слоя, обеспечению целостности операций и удобству работы администратора.",
    ]
    for text in texts:
        paragraph(doc, text)
    paragraph(doc, "Ключевые слова: Java, JavaFX, Maven, PostgreSQL, JDBC, FXML, АРМ администратора, гостиница, бронирование, заселение, счет, локализация.", bold=True)


def add_annotation_en(doc: Document) -> None:
    heading(doc, "Annotation", 1)
    texts = [
        "This course project presents a desktop cross-platform information system for a hotel administrator. The application automates the main operational scenarios of a hotel front desk: room management, guest registration, booking, check-in, additional service accounting, invoice calculation and check-out. The system is designed as an educational project, but its data structure and business workflows correspond to common requirements of small hotel management systems.",
        "The application is implemented in Java using the JavaFX platform. The graphical interface is described with FXML and styled with CSS, which separates the visual layout from controller logic. Maven is used for project build and dependency management. PostgreSQL is used as the database management system, while JDBC and DAO classes provide communication between the application and the database. The database contains tables for guests, rooms, bookings, stays, services, provided services, audit records and administrator profiles.",
        "The project includes room availability search by date and room type, room status management, booking history, printable guest registration cards and invoices, and Russian/Uzbek interface localization. The report describes the domain analysis, data model design, application architecture, implementation details, user documentation and testing results.",
    ]
    for text in texts:
        paragraph(doc, text)
    paragraph(doc, "Keywords: Java, JavaFX, Maven, PostgreSQL, JDBC, FXML, hotel administrator workplace, booking, check-in, invoice, localization.", bold=True)


def add_toc(doc: Document) -> None:
    heading(doc, "Содержание", 1)
    entries = [
        ("Введение", 5),
        ("1 Анализ технического задания", 8),
        ("1.1 Общая характеристика предметной области", 9),
        ("1.2 Стейкхолдеры и пользователи системы", 11),
        ("1.3 Функциональные и нефункциональные требования", 13),
        ("1.4 Бизнес-процессы и варианты использования", 16),
        ("2 Проектирование информационной системы", 19),
        ("2.1 Проектирование структуры данных", 20),
        ("2.2 Физическая модель PostgreSQL", 24),
        ("2.3 Архитектура приложения", 30),
        ("2.4 Проектирование пользовательского интерфейса", 34),
        ("2.5 Алгоритмы обработки данных", 36),
        ("3 Реализация приложения", 40),
        ("3.1 Структура Maven-проекта", 42),
        ("3.2 Реализация моделей данных", 44),
        ("3.3 DAO-слой и подключение к базе данных", 45),
        ("3.4 Сервисный слой", 47),
        ("3.5 Контроллеры JavaFX", 48),
        ("3.6 Интернационализация и локализация", 52),
        ("3.7 Печать и экспорт документов", 52),
        ("3.8 Профиль администратора и безопасность пароля", 53),
        ("3.9 Контроль ошибок и уведомления пользователя", 54),
        ("4 Документация по проекту", 55),
        ("5 Тестирование", 64),
        ("Заключение", 72),
        ("Библиография", 74),
        ("Приложение А. Исходный код программного проекта на GitHub", 75),
    ]
    for title, page in entries:
        p = doc.add_paragraph()
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.tab_stops.add_tab_stop(Cm(17), WD_TAB_ALIGNMENT.RIGHT, WD_TAB_LEADER.DOTS)
        r = p.add_run(title)
        r.font.name = "Times New Roman"
        r.font.size = Pt(14)
        p.add_run("\t")
        r2 = p.add_run(str(page))
        r2.font.name = "Times New Roman"
        r2.font.size = Pt(14)


def base_paragraphs(topic: str, purpose: str, implementation: str, result: str) -> list[str]:
    return [
        f"{topic} рассматривается в пояснительной записке как часть единого процесса разработки настольной информационной системы. Основной смысл данного этапа состоит в том, чтобы связать требования задания с конкретными проектными решениями и показать, каким образом выбранная структура программы обеспечивает работу администратора гостиницы.",
        f"Практическая задача этапа заключается в следующем: {purpose}. Для гостиничной предметной области это особенно важно, поскольку администратор работает с несколькими взаимосвязанными объектами: гостями, номерами, бронированиями, проживанием, дополнительными услугами и итоговыми расчетами.",
        f"В реализованном проекте данный вопрос решен следующим образом: {implementation}. Такое решение сохраняет понятную структуру приложения, уменьшает вероятность ошибок при изменении данных и делает систему удобной для дальнейшего сопровождения.",
        f"Результатом является {result}. Полученный результат можно проверить в исходном проекте по структуре пакетов, SQL-скрипту, FXML-описаниям экранов, сервисным классам и тестовым сценариям.",
    ]


def add_text_block(doc: Document, title: str, paragraphs_: list[str], level: int = 2, page_after: bool = True) -> None:
    heading(doc, title, level)
    for text in paragraphs_:
        paragraph(doc, text)
    if title in COMPACT_TEXT_BLOCKS:
        page_after = False
    if page_after:
        page_break(doc)


def build_report() -> None:
    images = generate_diagrams()
    doc = Document()
    configure_document(doc)
    configure_section(doc.sections[0], border=True)

    add_title_page(doc)

    annotation_section = doc.add_section(WD_SECTION_START.NEW_PAGE)
    configure_section(annotation_section, border=False)
    annotation_section.header.is_linked_to_previous = False
    annotation_section.footer.is_linked_to_previous = False
    add_annotation_ru(doc)
    page_break(doc)
    add_annotation_en(doc)

    section = doc.add_section(WD_SECTION_START.NEW_PAGE)
    configure_section(section, border=True, main=True)
    section.header.is_linked_to_previous = False
    add_footer_stamp(section)

    add_toc(doc)
    page_break(doc)

    heading(doc, "Введение", 1)
    intro = [
        "Автоматизация деятельности гостиничного предприятия является важным направлением развития прикладных информационных систем. Даже небольшая гостиница ежедневно выполняет набор повторяющихся операций: принимает заявки на бронирование, проверяет занятость номеров, регистрирует гостей, учитывает проживание, фиксирует дополнительные услуги и рассчитывает итоговую стоимость при выезде. При ручном ведении данных эти операции требуют значительных временных затрат и сопровождаются риском ошибок.",
        "Тема курсовой работы посвящена разработке приложения «АРМ администратора гостиницы». В рамках проекта создается настольное приложение, которое предоставляет администратору единое рабочее пространство для управления номерным фондом, гостями, бронированиями, заселением, услугами и расчетами. Такой подход позволяет не только ускорить обслуживание гостей, но и повысить прозрачность учета, так как все основные действия фиксируются в базе данных.",
        "Актуальность выбранной темы определяется тем, что гостиничная деятельность требует оперативного доступа к достоверной информации. Администратор должен быстро видеть свободные номера, проверять пересечение дат, выбирать подходящий тип размещения, формировать регистрационные документы и корректно рассчитывать оплату. Программная система снижает зависимость от бумажных журналов и электронных таблиц, где данные легко продублировать или потерять.",
        "Целью курсовой работы является проектирование и разработка кроссплатформенного JavaFX-приложения для автоматизации рабочего места администратора гостиницы с использованием PostgreSQL в качестве реляционной базы данных. Для достижения цели необходимо выполнить анализ предметной области, спроектировать модели данных, разработать архитектуру приложения, реализовать пользовательский интерфейс, обеспечить работу с базой данных и провести тестирование ключевых сценариев.",
        "В качестве технологической основы выбраны Java 17, JavaFX 17, Maven, JDBC и PostgreSQL. JavaFX позволяет реализовать полноценный настольный интерфейс, Maven обеспечивает воспроизводимую сборку проекта, PostgreSQL предоставляет надежное хранение структурированных данных, а JDBC и DAO-слой связывают приложение с базой данных. Дополнительно в проекте используется FXML для декларативного описания интерфейса и CSS для единообразного оформления экранов.",
    ]
    for t in intro:
        paragraph(doc, t)
    page_break(doc)
    add_text_block(
        doc,
        "Цель, задачи и практическая значимость работы",
        [
            "Цель разработки заключается в создании приложения, которое поддерживает полный цикл работы администратора: от поиска свободного номера и оформления бронирования до заселения гостя, добавления услуг, расчета счета и оформления выезда. Такой цикл отражает реальные процессы гостиницы и позволяет показать применение объектно-ориентированного проектирования, реляционного моделирования данных и слоистой архитектуры.",
            "Для достижения цели решаются задачи анализа предметной области, выделения сущностей, проектирования базы данных, разработки пользовательского интерфейса, реализации бизнес-логики, настройки подключения к PostgreSQL, подготовки DDL-скрипта, разработки тестов и оформления документации. Все задачи выполняются последовательно, чтобы переход от требований к реализации был прослеживаемым.",
            "Практическая значимость проекта заключается в том, что итоговое приложение может использоваться как прототип локальной системы учета для небольшой гостиницы. Оно демонстрирует, как средствами JavaFX и PostgreSQL можно построить автономное рабочее место с понятной навигацией, таблицами данных, формами ввода и автоматизированными расчетами.",
            "Теоретическая значимость работы состоит в закреплении принципов проектирования информационных систем: нормализации данных, выделения слоев приложения, применения DAO, организации сервисного слоя, использования ограничений базы данных и документирования кода. Эти решения формируют основу для сопровождения и дальнейшего развития программного продукта.",
        ],
    )

    heading(doc, "1 Анализ технического задания", 1)
    paragraph(doc, "В разделе выполняется анализ задания на разработку приложения «АРМ администратора гостиницы». Основное внимание уделяется предметной области, пользователям, функциональным требованиям, бизнес-процессам и ограничениям, которые должны учитываться при проектировании и реализации системы.")
    page_break(doc)
    add_text_block(
        doc,
        "1.1 Общая характеристика предметной области",
        base_paragraphs(
            "Предметная область гостиничного администрирования",
            "описать деятельность администратора, определить объекты учета и установить границы автоматизации",
            "система концентрируется на работе администратора гостиницы и не включает внешний сайт бронирования, маркетинговый кабинет или платежный шлюз",
            "формализованное описание процессов, которые должны быть поддержаны программой",
        ),
    )
    add_text_block(
        doc,
        "1.1.1 Номерной фонд и типы размещения",
        base_paragraphs(
            "Номерной фонд",
            "учесть номера разных типов и различной стоимости, а также обеспечить контроль текущего статуса каждого номера",
            "в модели данных для номера выделены поля номера комнаты, типа, стоимости за сутки и статуса; типы размещения используются при поиске свободных номеров",
            "структура, позволяющая администратору быстро выбирать подходящий номер по параметрам гостя",
        ),
    )
    add_text_block(
        doc,
        "1.1.2 Гости, регистрация и проживание",
        base_paragraphs(
            "Учет гостей",
            "сохранять персональные данные гостя и связывать их с бронированиями и фактическим проживанием",
            "для гостя хранятся ФИО, паспортные данные и телефон; отдельная запись проживания фиксирует дату заезда, дату выезда и итоговую сумму",
            "единый поток данных от регистрации гостя до оформления выезда",
        ),
    )
    heading(doc, "1.2 Стейкхолдеры и пользователи системы", 2)
    paragraph(doc, "Основным пользователем приложения является администратор гостиницы. Дополнительно интерес к результатам автоматизации имеют гости и руководство гостиницы, поскольку система влияет на скорость обслуживания, точность учета и прозрачность финансовых операций.")
    add_table(
        doc,
        "Таблица 1 - Стейкхолдеры системы",
        ["Стейкхолдер", "Интерес", "Ожидаемый результат"],
        [
            ["Администратор", "Быстрый доступ к номерам, гостям, броням и счетам", "Сокращение времени обслуживания и снижение количества ручных ошибок"],
            ["Гость", "Быстрая регистрация и прозрачный расчет стоимости", "Понятный процесс заселения и выезда"],
            ["Руководство гостиницы", "Контроль занятости номеров и истории операций", "Повышение управляемости номерного фонда"],
            ["Разработчик", "Сопровождаемая структура проекта", "Возможность расширять функциональность без переработки всей системы"],
        ],
        [3.5, 6.0, 7.2],
    )
    page_break(doc)
    add_text_block(
        doc,
        "1.2.1 Основные проблемы ручной обработки данных",
        base_paragraphs(
            "Ручная обработка бронирований",
            "выявить типовые ошибки, которые возникают при ведении учета в журнале или электронных таблицах",
            "в проекте реализована проверка пересечения дат, статусы номеров и единая база гостей, что снижает риск двойного бронирования и потери данных",
            "обоснование необходимости программной автоматизации",
        ),
    )
    heading(doc, "1.3 Функциональные и нефункциональные требования", 2)
    paragraph(doc, "Функциональные требования определяют, какие операции должна выполнять система. Нефункциональные требования описывают качество реализации: удобство интерфейса, надежность хранения данных, сопровождаемость кода, локализацию и воспроизводимость сборки.")
    add_table(
        doc,
        "Таблица 2 - Основные функциональные требования",
        ["Требование", "Реализация в проекте"],
        [
            ["Авторизация администратора", "Окно входа и профиль администратора, данные которого хранятся в таблице admin_profillar"],
            ["Управление номерами", "Экран «Номера», статусы свободен, забронирован и занят"],
            ["Регистрация гостей", "Экран «Гости» и модель Mehmon"],
            ["Бронирование", "Экран «Бронирование», сервис BronService, таблица band_qilishlar"],
            ["Заселение", "Экран «Заселение», сервис TurarService, таблица turarlar"],
            ["Учет услуг", "Экран «Услуги», таблицы xizmatlar и korsatilgan_xizmatlar"],
            ["Выезд и счет", "Экран «Выезд и счет», функция chiqish_rasmiylashtirish, печать и экспорт"],
        ],
        [5.0, 11.0],
    )
    page_break(doc)
    add_table(
        doc,
        "Таблица 3 - Нефункциональные требования",
        ["Требование", "Проектное решение"],
        [
            ["Кроссплатформенность", "Использование Java 17, JavaFX 17 и Maven"],
            ["Сопровождаемость", "Разделение проекта на model, dao, service, controller и util"],
            ["Надежность данных", "Ограничения PostgreSQL, внешние ключи и проверочные ограничения"],
            ["Локализация", "Файлы messages_ru.properties и messages_uz.properties"],
            ["Документируемость", "Комментарии JavaDoc для основных классов и методов"],
            ["Воспроизводимая сборка", "pom.xml с зависимостями JavaFX, PostgreSQL и JUnit"],
        ],
        [5.0, 11.0],
    )
    page_break(doc)
    add_text_block(
        doc,
        "1.3.1 Границы системы",
        base_paragraphs(
            "Границы автоматизации",
            "отделить реализуемый учебный продукт от внешних сервисов, которые не входят в рамки задания",
            "приложение является автономным настольным АРМ и не реализует публичный веб-сайт, онлайн-оплату, интеграцию с агрегаторами бронирования и распределенную сеть гостиниц",
            "ясное понимание того, какие функции включены в курсовой проект, а какие могут быть добавлены в будущем",
        ),
    )
    heading(doc, "1.4 Бизнес-процессы и варианты использования", 2)
    paragraph(doc, "Варианты использования показывают, какие действия выполняет администратор при работе с приложением. На рисунке 1 приведены основные сценарии: авторизация, просмотр статусов номеров, поиск свободного номера, регистрация гостя, бронирование, заселение, управление услугами, оформление счета и изменение профиля.")
    add_figure(doc, "Рисунок 1 - Диаграмма вариантов использования приложения", images["use_case"], 15.5)
    page_break(doc)
    add_text_block(
        doc,
        "1.4.1 Процесс бронирования номера",
        base_paragraphs(
            "Процесс бронирования",
            "обеспечить выбор гостя, подбор номера и сохранение брони с датами проживания",
            "администратор вводит данные гостя и параметры проживания, после чего система проверяет доступность номера и создает запись в band_qilishlar",
            "контролируемая операция бронирования с фиксацией статуса номера",
        ),
    )
    add_text_block(
        doc,
        "1.4.2 Процесс заселения и выезда",
        base_paragraphs(
            "Заселение и выезд",
            "связать активное бронирование с фактическим проживанием и сформировать итоговую оплату при завершении проживания",
            "при заселении создается запись turarlar, а при выезде вызывается функция базы данных, рассчитывающая проживание и дополнительные услуги",
            "полный жизненный цикл обслуживания гостя от брони до архива",
        ),
    )

    heading(doc, "2 Проектирование информационной системы", 1)
    paragraph(doc, "Проектирование информационной системы включает построение структуры данных, выбор архитектуры приложения, описание пользовательского интерфейса и алгоритмов обработки. В проекте используется слоистая архитектура, при которой пользовательский интерфейс, бизнес-логика и доступ к данным разделены.")
    page_break(doc)
    add_text_block(
        doc,
        "2.1 Проектирование структуры данных",
        base_paragraphs(
            "Проектирование структуры данных",
            "выделить сущности предметной области, определить их атрибуты и связи",
            "в системе выделены гости, номера, бронирования, проживания, услуги, оказанные услуги, журнал аудита и профиль администратора",
            "логическая модель, пригодная для перехода к физической структуре PostgreSQL",
        ),
        page_after=False,
    )
    add_figure(doc, "Рисунок 2 - Логическая модель данных", images["logical"], 16.0)
    page_break(doc)
    add_text_block(
        doc,
        "2.1.1 Описание сущностей логической модели",
        [
            "Сущность «Гость» хранит персональные данные клиента: ФИО, паспортные данные и номер телефона. Эти сведения используются при оформлении бронирования, заселении и печати регистрационной карточки. Паспортные данные выступают естественным признаком уникальности гостя.",
            "Сущность «Номер» описывает физическую комнату гостиницы. Для каждого номера сохраняются номер комнаты, тип размещения, стоимость за сутки и текущий статус. Статус позволяет администратору видеть, свободна ли комната, забронирована она или занята проживающим гостем.",
            "Сущность «Бронирование» фиксирует намерение гостя занять номер в определенный период. Сущность «Проживание» отражает фактическое заселение и итоговую стоимость. Разделение брони и проживания необходимо, потому что не каждое бронирование обязательно приводит к фактическому заселению.",
            "Сущности «Услуга» и «Оказанная услуга» используются для учета дополнительных платных услуг. Каталог услуг хранит наименование и стоимость, а оказанная услуга связывает конкретное проживание с выбранной услугой и количеством.",
        ],
    )
    add_table(
        doc,
        "Таблица 4 - Сущности логической модели",
        ["Сущность", "Назначение", "Основные атрибуты"],
        [
            ["Гость", "Хранение данных клиента гостиницы", "ФИО, паспорт, телефон"],
            ["Номер", "Учет номерного фонда", "Номер, тип, цена, статус"],
            ["Бронирование", "Предварительное резервирование номера", "Гость, номер, даты, статус"],
            ["Проживание", "Фиксация фактического заселения", "Гость, номер, заезд, выезд, сумма"],
            ["Услуга", "Каталог дополнительных услуг", "Название, стоимость"],
            ["Оказанная услуга", "Связь проживания и услуги", "Проживание, услуга, количество"],
            ["Профиль администратора", "Данные учетной записи администратора", "Логин, хэш пароля, имя, фото"],
            ["Журнал аудита", "Фиксация операций с данными", "Таблица, операция, пользователь, время"],
        ],
        [3.7, 6.2, 6.2],
    )
    page_break(doc)
    add_text_block(
        doc,
        "2.1.2 Нормализация и связи между сущностями",
        base_paragraphs(
            "Нормализация данных",
            "исключить дублирование и обеспечить корректное хранение взаимосвязанных сведений",
            "данные гостя, номера, бронирования, проживания и услуги вынесены в отдельные таблицы; связь «многие ко многим» между проживанием и услугами реализована через таблицу оказанных услуг",
            "структура, соответствующая третьей нормальной форме для основных предметных данных",
        ),
    )
    add_text_block(
        doc,
        "2.2 Физическая модель PostgreSQL",
        base_paragraphs(
            "Физическая модель PostgreSQL",
            "перевести логические сущности в таблицы, поля, типы данных, ключи и ограничения",
            "в schema.sql созданы таблицы mehmonlar, xonalar, band_qilishlar, turarlar, xizmatlar, korsatilgan_xizmatlar, audit_jurnal и admin_profillar",
            "DDL-структура, которую можно выполнить в базе hotel_arm",
        ),
        page_after=False,
    )
    add_figure(doc, "Рисунок 3 - Физическая модель базы данных PostgreSQL", images["physical"], 16.2)
    page_break(doc)
    add_table(
        doc,
        "Таблица 5 - Физические таблицы базы данных",
        ["Таблица", "Назначение", "Ключевые ограничения"],
        [
            ["mehmonlar", "Гости гостиницы", "PK id_guest, UNIQUE passport_data"],
            ["xonalar", "Номерной фонд", "PK id_room, UNIQUE room_number"],
            ["band_qilishlar", "Бронирования", "FK id_guest, FK id_room, CHECK end_date > start_date"],
            ["turarlar", "Проживания", "FK id_guest, FK id_room"],
            ["xizmatlar", "Каталог услуг", "PK id_service"],
            ["korsatilgan_xizmatlar", "Оказанные услуги", "FK id_stay, FK id_service, CHECK quantity > 0"],
            ["admin_profillar", "Профили администратора", "UNIQUE login, password_hash"],
            ["audit_jurnal", "Журнал аудита", "Технические поля события"],
        ],
        [4.2, 6.2, 5.8],
    )
    page_break(doc)
    add_text_block(
        doc,
        "2.2.1 Ограничения целостности",
        base_paragraphs(
            "Ограничения целостности",
            "предотвратить сохранение некорректных данных на уровне базы",
            "используются первичные ключи, уникальные ограничения, внешние ключи, значения по умолчанию и CHECK-ограничения для дат бронирования и количества услуг",
            "дополнительная защита данных независимо от интерфейса приложения",
        ),
    )
    add_text_block(
        doc,
        "2.2.2 Функции базы данных",
        [
            "В задании указано, что обработка данных должна включать механизмы СУБД. В проекте это требование отражено через функции PostgreSQL. Функция bosh_xona_topish принимает дату заезда, дату выезда и тип номера, после чего возвращает список номеров, не занятых активными бронированиями и текущими проживаниями.",
            "Функция chiqish_rasmiylashtirish принимает идентификатор проживания, рассчитывает количество суток, добавляет стоимость дополнительных услуг, обновляет запись проживания и переводит номер в статус свободного. Такое решение концентрирует важную расчетную операцию на уровне базы данных.",
            "Вызов функций из Java-приложения выполняется через DAO-слой. Контроллеры не формируют сложные SQL-выражения напрямую, а используют сервисы и DAO, что повышает читаемость кода и облегчает сопровождение.",
        ],
    )
    add_table(
        doc,
        "Таблица 6 - Функции PostgreSQL",
        ["Функция", "Входные параметры", "Результат"],
        [
            ["bosh_xona_topish", "p_start, p_end, p_type", "Список свободных номеров выбранного типа"],
            ["chiqish_rasmiylashtirish", "p_id_stay", "Итоговая сумма проживания с услугами"],
        ],
        [5.2, 5.8, 5.2],
    )
    page_break(doc)
    add_text_block(
        doc,
        "2.2.3 Роли, права доступа и профиль администратора",
        base_paragraphs(
            "Роли и права доступа",
            "обеспечить подключение приложения к базе от имени технического пользователя и хранение данных администратора",
            "schema.sql создает роль hotel_admin, назначает владельца таблиц и выдает права на таблицы, последовательности и функции; данные профиля администратора хранятся в admin_profillar",
            "согласованная схема подключения приложения к PostgreSQL",
        ),
    )
    add_text_block(
        doc,
        "2.3 Архитектура приложения",
        base_paragraphs(
            "Архитектура приложения",
            "разделить интерфейс, обработку пользовательских сценариев, бизнес-логику и доступ к данным",
            "проект организован по пакетам controller, service, dao, model и util; FXML-экраны отделены от Java-контроллеров",
            "слоистая структура, которая упрощает тестирование и развитие приложения",
        ),
        page_after=False,
    )
    add_figure(doc, "Рисунок 4 - Архитектура JavaFX-приложения", images["architecture"], 16.0)
    page_break(doc)
    add_table(
        doc,
        "Таблица 7 - Основные слои приложения",
        ["Слой", "Назначение", "Примеры компонентов"],
        [
            ["model", "Представление предметных объектов", "Mehmon, Xona, BandQilish, Turar, Xizmat"],
            ["dao", "SQL-доступ и преобразование строк БД в объекты", "MehmonDao, XonaDao, TurarDao"],
            ["service", "Бизнес-сценарии", "BronService, TurarService, HisobService"],
            ["controller", "Обработка действий пользователя", "BandQilishController, HisobController"],
            ["util", "Вспомогательные механизмы", "MaBaseUlanish, TilOzgartiruvchi, ChopEtish"],
        ],
        [3.4, 7.0, 5.0],
    )
    page_break(doc)
    add_text_block(
        doc,
        "2.3.1 Диаграмма Java-классов",
        [
            "Диаграмма Java-классов показывает, какие модельные объекты используются в приложении и как они связаны с таблицами базы данных. В проекте модели не перегружены логикой доступа к данным: они содержат поля, конструкторы, методы доступа и вспомогательные поля для отображения результатов JOIN-запросов.",
            "Классы BandQilish и Turar содержат как идентификаторы связанных сущностей, так и поля для вывода ФИО гостя, типа номера и номера комнаты в таблицах интерфейса. Такой подход удобен для JavaFX TableView, поскольку контроллер получает уже подготовленный объект для отображения.",
            "Класс HisobQatori является DTO, а не отдельной таблицей. Он используется для формирования строк счета: проживание, отдельные услуги, количество, цена и итоговая сумма. Класс AdminProfile соответствует таблице admin_profillar и используется для управления логином, именем, паролем и фотографией администратора.",
        ],
        page_after=False,
    )
    add_figure(doc, "Рисунок 5 - Диаграмма Java-классов модели", images["classes"], 16.2)
    page_break(doc)
    add_text_block(
        doc,
        "2.4 Проектирование пользовательского интерфейса",
        base_paragraphs(
            "Пользовательский интерфейс",
            "сделать рабочее место администратора понятным, быстрым и пригодным для повторяющихся операций",
            "главное окно содержит боковую навигацию, верхнюю панель и центральную область, где загружаются экраны номеров, гостей, бронирования, заселения, услуг, счета и профиля",
            "интерфейсная структура, соответствующая основным бизнес-процессам гостиницы",
        ),
    )
    add_table(
        doc,
        "Таблица 8 - Основные экраны приложения",
        ["Экран", "Назначение", "Основные действия"],
        [
            ["Авторизация", "Вход администратора", "Ввод логина и пароля, подключение к БД"],
            ["Номера", "Просмотр номерного фонда", "Фильтр, поиск, просмотр занятости"],
            ["Гости", "Работа с клиентами", "Добавление, изменение, поиск"],
            ["Бронирование", "Оформление брони", "Поиск свободного номера, создание бронирования"],
            ["Заселение", "Фактическое размещение", "Поиск брони, печать карточки"],
            ["Услуги", "Каталог и оказанные услуги", "Добавление услуги в счет"],
            ["Выезд и счет", "Расчет оплаты", "Расчет, печать, экспорт"],
            ["Профиль", "Настройки администратора", "Логин, имя, фото, пароль"],
        ],
        [3.3, 5.7, 6.4],
    )
    page_break(doc)
    add_text_block(
        doc,
        "2.4.1 Навигация и локализация интерфейса",
        base_paragraphs(
            "Навигация и локализация",
            "обеспечить переход между экранами и возможность работы на двух языках",
            "тексты интерфейса вынесены в messages_ru.properties и messages_uz.properties, а контроллеры обновляют подписи элементов через механизм TilOzgartiruvchi",
            "поддержка русского и узбекского интерфейса без изменения бизнес-логики",
        ),
    )
    add_text_block(
        doc,
        "2.5 Алгоритмы обработки данных",
        [
            "Ключевые алгоритмы приложения связаны с проверкой доступности номера, созданием бронирования, заселением гостя, добавлением услуг и расчетом итогового счета. Эти операции требуют согласованного изменения нескольких таблиц, поэтому в проекте они реализуются через сервисный слой и DAO.",
            "На рисунке 6 показана общая цепочка обработки данных. Администратор вводит параметры операции в JavaFX-форме, контроллер выполняет первичную проверку ввода, сервис определяет бизнес-операцию, DAO выполняет запросы к PostgreSQL, а результат возвращается в интерфейс в виде обновленных таблиц и уведомлений.",
        ],
        page_after=False,
    )
    add_figure(doc, "Рисунок 6 - Сценарии обработки данных в приложении", images["process"], 14.2)
    page_break(doc)
    add_text_block(
        doc,
        "2.5.1 Алгоритм поиска свободного номера",
        base_paragraphs(
            "Алгоритм поиска свободного номера",
            "найти номер заданного типа, который не пересекается с активными бронями и текущими проживаниями",
            "в PostgreSQL используется функция bosh_xona_topish, которая сравнивает диапазоны дат и исключает занятые номера",
            "список доступных номеров, который отображается администратору перед бронированием",
        ),
    )
    add_text_block(
        doc,
        "2.5.2 Алгоритм расчета счета",
        base_paragraphs(
            "Алгоритм расчета счета",
            "объединить стоимость проживания и стоимость оказанных услуг",
            "функция chiqish_rasmiylashtirish рассчитывает число суток, добавляет услуги из korsatilgan_xizmatlar и обновляет итоговую стоимость",
            "корректный финансовый результат, который можно распечатать и сохранить в архиве",
        ),
    )

    heading(doc, "3 Реализация приложения", 1)
    paragraph(doc, "Реализация приложения выполнена как Maven-проект. В проекте присутствуют исходные Java-классы, FXML-файлы интерфейса, CSS-стили, файлы локализации, SQL-скрипт базы данных и unit-тесты. В данном разделе описываются основные компоненты реализации.")
    page_break(doc)
    add_table(
        doc,
        "Таблица 9 - Технологический стек проекта",
        ["Компонент", "Используемое средство", "Назначение"],
        [
            ["Язык", "Java 17", "Реализация приложения и бизнес-логики"],
            ["UI", "JavaFX 17", "Графический интерфейс настольного приложения"],
            ["Разметка", "FXML", "Описание экранов приложения"],
            ["Стили", "CSS", "Единое оформление интерфейса"],
            ["Сборка", "Maven", "Управление зависимостями и запуск javafx:run"],
            ["База данных", "PostgreSQL", "Хранение предметных данных"],
            ["Доступ к данным", "JDBC", "SQL-запросы и вызов функций"],
            ["Тестирование", "JUnit 5", "Проверка сервисной логики"],
        ],
        [3.2, 4.5, 8.0],
    )
    page_break(doc)
    add_text_block(
        doc,
        "3.1 Структура Maven-проекта",
        base_paragraphs(
            "Структура Maven-проекта",
            "организовать исходный код, ресурсы, тесты и зависимости в воспроизводимую структуру",
            "в pom.xml указаны зависимости JavaFX Controls, JavaFX FXML, PostgreSQL JDBC и JUnit Jupiter; запуск выполняется через javafx-maven-plugin",
            "проект, который можно открыть в IntelliJ IDEA и запустить целью javafx:run",
        ),
    )
    add_text_block(
        doc,
        "3.1.1 Пакеты и ресурсы проекта",
        [
            "Пакет uz.hotel.arm содержит основной класс HotelApp и launcher IshgaTushiruvchi. Контроллеры размещены в uz.hotel.arm.controller, модели данных — в uz.hotel.arm.model, DAO-классы — в uz.hotel.arm.dao, сервисы — в uz.hotel.arm.service, вспомогательные компоненты — в uz.hotel.arm.util.",
            "FXML-файлы находятся в src/main/resources/fxml. Каждый экран приложения имеет отдельный FXML-файл: kirish.fxml, bosh.fxml, xonalar.fxml, mehmonlar.fxml, band_qilish.fxml, turar.fxml, xizmatlar.fxml, hisob.fxml и profil.fxml. Такой подход упрощает изменение интерфейса без изменения SQL-логики.",
            "Файл stil.css содержит визуальное оформление интерфейса. Файлы messages_ru.properties и messages_uz.properties используются для локализации. SQL-скрипт schema.sql размещен в корне проекта и содержит структуру базы, функции, роль приложения и демонстрационные данные.",
        ],
    )
    add_text_block(
        doc,
        "3.2 Реализация моделей данных",
        base_paragraphs(
            "Модели данных Java",
            "представить строки таблиц и результаты запросов в виде удобных объектов",
            "в пакете model реализованы классы Mehmon, Xona, BandQilish, Turar, Xizmat, KorsatilganXizmat, AdminProfile и HisobQatori",
            "объектная модель, связанная с физической структурой базы данных",
        ),
    )
    add_text_block(
        doc,
        "3.3 DAO-слой и подключение к базе данных",
        base_paragraphs(
            "DAO-слой",
            "изолировать SQL-запросы от контроллеров и сервисов",
            "каждая предметная область имеет свой DAO-класс, а подключение к PostgreSQL выполняется через MaBaseUlanish с параметрами hotel.db.url, hotel.db.user и hotel.db.password",
            "единая точка доступа к данным, которую можно сопровождать и тестировать отдельно",
        ),
    )
    add_text_block(
        doc,
        "3.3.1 Работа с SQL-скриптом",
        [
            "Файл schema.sql используется для подготовки базы данных hotel_arm. В начале скрипта удаляются старые таблицы и функции, затем создается роль hotel_admin, таблицы предметной области, функции обработки данных и демонстрационные записи.",
            "После создания объектов скрипт назначает владельцем таблиц роль hotel_admin и выдает права на таблицы, последовательности и функции. Это необходимо для того, чтобы приложение могло подключаться к базе от имени технической роли и выполнять рабочие операции.",
            "Демонстрационные данные включают номера разных типов, гостей, активные бронирования, текущие проживания, завершенные проживания и услуги. Благодаря этому после выполнения SQL-скрипта приложение можно сразу открыть и показать основные сценарии на защите.",
        ],
    )
    add_text_block(
        doc,
        "3.4 Сервисный слой",
        base_paragraphs(
            "Сервисный слой",
            "собрать отдельные DAO-операции в полноценные пользовательские сценарии",
            "BronService отвечает за бронирование и проверку пересечения дат, TurarService — за заселение и выезд, HisobService — за подготовку строк счета, AdminProfileService — за управление профилем администратора",
            "центр бизнес-логики, не зависящий напрямую от визуальных компонентов JavaFX",
        ),
    )
    add_text_block(
        doc,
        "3.5 Контроллеры JavaFX",
        base_paragraphs(
            "Контроллеры JavaFX",
            "обрабатывать действия пользователя и связывать формы с сервисным слоем",
            "каждый экран имеет отдельный контроллер; контроллеры заполняют таблицы, читают поля ввода, вызывают сервисы и показывают сообщения об ошибках или успешных операциях",
            "интерактивный интерфейс, который поддерживает основные операции администратора",
        ),
    )
    add_text_block(
        doc,
        "3.5.1 Экран бронирования",
        [
            "Экран бронирования является одним из центральных экранов приложения. На нем администратор вводит данные гостя, выбирает даты заезда и выезда, указывает тип номера и запускает поиск свободных комнат. Результаты поиска отображаются в таблице, после чего можно оформить бронь.",
            "Особое значение имеет разделение активных бронирований и истории. Активные брони используются для дальнейшего заселения, а история позволяет просматривать выполненные или отмененные записи. Такая организация уменьшает визуальную перегрузку и делает рабочий сценарий понятным.",
            "Контроллер бронирования работает совместно с BronService, BandQilishDao, MehmonDao и XonaDao. Это позволяет обновлять данные гостя, создавать бронь, менять статус комнаты и сразу отображать результат в интерфейсе.",
        ],
    )
    add_text_block(
        doc,
        "3.5.2 Экран заселения",
        [
            "Экран заселения предназначен для перевода активной брони в фактическое проживание. Администратор выбирает бронь, проверяет данные гостя, при необходимости уточняет паспортные данные и выполняет заселение. После этого номер получает статус «занят».",
            "Дополнительно предусмотрена печать регистрационной карточки гостя. Это важно для гостиничной деятельности, так как регистрационная карточка фиксирует основные сведения о госте и номере.",
            "С точки зрения реализации заселение является составной операцией: обновляются данные гостя, создается запись проживания, меняется статус номера и обновляется статус бронирования. Поэтому эта логика вынесена в сервисный слой.",
        ],
    )
    add_text_block(
        doc,
        "3.5.3 Экран выезда и счета",
        [
            "Экран выезда и счета используется на завершающем этапе обслуживания гостя. Администратор выбирает активное проживание, формирует счет, проверяет строки начислений, выполняет расчет и оформляет выезд.",
            "В счет включаются стоимость проживания и дополнительные услуги. Для каждой строки указывается наименование, количество, цена и сумма. Итоговая сумма рассчитывается автоматически, что снижает риск арифметических ошибок.",
            "После оформления выезда запись проживания получает дату выезда и итоговую стоимость, а номер переводится в свободный статус. История выездов сохраняется и может использоваться для анализа предыдущих операций.",
        ],
    )
    add_text_block(
        doc,
        "3.6 Интернационализация и локализация",
        base_paragraphs(
            "Локализация интерфейса",
            "дать пользователю возможность переключать язык интерфейса без изменения логики приложения",
            "строки интерфейса вынесены в resource bundle, а TilOzgartiruvchi предоставляет доступ к актуальному языку и обновлению подписей",
            "поддержка русского и узбекского языков в рамках одного JavaFX-приложения",
        ),
    )
    add_text_block(
        doc,
        "3.7 Печать и экспорт документов",
        base_paragraphs(
            "Печать документов",
            "сформировать регистрационную карточку гостя и счет к оплате в понятном печатном виде",
            "утилита ChopEtish формирует предпросмотр A4-документа, поддерживает PrinterJob и экспорт в HTML-файл в папку exports",
            "практический инструмент для демонстрации завершенного гостиничного сценария",
        ),
    )
    add_text_block(
        doc,
        "3.8 Профиль администратора и безопасность пароля",
        [
            "Профиль администратора позволяет изменить логин, отображаемое имя, пароль и путь к фотографии. Эти сведения хранятся в таблице admin_profillar. Наличие отдельного профиля делает приложение более завершенным, так как учетные данные не остаются жестко заданными в коде.",
            "Пароль хранится не в открытом виде, а в форме хэша. Для проверки пароля используется утилита ParolHasher. Такой подход повышает безопасность по сравнению с хранением простого текста, даже если проект является учебным.",
            "Сервис AdminProfileService содержит операции получения текущего профиля, обновления публичных данных и изменения пароля. Контроллер профиля вызывает сервис и показывает пользователю результат операции.",
        ],
    )
    add_text_block(
        doc,
        "3.9 Контроль ошибок и уведомления пользователя",
        base_paragraphs(
            "Контроль ошибок",
            "сделать реакцию приложения на некорректные данные и проблемы подключения понятной для пользователя",
            "в проекте используются проверки ввода, исключения сервисного слоя и единые окна сообщений UiAlerts",
            "предсказуемое поведение интерфейса при типовых ошибках",
        ),
    )

    heading(doc, "4 Документация по проекту", 1)
    paragraph(doc, "Раздел содержит сведения, необходимые пользователю и разработчику для запуска и сопровождения приложения. Документация ориентирована на демонстрацию проекта в учебной среде и на дальнейшее развитие функциональности.")
    page_break(doc)
    add_text_block(
        doc,
        "4.1 Подготовка базы данных",
        [
            "Для запуска приложения необходимо установить PostgreSQL и создать базу данных hotel_arm. После создания базы следует открыть Query Tool в pgAdmin и выполнить файл schema.sql из корня проекта. Скрипт создает таблицы, функции, роль приложения и демонстрационные данные.",
            "Если ранее база уже создавалась, повторное выполнение schema.sql полностью пересоздаст таблицы. Это удобно для демонстрации, но важно помнить, что старые данные будут удалены. В рабочей системе для обновления схемы следовало бы использовать миграции, однако для курсового проекта полный DDL-скрипт является достаточным.",
            "После выполнения скрипта приложение подключается к базе с параметрами jdbc:postgresql://localhost:5432/hotel_arm, пользователь hotel_admin, пароль hotel2026. Эти параметры можно переопределить через системные свойства или переменные окружения.",
        ],
    )
    add_text_block(
        doc,
        "4.2 Запуск приложения через Maven",
        [
            "Проект запускается как Maven-проект. В IntelliJ IDEA необходимо открыть папку проекта, дождаться загрузки зависимостей и выполнить цель javafx:run в разделе Plugins -> javafx. Если команда mvn доступна в терминале, запуск выполняется командой mvn javafx:run.",
            "Главным launcher-классом является uz.hotel.arm.IshgaTushiruvchi. Не рекомендуется запускать напрямую HotelApp, так как в некоторых конфигурациях IDE это приводит к сообщению о недостающих JavaFX runtime components.",
            "Для проверки компиляции используется команда mvn clean compile, для запуска тестов — mvn test. В проекте подключен maven-surefire-plugin, который обеспечивает выполнение JUnit 5 тестов.",
        ],
    )
    add_text_block(
        doc,
        "4.3 Руководство пользователя: авторизация и главное окно",
        [
            "При запуске приложения открывается окно авторизации. Пользователь вводит логин и пароль администратора. Демонстрационные учетные данные после выполнения schema.sql: hotel_admin и hotel2026. Если данные корректны, открывается главное окно АРМ.",
            "Главное окно содержит боковую навигацию по разделам: номера, гости, бронирование, заселение, услуги, выезд и счет, профиль администратора. Такая структура соответствует основным операциям администратора гостиницы.",
            "В верхней части окна расположен переключатель языка. Он позволяет работать с интерфейсом на русском или узбекском языке. Переключение языка не меняет данные в базе и влияет только на отображаемые подписи интерфейса.",
        ],
    )
    add_text_block(
        doc,
        "4.4 Руководство пользователя: номера и гости",
        [
            "В разделе «Номера» администратор просматривает номерной фонд гостиницы. Доступны фильтрация по статусу и просмотр сведений о госте или броне, связанной с номером. Номер может иметь статусы свободен, забронирован или занят.",
            "В разделе «Гости» выполняется работа с клиентской базой. Администратор может добавить нового гостя, изменить данные существующего гостя, найти запись по ФИО, паспорту или телефону. При выборе гостя отображается связанная информация о проживании.",
            "Эти разделы являются базовыми для последующих операций. Бронирование, заселение и расчет счета используют данные гостей и номеров, поэтому корректность этих записей напрямую влияет на работу всей системы.",
        ],
    )
    add_text_block(
        doc,
        "4.5 Руководство пользователя: бронирование",
        [
            "Для оформления бронирования администратор заполняет данные гостя, выбирает даты заезда и выезда, указывает тип номера и нажимает кнопку поиска. Система отображает список свободных номеров, доступных в выбранный период.",
            "После выбора номера администратор нажимает кнопку бронирования. В базе создается запись band_qilishlar, а статус номера меняется на забронирован. Активная бронь отображается в соответствующей таблице и может быть использована при заселении.",
            "История бронирований позволяет просматривать ранее созданные записи и фильтровать их по статусу. Это помогает администратору отделять текущие рабочие задачи от завершенных или отмененных операций.",
        ],
    )
    add_text_block(
        doc,
        "4.6 Руководство пользователя: заселение",
        [
            "Раздел «Заселение» используется, когда гость прибыл в гостиницу. Администратор выбирает активную бронь, проверяет данные гостя и выполняет заселение. После операции создается запись проживания, а комната получает статус занят.",
            "Если гость пришел без предварительного бронирования, администратор может предварительно создать бронь или использовать доступные данные для оформления проживания. В учебной реализации основной сценарий строится вокруг активной брони.",
            "После заселения можно сформировать и распечатать регистрационную карточку гостя. Документ содержит сведения о госте, номере и периоде проживания.",
        ],
    )
    add_text_block(
        doc,
        "4.7 Руководство пользователя: услуги, выезд и счет",
        [
            "В разделе «Услуги» администратор управляет каталогом дополнительных услуг и добавляет услуги к активному проживанию. Каждая оказанная услуга содержит ссылку на проживание, ссылку на услугу и количество.",
            "В разделе «Выезд и счет» выбирается активное проживание и формируется счет. Система добавляет строку проживания и строки оказанных услуг. После проверки администратор оформляет выезд, а база данных рассчитывает итоговую сумму.",
            "Счет можно напечатать или экспортировать. Экспорт сохраняется в папку exports. Это удобно для демонстрации результата и для последующей передачи документа гостю.",
        ],
    )
    add_text_block(
        doc,
        "4.8 Руководство пользователя: профиль администратора",
        [
            "Раздел «Профиль администратора» позволяет изменить логин, отображаемое имя, путь к фотографии и пароль. При изменении пароля необходимо указать новый пароль, после чего он сохраняется в виде хэша.",
            "Профиль администратора делает приложение более реалистичным, поскольку данные учетной записи не остаются неизменными. Это особенно важно для системы, в которой пользователь выполняет операции с персональными и финансовыми данными.",
            "После изменения логина или пароля администратор должен использовать новые учетные данные при следующем входе в приложение. Если схема базы данных была пересоздана, демонстрационный профиль снова устанавливается значениями hotel_admin и hotel2026.",
        ],
    )

    heading(doc, "5 Тестирование", 1)
    paragraph(doc, "Тестирование направлено на проверку корректности ключевых сценариев: бронирования, заселения, расчета счета и проверки пароля. В проекте присутствуют unit-тесты JUnit 5 для сервисной логики и ручные сценарии проверки пользовательского интерфейса.")
    page_break(doc)
    add_table(
        doc,
        "Таблица 10 - Реализованные unit-тесты",
        ["Тестовый класс", "Проверяемый сценарий", "Ожидаемый результат"],
        [
            ["BronServiceTest", "Пересечение дат и создание брони", "Номер резервируется, статус меняется, ошибки обрабатываются"],
            ["TurarServiceTest", "Заселение и оформление выезда", "Создается проживание, возвращается расчетная сумма"],
            ["HisobServiceTest", "Подготовка строк счета", "Проживание и услуги объединяются в общий счет"],
            ["ParolHasherTest", "Проверка хэша пароля", "Корректный пароль принимается, неверный отклоняется"],
        ],
        [4.2, 6.2, 6.0],
    )
    page_break(doc)
    add_text_block(
        doc,
        "5.1 Тестирование бронирования",
        base_paragraphs(
            "Тестирование бронирования",
            "проверить корректность работы с датами, гостями и статусами номеров",
            "BronServiceTest проверяет пересечение дат, обновление существующего гостя, создание брони и ошибку при попытке забронировать уже занятый номер",
            "подтверждение корректной работы одного из главных бизнес-сценариев",
        ),
    )
    add_text_block(
        doc,
        "5.2 Тестирование заселения и выезда",
        base_paragraphs(
            "Тестирование заселения и выезда",
            "проверить переход от брони к проживанию и получение итоговой суммы",
            "TurarServiceTest использует тестовые DAO-заглушки и проверяет, что сервис возвращает обновленного гостя, выбранный номер, проживание и расчет выезда",
            "уверенность в согласованности операций жизненного цикла проживания",
        ),
    )
    add_text_block(
        doc,
        "5.3 Тестирование счета",
        base_paragraphs(
            "Тестирование счета",
            "убедиться, что строки проживания и услуг формируют корректную итоговую сумму",
            "HisobServiceTest проверяет объединение строк и вычисление суммы, а также обработку пустого списка строк",
            "корректный расчет данных для экрана «Выезд и счет»",
        ),
    )
    add_text_block(
        doc,
        "5.4 Тестирование паролей администратора",
        base_paragraphs(
            "Тестирование паролей",
            "проверить механизм хэширования и обратной проверки пароля",
            "ParolHasherTest проверяет новый формат хэша и совместимость со старым простым текстовым паролем",
            "более безопасная обработка учетных данных администратора",
        ),
    )
    add_text_block(
        doc,
        "5.5 Ручные сценарии проверки интерфейса",
        [
            "Ручная проверка интерфейса выполняется после подготовки базы данных и запуска приложения через Maven. Проверяется открытие окна авторизации, вход под демонстрационным администратором, переключение языка, открытие всех разделов и корректное отображение таблиц.",
            "Для проверки бронирования администратор выбирает даты, тип номера, выполняет поиск свободных номеров и создает бронь. Затем проверяется появление записи в активных бронированиях и изменение статуса номера.",
            "Для проверки заселения выбирается активная бронь, выполняется заселение и печать карточки гостя. Для проверки счета добавляется услуга к проживанию, формируется счет, выполняется выезд и просматривается история выездов.",
        ],
    )
    add_text_block(
        doc,
        "5.6 TestFX и дальнейшее развитие тестирования",
        [
            "Методические указания рекомендуют уделять внимание автоматизированному тестированию пользовательского интерфейса. В текущей версии проекта реализованы unit-тесты сервисной логики, а проверка интерфейса выполняется вручную по основным сценариям.",
            "Если потребуется строгое соответствие требованию автоматизированных UI-тестов, проект можно расширить библиотекой TestFX. Для этого следует добавить зависимость в pom.xml, создать тестовый запуск JavaFX-приложения и описать сценарии ввода данных, нажатия кнопок и проверки содержимого таблиц.",
            "Наиболее важными кандидатами для TestFX являются сценарии авторизации, поиска свободного номера, создания бронирования, заселения, добавления услуги и оформления выезда. Эти сценарии покрывают основной пользовательский путь администратора.",
        ],
    )
    add_text_block(
        doc,
        "5.7 Выводы по тестированию",
        [
            "Проведенное тестирование показывает, что ключевые сервисные операции приложения вынесены в отдельные классы и могут проверяться независимо от JavaFX-интерфейса. Это является преимуществом выбранной архитектуры, поскольку логика бронирования, заселения и расчета счета не привязана напрямую к визуальным элементам.",
            "Ручная проверка интерфейса дополняет unit-тесты и позволяет убедиться, что данные корректно отображаются в таблицах, кнопки вызывают нужные операции, а сообщения об ошибках понятны пользователю. Такой набор проверок достаточен для демонстрации работоспособности учебного проекта.",
            "Дальнейшее развитие тестирования может включать TestFX для автоматизации пользовательских сценариев, интеграционные тесты с тестовой PostgreSQL-базой и проверку печатных документов.",
        ],
    )

    heading(doc, "Заключение", 1)
    conclusion = [
        "В ходе выполнения курсовой работы было разработано настольное приложение «АРМ администратора гостиницы», предназначенное для автоматизации основных операций гостиничного администратора. Приложение реализует учет номеров, гостей, бронирований, проживаний, дополнительных услуг, расчет счетов, оформление выезда, печать документов и управление профилем администратора.",
        "На этапе анализа предметной области были выделены основные стейкхолдеры, бизнес-процессы и требования к системе. На этапе проектирования были построены логическая и физическая модели данных, определена архитектура приложения, описаны слои model, dao, service, controller и util, а также разработаны алгоритмы поиска свободного номера и расчета итоговой стоимости проживания.",
        "Программная реализация выполнена на Java 17 с использованием JavaFX, FXML, CSS, Maven, JDBC и PostgreSQL. База данных содержит таблицы предметной области, ограничения целостности, роль приложения и функции обработки данных. Пользовательский интерфейс поддерживает русский и узбекский языки и построен в виде современного dashboard-рабочего места.",
        "В результате получен работоспособный учебный программный продукт, который можно запустить через Maven, подготовив базу данных с помощью schema.sql. Проект демонстрирует применение технологий кроссплатформенной разработки, объектно-ориентированного программирования, реляционного моделирования данных и тестирования сервисной логики.",
    ]
    for t in conclusion:
        paragraph(doc, t)
    page_break(doc)
    add_text_block(
        doc,
        "Перспективы развития",
        [
            "В дальнейшем приложение может быть расширено модулем отчетности, более детальным аудитом операций через триггеры PostgreSQL, интеграционными тестами с тестовой базой данных и автоматизированными UI-тестами TestFX.",
            "Также возможно добавить роли нескольких пользователей, гибкое разграничение прав, календарную шахматку занятости номеров, экспорт отчетов в PDF и резервное копирование базы данных.",
            "С точки зрения интерфейса перспективным направлением является добавление более подробной аналитики: загрузка номерного фонда, популярность услуг, история оплат и динамика выездов.",
        ],
    )

    heading(doc, "Библиография", 1)
    refs = [
        "Минакова О. В. Технологии программирования: паттерны проектирования в реализации JavaFX приложений. Воронеж: ВГТУ, 2020.",
        "Блох Дж. Java. Эффективное программирование. Саратов: Профобразование, 2019.",
        "Вязовик Н. А. Программирование на Java. Москва: ИНТУИТ, 2021.",
        "Oracle. The Java Tutorials. URL: https://docs.oracle.com/javase/tutorial/",
        "OpenJFX Documentation. URL: https://openjfx.io/",
        "PostgreSQL Documentation. URL: https://www.postgresql.org/docs/",
        "Apache Maven Project. Maven Documentation. URL: https://maven.apache.org/guides/",
        "JUnit 5 User Guide. URL: https://junit.org/junit5/docs/current/user-guide/",
        "ГОСТ Р 2.105-2019. Единая система конструкторской документации. Общие требования к текстовым документам.",
        "Методические указания по выполнению курсовой работы по дисциплине «Разработка кроссплатформенных приложений». Муром, 2025.",
        "Требования к оформлению текстовой документации, разработанные на основе ГОСТ Р 2.105-2019.",
        "PostgreSQL JDBC Driver Documentation. URL: https://jdbc.postgresql.org/documentation/",
        "JavaFX FXML Introduction. URL: https://openjfx.io/javadoc/17/javafx.fxml/javafx/fxml/doc-files/introduction_to_fxml.html",
    ]
    for idx, ref in enumerate(refs, 1):
        p = doc.add_paragraph()
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.left_indent = Cm(1.25)
        p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE
        r = p.add_run(f"{idx}. {ref}")
        r.font.name = "Times New Roman"
        r.font.size = Pt(14)
    page_break(doc)

    heading(doc, "Приложение А", 1)
    paragraph(doc, "(справочное)", align=WD_ALIGN_PARAGRAPH.CENTER)
    paragraph(doc, "Исходный код программного проекта на GitHub", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True)
    paragraph(doc, "Исходный код приложения не приводится в печатном виде, так как программный код должен быть размещен в системе контроля версий. Ссылка на репозиторий будет добавлена после загрузки проекта на GitHub.")
    paragraph(doc, "Ссылка на GitHub-репозиторий: ________________________________________________", bold=True)
    paragraph(doc, "В репозитории должны быть размещены исходные файлы Maven-проекта, SQL-скрипт schema.sql, ресурсы JavaFX, файлы локализации, тесты и инструкция по запуску приложения.")

    doc.save(DOCX_PATH)


if __name__ == "__main__":
    build_report()
    print(DOCX_PATH)
