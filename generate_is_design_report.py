from pathlib import Path
import zlib
import urllib.request

from reportlab.graphics.shapes import Circle, Drawing, Ellipse, Line, Rect, String
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY, TA_LEFT, TA_RIGHT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm, mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    Image,
    PageBreak,
    Paragraph,
    Preformatted,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)


ROOT = Path("/Users/abdulla/Documents/Yangi kurs ishi")
OUTPUT = ROOT / "Проектирование ИС Арзимуротов А.М..pdf"
ASSET_DIR = ROOT / "is_report_assets"
PUML_DIR = ROOT / "planttext_is"

PHOTO_USE_CASE = ROOT / "photo_1_2026-05-21_18-47-08.jpg"
PHOTO_PROCESS_SEARCH = ROOT / "photo_5_2026-05-21_18-47-08.jpg"
PHOTO_PROCESS_BOOKING = ROOT / "photo_6_2026-05-21_18-47-08.jpg"
PHOTO_PROCESS_CHECKIN = ROOT / "photo_4_2026-05-21_18-47-08.jpg"

ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_"

PUML_SOURCES = {
    "01_use_case.puml": """
@startuml
left to right direction
skinparam shadowing false
skinparam roundcorner 18
actor "Администратор гостиницы" as Admin
usecase "Авторизоваться в системе" as UC1
usecase "Просмотреть статус номеров" as UC2
usecase "Найти свободный номер" as UC3
usecase "Зарегистрировать гостя" as UC4
usecase "Забронировать номер" as UC5
usecase "Выполнить заселение" as UC6
usecase "Распечатать карточку гостя" as UC7
usecase "Управлять услугами" as UC8
usecase "Добавить услугу к счету" as UC9
usecase "Сформировать счет и оформить выезд" as UC10
usecase "Сменить язык интерфейса" as UC11

Admin --> UC1
Admin --> UC2
Admin --> UC3
Admin --> UC4
Admin --> UC5
Admin --> UC6
Admin --> UC8
Admin --> UC9
Admin --> UC10
Admin --> UC11
UC6 --> UC7
UC5 --> UC3
UC10 --> UC9
@enduml
""".strip()
    + "\n",
    "02_architecture.puml": """
@startuml
left to right direction
skinparam shadowing false
skinparam componentStyle rectangle

actor "Администратор" as Admin
component "Форма авторизации" as Login
component "Главное окно" as Main
component "Модули приложения" as Modules
component "DAO-слой JDBC" as DAO
component "Функции БД" as DbFunctions
database "PostgreSQL hotel_arm" as DbCore

Admin --> Login
Login --> DbCore : аутентификация
Login --> Main : успешный вход
Main --> Modules
Modules --> DAO : SQL-запросы
DAO --> DbCore : CRUD и аудит
DAO --> DbFunctions : вызов server logic
DbFunctions --> DbCore
@enduml
""".strip()
    + "\n",
    "03_logical_model.puml": """
@startuml
left to right direction
skinparam linetype ortho
skinparam classAttributeIconSize 0
skinparam shadowing false
skinparam roundcorner 12
hide circle

entity "Гость" as Guest {
  * Идентификатор гостя
  --
  ФИО
  Паспортные данные
  Телефон
}

entity "Номер" as Room {
  * Идентификатор номера
  --
  Номер комнаты
  Тип номера
  Стоимость за сутки
  Статус
}

entity "Бронирование" as Booking {
  * Идентификатор бронирования
  --
  Дата начала
  Дата окончания
  Статус
}

entity "Проживание" as Stay {
  * Идентификатор проживания
  --
  Дата и время заезда
  Дата и время выезда
  Итоговая стоимость
}

entity "Услуга" as Service {
  * Идентификатор услуги
  --
  Название
  Стоимость
}

entity "Оказанная услуга" as ProvidedService {
  * Идентификатор записи
  --
  Количество
}

entity "Журнал аудита" as AuditLog {
  * Идентификатор записи
  --
  Таблица
  Операция
  Пользователь
  Время
  Описание
}

Guest ||--o{ Booking : оформляет
Room ||--o{ Booking : резервируется
Guest ||--o{ Stay : проживает
Room ||--o{ Stay : используется
Stay ||--o{ ProvidedService : включает
Service ||--o{ ProvidedService : содержит

note right of AuditLog
Техническая сущность,
фиксирующая действия
пользователя.
end note
@enduml
""".strip()
    + "\n",
    "04_physical_model.puml": """
@startuml
left to right direction
skinparam linetype ortho
skinparam classAttributeIconSize 0
skinparam shadowing false
hide circle

entity "mehmonlar" as mehmonlar {
  * id_guest : SERIAL <<PK>>
  --
  * fio : VARCHAR(255)
  * passport_data : VARCHAR(50) <<UNIQUE>>
  phone_number : VARCHAR(20)
}

entity "xonalar" as xonalar {
  * id_room : SERIAL <<PK>>
  --
  * room_number : INT <<UNIQUE>>
  * type : VARCHAR(50)
  * price_per_day : DECIMAL(10,2)
  * status : VARCHAR(20)
}

entity "band_qilishlar" as band_qilishlar {
  * id_booking : SERIAL <<PK>>
  --
  id_guest : INT <<FK>>
  id_room : INT <<FK>>
  * start_date : DATE
  * end_date : DATE
  * status : VARCHAR(20)
}

entity "turarlar" as turarlar {
  * id_stay : SERIAL <<PK>>
  --
  id_guest : INT <<FK>>
  id_room : INT <<FK>>
  * check_in_date : TIMESTAMP
  check_out_date : TIMESTAMP
  total_cost : DECIMAL(10,2)
}

entity "xizmatlar" as xizmatlar {
  * id_service : SERIAL <<PK>>
  --
  * service_name : VARCHAR(100)
  * price : DECIMAL(10,2)
}

entity "korsatilgan_xizmatlar" as korsatilgan_xizmatlar {
  * id_provided_service : SERIAL <<PK>>
  --
  id_stay : INT <<FK>>
  id_service : INT <<FK>>
  * quantity : INT
}

entity "audit_jurnal" as audit_jurnal {
  * id_audit : SERIAL <<PK>>
  --
  jadval_nomi : VARCHAR(50)
  amal : VARCHAR(20)
  foydalanuvchi : VARCHAR(50)
  vaqt : TIMESTAMP
  tavsif : TEXT
}

mehmonlar ||--o{ band_qilishlar
xonalar ||--o{ band_qilishlar
mehmonlar ||--o{ turarlar
xonalar ||--o{ turarlar
turarlar ||--o{ korsatilgan_xizmatlar
xizmatlar ||--o{ korsatilgan_xizmatlar

note bottom of band_qilishlar
CHECK (end_date > start_date)
FK -> ON DELETE SET NULL
end note

note bottom of korsatilgan_xizmatlar
CHECK (quantity > 0)
id_stay -> ON DELETE CASCADE
end note
@enduml
""".strip()
    + "\n",
    "05_application_classes.puml": """
@startuml
left to right direction
skinparam shadowing false
skinparam packageStyle rectangle
skinparam classAttributeIconSize 0
hide empty members

package "uz.hotel.arm" {
  class HotelApp
  class IshgaTushiruvchi
}

package "controller" {
  class KirishController
  class BoshController
  class XonalarController
  class MehmonlarController
  class BandQilishController
  class TurarController
  class XizmatlarController
  class HisobController
}

package "dao" {
  abstract class AsosiyDao
  class XonaDao
  class MehmonDao
  class BandQilishDao
  class TurarDao
  class XizmatDao
  class KorsatilganXizmatDao
}

package "model" {
  class Xona
  class Mehmon
  class BandQilish
  class Turar
  class Xizmat
  class KorsatilganXizmat
  class HisobQatori
}

package "util" {
  class MaBaseUlanish
  class TilOzgartiruvchi
  class ChopEtish
}

HotelApp ..> KirishController : загружает FXML
HotelApp ..> BoshController : загружает FXML
BoshController ..> XonalarController
BoshController ..> MehmonlarController
BoshController ..> BandQilishController
BoshController ..> TurarController
BoshController ..> XizmatlarController
BoshController ..> HisobController

KirishController ..> MaBaseUlanish
KirishController ..> TilOzgartiruvchi
XonalarController ..> XonaDao
MehmonlarController ..> MehmonDao
BandQilishController ..> XonaDao
BandQilishController ..> MehmonDao
BandQilishController ..> BandQilishDao
TurarController ..> BandQilishDao
TurarController ..> MehmonDao
TurarController ..> XonaDao
TurarController ..> TurarDao
TurarController ..> ChopEtish
XizmatlarController ..> XizmatDao
XizmatlarController ..> TurarDao
XizmatlarController ..> KorsatilganXizmatDao
HisobController ..> TurarDao
HisobController ..> KorsatilganXizmatDao
HisobController ..> ChopEtish

AsosiyDao <|-- XonaDao
AsosiyDao <|-- MehmonDao
AsosiyDao <|-- BandQilishDao
AsosiyDao <|-- TurarDao
AsosiyDao <|-- XizmatDao
AsosiyDao <|-- KorsatilganXizmatDao

XonaDao ..> Xona
MehmonDao ..> Mehmon
BandQilishDao ..> BandQilish
TurarDao ..> Turar
TurarDao ..> HisobQatori
XizmatDao ..> Xizmat
KorsatilganXizmatDao ..> HisobQatori
AsosiyDao ..> MaBaseUlanish
@enduml
""".strip()
    + "\n",
}


def register_fonts() -> None:
    fonts = {
        "TimesNewRoman": "/System/Library/Fonts/Supplemental/Times New Roman.ttf",
        "TimesNewRoman-Bold": "/System/Library/Fonts/Supplemental/Times New Roman Bold.ttf",
        "TimesNewRoman-Italic": "/System/Library/Fonts/Supplemental/Times New Roman Italic.ttf",
        "TimesNewRoman-BoldItalic": "/System/Library/Fonts/Supplemental/Times New Roman Bold Italic.ttf",
    }
    for name, path in fonts.items():
        pdfmetrics.registerFont(TTFont(name, path))


def page_number(canvas, doc) -> None:
    if doc.page > 1:
        canvas.setFont("TimesNewRoman", 12)
        canvas.drawCentredString(A4[0] / 2, 12 * mm, str(doc.page))


def build_styles():
    styles = getSampleStyleSheet()
    styles.add(
        ParagraphStyle(
            name="BodyTNR",
            parent=styles["BodyText"],
            fontName="TimesNewRoman",
            fontSize=14,
            leading=21,
            alignment=TA_JUSTIFY,
            firstLineIndent=1.25 * cm,
            spaceAfter=6,
            textColor=colors.black,
        )
    )
    styles.add(
        ParagraphStyle(
            name="SectionTNR",
            parent=styles["Heading1"],
            fontName="TimesNewRoman-Bold",
            fontSize=14,
            leading=21,
            alignment=TA_CENTER,
            spaceBefore=8,
            spaceAfter=10,
            textColor=colors.black,
        )
    )
    styles.add(
        ParagraphStyle(
            name="SubsectionTNR",
            parent=styles["Heading2"],
            fontName="TimesNewRoman-Bold",
            fontSize=14,
            leading=21,
            alignment=TA_JUSTIFY,
            firstLineIndent=0,
            spaceBefore=6,
            spaceAfter=6,
        )
    )
    styles.add(
        ParagraphStyle(
            name="CenterTNR",
            parent=styles["BodyText"],
            fontName="TimesNewRoman",
            fontSize=14,
            leading=21,
            alignment=TA_CENTER,
            spaceAfter=6,
        )
    )
    styles.add(
        ParagraphStyle(
            name="RightTNR",
            parent=styles["BodyText"],
            fontName="TimesNewRoman",
            fontSize=14,
            leading=21,
            alignment=TA_RIGHT,
            spaceAfter=6,
        )
    )
    styles.add(
        ParagraphStyle(
            name="CaptionTNR",
            parent=styles["BodyText"],
            fontName="TimesNewRoman",
            fontSize=12,
            leading=16,
            alignment=TA_CENTER,
            spaceBefore=4,
            spaceAfter=10,
            firstLineIndent=0,
        )
    )
    styles.add(
        ParagraphStyle(
            name="SmallTNR",
            parent=styles["BodyText"],
            fontName="TimesNewRoman",
            fontSize=11,
            leading=14,
            alignment=TA_JUSTIFY,
            firstLineIndent=0,
            spaceAfter=2,
        )
    )
    styles.add(
        ParagraphStyle(
            name="CodeTNR",
            parent=styles["Code"],
            fontName="TimesNewRoman",
            fontSize=11,
            leading=14,
            leftIndent=0.4 * cm,
            rightIndent=0.2 * cm,
            spaceBefore=4,
            spaceAfter=6,
        )
    )
    styles.add(
        ParagraphStyle(
            name="TitleLarge",
            parent=styles["Title"],
            fontName="TimesNewRoman-Bold",
            fontSize=16,
            leading=24,
            alignment=TA_CENTER,
            spaceAfter=8,
        )
    )
    styles.add(
        ParagraphStyle(
            name="ContentsTNR",
            parent=styles["BodyText"],
            fontName="TimesNewRoman",
            fontSize=14,
            leading=21,
            alignment=TA_LEFT,
            firstLineIndent=0,
            leftIndent=0.5 * cm,
            spaceAfter=2,
        )
    )
    return styles


def p(text: str, style) -> Paragraph:
    return Paragraph(text, style)


def code_block(text: str, style) -> Preformatted:
    return Preformatted(text.strip("\n"), style)


def table_style() -> TableStyle:
    return TableStyle(
        [
            ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#DCE6F1")),
            ("TEXTCOLOR", (0, 0), (-1, 0), colors.black),
            ("FONTNAME", (0, 0), (-1, 0), "TimesNewRoman-Bold"),
            ("FONTNAME", (0, 1), (-1, -1), "TimesNewRoman"),
            ("FONTSIZE", (0, 0), (-1, -1), 10.5),
            ("LEADING", (0, 0), (-1, -1), 13),
            ("GRID", (0, 0), (-1, -1), 0.6, colors.black),
            ("VALIGN", (0, 0), (-1, -1), "TOP"),
            ("ALIGN", (0, 0), (-1, 0), "CENTER"),
            ("LEFTPADDING", (0, 0), (-1, -1), 6),
            ("RIGHTPADDING", (0, 0), (-1, -1), 6),
            ("TOPPADDING", (0, 0), (-1, -1), 5),
            ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
        ]
    )


def make_table(data, col_widths):
    tbl = Table(data, colWidths=col_widths, repeatRows=1)
    tbl.setStyle(table_style())
    return tbl


def write_puml_sources() -> None:
    PUML_DIR.mkdir(exist_ok=True)
    for filename, source in PUML_SOURCES.items():
        (PUML_DIR / filename).write_text(source, encoding="utf-8")


def encode_plantuml(data: bytes) -> str:
    result = []
    for i in range(0, len(data), 3):
        b1 = data[i]
        b2 = data[i + 1] if i + 1 < len(data) else 0
        b3 = data[i + 2] if i + 2 < len(data) else 0
        c1 = b1 >> 2
        c2 = ((b1 & 0x3) << 4) | (b2 >> 4)
        c3 = ((b2 & 0xF) << 2) | (b3 >> 6)
        c4 = b3 & 0x3F
        result.extend((ALPHABET[c1], ALPHABET[c2], ALPHABET[c3], ALPHABET[c4]))
    return "".join(result)


def render_plantuml_png(stem: str, source: str) -> Path:
    ASSET_DIR.mkdir(exist_ok=True)
    out_path = ASSET_DIR / f"{stem}.png"
    compressed = zlib.compress(source.encode("utf-8"))[2:-4]
    encoded = encode_plantuml(compressed)
    url = f"https://www.plantuml.com/plantuml/png/{encoded}"
    req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    content = urllib.request.urlopen(req, timeout=40).read()
    out_path.write_bytes(content)
    return out_path


def prepare_diagrams() -> dict[str, Path]:
    write_puml_sources()
    rendered = {}
    for filename, source in PUML_SOURCES.items():
        stem = Path(filename).stem
        rendered[stem] = render_plantuml_png(stem, source)
    return rendered


def scaled_image(path: Path, max_width_cm: float, max_height_cm: float) -> Image:
    img = Image(str(path))
    img._restrictSize(max_width_cm * cm, max_height_cm * cm)
    return img


def login_mockup() -> Drawing:
    d = Drawing(430, 250)
    d.add(Rect(0, 0, 430, 250, strokeColor=colors.HexColor("#A5B4FC"), fillColor=colors.HexColor("#EEF2FF")))
    d.add(Rect(100, 28, 230, 180, strokeColor=colors.HexColor("#CBD5E1"), fillColor=colors.white, rx=10, ry=10))
    d.add(String(182, 185, "Авторизация", fontName="TimesNewRoman-Bold", fontSize=15))
    d.add(String(122, 155, "Имя пользователя", fontName="TimesNewRoman", fontSize=11))
    d.add(Rect(120, 136, 190, 18, strokeColor=colors.HexColor("#94A3B8"), fillColor=colors.white))
    d.add(String(122, 108, "Пароль", fontName="TimesNewRoman", fontSize=11))
    d.add(Rect(120, 89, 190, 18, strokeColor=colors.HexColor("#94A3B8"), fillColor=colors.white))
    d.add(Rect(160, 52, 110, 24, strokeColor=colors.HexColor("#1D4ED8"), fillColor=colors.HexColor("#60A5FA"), rx=6, ry=6))
    d.add(String(192, 59, "Войти", fontName="TimesNewRoman-Bold", fontSize=12, fillColor=colors.white))
    d.add(String(130, 34, "База: jdbc:postgresql://localhost:5432/hotel_arm", fontName="TimesNewRoman", fontSize=8))
    return d


def dashboard_mockup() -> Drawing:
    d = Drawing(470, 270)
    d.add(Rect(0, 0, 470, 270, strokeColor=colors.HexColor("#CBD5E1"), fillColor=colors.HexColor("#F8FAFC")))
    d.add(Rect(0, 0, 95, 270, strokeColor=colors.HexColor("#1E3A8A"), fillColor=colors.HexColor("#1E3A8A")))
    d.add(Rect(95, 235, 375, 35, strokeColor=colors.HexColor("#CBD5E1"), fillColor=colors.white))
    d.add(String(12, 246, "АРМ", fontName="TimesNewRoman-Bold", fontSize=16, fillColor=colors.white))
    menu = ["Номера", "Гости", "Бронирование", "Заселение", "Услуги", "Выезд"]
    y = 205
    for item in menu:
        d.add(Rect(10, y, 75, 18, strokeColor=None, fillColor=colors.HexColor("#3B82F6"), rx=4, ry=4))
        d.add(String(18, y + 5, item, fontName="TimesNewRoman", fontSize=10, fillColor=colors.white))
        y -= 28
    d.add(String(112, 247, "Текущий раздел", fontName="TimesNewRoman-Bold", fontSize=13))
    d.add(Rect(112, 175, 330, 45, strokeColor=colors.HexColor("#CBD5E1"), fillColor=colors.white, rx=6, ry=6))
    d.add(String(125, 200, "Панель фильтрации / форма ввода", fontName="TimesNewRoman", fontSize=11))
    d.add(Rect(112, 30, 330, 132, strokeColor=colors.HexColor("#CBD5E1"), fillColor=colors.white, rx=6, ry=6))
    d.add(String(125, 140, "Таблица данных", fontName="TimesNewRoman-Bold", fontSize=12))
    for x in (112, 205, 298, 391):
        d.add(Line(x, 45, x, 125, strokeColor=colors.HexColor("#E2E8F0")))
    for yy in (60, 80, 100, 120):
        d.add(Line(112, yy, 442, yy, strokeColor=colors.HexColor("#E2E8F0")))
    return d


def title_page(styles):
    flow = []
    flow.append(
        p(
            "Муромский институт (филиал) федерального государственного бюджетного "
            "образовательного учреждения высшего образования «Владимирский государственный "
            "университет имени Александра Григорьевича и Николая Григорьевича Столетовых»",
            styles["CenterTNR"],
        )
    )
    flow.append(p("Факультет информационных технологий и радиоэлектроники", styles["CenterTNR"]))
    flow.append(p("Кафедра программной инженерии", styles["CenterTNR"]))
    flow.append(Spacer(1, 1.8 * cm))
    flow.append(p("ОТЧЕТ", styles["TitleLarge"]))
    flow.append(p("по разделу «Проектирование информационной системы»", styles["TitleLarge"]))
    flow.append(
        p(
            "к курсовой работе по дисциплине «Разработка кроссплатформенных приложений»",
            styles["CenterTNR"],
        )
    )
    flow.append(Spacer(1, 0.8 * cm))
    flow.append(p("Тема проекта: «АРМ администратора гостиницы»", styles["SubsectionTNR"]))
    flow.append(
        p(
            "В документе отражены анализ технического задания, архитектура приложения, "
            "моделирование базы данных, проектирование интерфейса и руководство программиста "
            "для реализации настольной информационной системы на JavaFX и PostgreSQL.",
            styles["BodyTNR"],
        )
    )
    flow.append(Spacer(1, 1.4 * cm))
    flow.append(p("Выполнил: студент гр. ПИН-123 Арзимуротов А.М.", styles["RightTNR"]))
    flow.append(p("Проверил: ________________________________", styles["RightTNR"]))
    flow.append(Spacer(1, 3.6 * cm))
    flow.append(p("Муром, 2026", styles["CenterTNR"]))
    flow.append(PageBreak())
    return flow


def contents_page(styles):
    items = [
        "Введение",
        "1. Анализ технического задания",
        "1.1. Общая характеристика предметной области",
        "1.2. Стейкхолдеры и ключевой пользователь",
        "1.3. Ключевые сущности предметной области",
        "1.4. Основные бизнес-процессы",
        "1.5. Проблемы текущей организации работы",
        "2. Разработка алгоритмов",
        "2.1. Архитектура приложения",
        "2.2. Моделирование базы данных",
        "2.3. Проектирование пользовательского интерфейса",
        "2.4. Диаграмма классов приложения",
        "3. Руководство программиста",
        "3.1. Используемые технологии и инструменты",
        "3.2. Структура Maven-проекта и пакетов",
        "3.3. Аутентификация через механизмы СУБД",
        "3.4. Вызов функций базы данных из Java",
        "3.5. Контроль ошибок и журналирование действий",
        "3.6. Аудит операций с данными",
        "3.7. Интернационализация и локализация",
        "3.8. Пользовательский интерфейс на JavaFX",
        "3.9. Иллюстрации основных окон",
        "Заключение",
        "Приложение А. DDL-скрипты и функции БД",
        "Приложение Б. Примеры файлов локализации",
    ]
    flow = [p("Содержание", styles["SectionTNR"])]
    for item in items:
        flow.append(p(item, styles["ContentsTNR"]))
    flow.append(PageBreak())
    return flow


def intro_section(styles):
    flow = [p("Введение", styles["SectionTNR"])]
    flow.append(
        p(
            "Гостиничный бизнес относится к тем областям, в которых скорость обслуживания, "
            "точность учета и прозрачность расчетов напрямую влияют на удовлетворенность клиента "
            "и финансовый результат организации. При ручном ведении журналов заселения, бронирований "
            "и дополнительных услуг возрастает риск ошибок при поиске свободных номеров, оформлении "
            "документов и вычислении стоимости проживания.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "Актуальность разработки приложения «АРМ администратора гостиницы» связана с необходимостью "
            "автоматизировать основные операции администратора: авторизацию, поиск свободных номеров, "
            "регистрацию гостей, бронирование, заселение, добавление услуг и оформление выезда. "
            "Выбранный стек технологий Java 17, JavaFX, JDBC и PostgreSQL позволяет реализовать "
            "настольную информационную систему с централизованным хранением данных и единым пользовательским интерфейсом.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "Целью работы является проектирование и описание информационной системы для автоматизации "
            "деятельности администратора гостиницы. Для достижения цели решаются следующие задачи: "
            "проанализировать предметную область, выделить стейкхолдеров и ключевые сущности, "
            "спроектировать архитектуру приложения и базу данных, описать пользовательский интерфейс, "
            "а также оформить руководство программиста по структуре проекта и ключевым механизмам реализации.",
            styles["BodyTNR"],
        )
    )
    return flow


def section1(styles, diagrams):
    flow = [p("1. Анализ технического задания", styles["SectionTNR"])]
    flow.append(p("1.1. Общая характеристика предметной области", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Предметной областью курсового проекта является деятельность администратора гостиницы. "
            "Гостиница предоставляет клиентам услуги временного проживания в номерах различных категорий: "
            "одноместных, двухместных, многоместных, полулюкс и люкс. Помимо размещения клиентам предлагаются "
            "дополнительные услуги, например питание, стирка одежды, пользование сейфом или трансфер.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "Основные процессы гостиницы включают предварительное бронирование, регистрацию гостей, "
            "заселение, учет оказанных услуг, формирование счета и оформление выезда. Особенностью данной "
            "системы является то, что стоимость номера устанавливается за весь номер в сутки, а не за одного "
            "человека, поэтому при расчете нужно учитывать тип номера и длительность проживания.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "Современные требования к сервису предполагают быстрый поиск свободного номера по датам и параметрам, "
            "исключение двойного бронирования, корректный расчет стоимости проживания и возможность быстрого доступа "
            "к архивной информации о гостях. Именно поэтому автоматизация деятельности администратора является "
            "экономически и организационно оправданной.",
            styles["BodyTNR"],
        )
    )

    flow.append(p("1.2. Стейкхолдеры и обоснование выбора ключевого пользователя", styles["SubsectionTNR"]))
    stakeholder_rows = [
        [
            p("Стейкхолдер", styles["SmallTNR"]),
            p("Роль", styles["SmallTNR"]),
            p("Интересы, проблемы и ожидания", styles["SmallTNR"]),
        ],
        [
            p("Администратор гостиницы", styles["SmallTNR"]),
            p("Основной пользователь системы, который взаимодействует с клиентом и оформляет все операции.", styles["SmallTNR"]),
            p(
                "Нуждается в быстром доступе к информации о свободных номерах, гостях и услугах; "
                "испытывает сложности при ручном поиске номеров и расчете стоимости; ожидает удобный интерфейс, "
                "автоматический поиск свободных номеров и снижение количества ошибок.",
                styles["SmallTNR"],
            ),
        ],
        [
            p("Гость", styles["SmallTNR"]),
            p("Внешний участник, получающий услуги гостиницы.", styles["SmallTNR"]),
            p(
                "Ожидает быструю регистрацию, корректный счет и понятный процесс бронирования. "
                "Напрямую не работает с приложением, но получает результат его функционирования.",
                styles["SmallTNR"],
            ),
        ],
        [
            p("Директор / владелец", styles["SmallTNR"]),
            p("Заинтересован в контроле загрузки гостиницы и выручки.", styles["SmallTNR"]),
            p(
                "Нуждается в достоверных данных о работе гостиницы, однако в рамках проекта для него "
                "не создается отдельный пользовательский интерфейс. Интересы владельца реализуются косвенно "
                "через точность учета и возможность анализа данных в БД.",
                styles["SmallTNR"],
            ),
        ],
    ]
    flow.append(make_table(stakeholder_rows, [3.4 * cm, 4.0 * cm, 9.1 * cm]))
    flow.append(
        p(
            "Ключевым пользователем системы выбран именно администратор гостиницы, поскольку он выполняет "
            "основной набор прикладных операций, связанных с поиском номеров, регистрацией гостей, бронированием, "
            "заселением и оформлением выезда. Остальные стейкхолдеры либо взаимодействуют с системой косвенно, "
            "либо используют данные на уровне СУБД без отдельного интерфейса.",
            styles["BodyTNR"],
        )
    )
    if diagrams.get("01_use_case"):
        flow.append(Spacer(1, 0.1 * cm))
        flow.append(scaled_image(diagrams["01_use_case"], 15.8, 9.5))
        flow.append(p("Рисунок 1 - Диаграмма вариантов использования для администратора гостиницы", styles["CaptionTNR"]))

    flow.append(p("1.3. Ключевые сущности предметной области", styles["SubsectionTNR"]))
    entity_rows = [
        [p("Сущность", styles["SmallTNR"]), p("Основные атрибуты", styles["SmallTNR"]), p("Назначение", styles["SmallTNR"])],
        [p("Гость", styles["SmallTNR"]), p("ФИО, паспортные данные, телефон", styles["SmallTNR"]), p("Хранение персональных данных клиента для регистрации, бронирования и печати документов.", styles["SmallTNR"])],
        [p("Номер", styles["SmallTNR"]), p("Номер комнаты, тип, цена за сутки, статус", styles["SmallTNR"]), p("Описание номерного фонда и его текущего состояния.", styles["SmallTNR"])],
        [p("Бронирование", styles["SmallTNR"]), p("Гость, номер, даты, статус", styles["SmallTNR"]), p("Фиксация факта резервирования номера на определенные даты.", styles["SmallTNR"])],
        [p("Проживание", styles["SmallTNR"]), p("Гость, номер, время заезда и выезда, итоговая сумма", styles["SmallTNR"]), p("Учет фактического проживания клиента в гостинице.", styles["SmallTNR"])],
        [p("Услуга", styles["SmallTNR"]), p("Название услуги, стоимость", styles["SmallTNR"]), p("Справочник дополнительных услуг гостиницы.", styles["SmallTNR"])],
        [p("Оказанная услуга", styles["SmallTNR"]), p("Проживание, услуга, количество", styles["SmallTNR"]), p("Связь проживания с оказанными платными услугами.", styles["SmallTNR"])],
        [p("Журнал аудита", styles["SmallTNR"]), p("Таблица, операция, пользователь, время, описание", styles["SmallTNR"]), p("Фиксация изменений данных для контроля действий пользователя.", styles["SmallTNR"])],
    ]
    flow.append(make_table(entity_rows, [3.4 * cm, 5.4 * cm, 7.7 * cm]))
    flow.append(
        p(
            "Перечисленные сущности легли в основу логической ER-модели и физической схемы базы данных. "
            "Такой набор объектов полностью покрывает функции администратора и обеспечивает возможность "
            "дальнейшего расширения системы без нарушения целостности данных.",
            styles["BodyTNR"],
        )
    )

    flow.append(p("1.4. Основные бизнес-процессы", styles["SubsectionTNR"]))
    flow.append(
        p(
            "В проекте автоматизируются четыре ключевых бизнес-процесса: поиск свободного номера, "
            "оформление бронирования, заселение гостя и оформление выезда с расчетом итогового счета. "
            "Для каждого процесса определены цель, входные и выходные данные, а также последовательность шагов.",
            styles["BodyTNR"],
        )
    )

    process_rows = [
        [p("Процесс", styles["SmallTNR"]), p("Цель, вход и выход", styles["SmallTNR"]), p("Основные шаги", styles["SmallTNR"])],
        [
            p("Поиск свободного номера", styles["SmallTNR"]),
            p(
                "Цель - подобрать номер по датам и типу. Вход: дата заезда, дата выезда, тип номера. "
                "Выход: список доступных номеров.",
                styles["SmallTNR"],
            ),
            p(
                "1) Администратор вводит даты и тип номера. 2) Приложение вызывает функцию "
                "bosh_xona_topish(). 3) Из результата исключаются пересекающиеся брони и активные проживания. "
                "4) Пользователь получает список свободных вариантов.",
                styles["SmallTNR"],
            ),
        ],
        [
            p("Бронирование номера", styles["SmallTNR"]),
            p(
                "Цель - оформить резервирование номера. Вход: данные гостя, выбранный номер, даты. "
                "Выход: запись в таблице бронирований и обновленный статус номера.",
                styles["SmallTNR"],
            ),
            p(
                "1) Проверяется корректность дат. 2) Ищется гость по паспорту, при отсутствии создается новый. "
                "3) Выполняется проверка доступности номера. 4) Создается запись в band_qilishlar. "
                "5) Статус номера переводится в состояние «забронирован».",
                styles["SmallTNR"],
            ),
        ],
        [
            p("Заселение гостя", styles["SmallTNR"]),
            p(
                "Цель - перевести бронь в реальное проживание. Вход: активная бронь и актуальные данные гостя. "
                "Выход: запись в turarlar, статус номера «занят», возможность печати карточки.",
                styles["SmallTNR"],
            ),
            p(
                "1) Администратор выбирает активную бронь. 2) Проверяются и при необходимости уточняются "
                "паспортные данные. 3) Создается запись о проживании. 4) Статус номера меняется на «занят». "
                "5) Статус брони меняется на «выполнено». 6) Печатается регистрационная карточка.",
                styles["SmallTNR"],
            ),
        ],
        [
            p("Оформление выезда и счета", styles["SmallTNR"]),
            p(
                "Цель - рассчитать итоговую сумму и завершить проживание. Вход: активное проживание и набор услуг. "
                "Выход: итоговый счет, время выезда, освобожденный номер.",
                styles["SmallTNR"],
            ),
            p(
                "1) Выбирается активное проживание. 2) При необходимости добавляются дополнительные услуги. "
                "3) Вызывается функция chiqish_rasmiylashtirish(). 4) В БД фиксируются итоговая стоимость "
                "и время выезда. 5) Статус номера переводится в «свободен». 6) Счет можно распечатать.",
                styles["SmallTNR"],
            ),
        ],
    ]
    flow.append(make_table(process_rows, [3.3 * cm, 5.3 * cm, 7.9 * cm]))

    for path, caption in [
        (PHOTO_PROCESS_SEARCH, "Рисунок 2 - Блок-схема алгоритма поиска свободного номера"),
        (PHOTO_PROCESS_BOOKING, "Рисунок 3 - Блок-схема алгоритма бронирования номера"),
        (PHOTO_PROCESS_CHECKIN, "Рисунок 4 - Блок-схема алгоритма регистрации и заселения гостя"),
    ]:
        if path.exists():
            flow.append(scaled_image(path, 9.5, 15.5))
            flow.append(p(caption, styles["CaptionTNR"]))

    flow.append(p("1.5. Проблемы текущей организации работы", styles["SubsectionTNR"]))
    problems = [
        "ручной поиск свободных номеров затягивает обслуживание клиента и не защищает от двойного бронирования;",
        "повторный ввод сведений о гостях приводит к дублированию данных и ошибкам в паспортных данных;",
        "расчет стоимости проживания и услуг вручную повышает риск финансовых ошибок;",
        "без централизованной БД сложно быстро получить историю проживания клиента и проанализировать загрузку гостиницы;",
        "отсутствие механизма аудита затрудняет контроль выполненных действий и поиск причины ошибки.",
    ]
    for item in problems:
        flow.append(p(f"• {item}", styles["BodyTNR"]))
    flow.append(
        p(
            "Таким образом, автоматизация работы администратора гостиницы позволяет сократить время обработки заявки, "
            "исключить дублирование данных, повысить точность расчетов и обеспечить централизованный контроль над "
            "операциями с данными. Это создает основу для устойчивой работы всей информационной системы.",
            styles["BodyTNR"],
        )
    )
    return flow


def section2(styles, diagrams):
    flow = [p("2. Разработка алгоритмов", styles["SectionTNR"])]
    flow.append(p("2.1. Архитектура приложения", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Разрабатываемая система имеет клиент-серверную архитектуру. На стороне клиента расположено "
            "настольное приложение на JavaFX, которое отвечает за отображение форм, ввод данных пользователем "
            "и передачу команд в слой доступа к данным. На стороне сервера используется PostgreSQL, где "
            "хранятся таблицы предметной области, учетная запись hotel_admin и функции обработки данных.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "Логическая последовательность работы выглядит следующим образом: пользователь вводит логин и пароль "
            "в форме авторизации, приложение пытается установить JDBC-соединение, после успешного входа "
            "открывает главное окно и через DAO-слой выполняет SQL-запросы и вызовы функций базы данных. "
            "Такой подход концентрирует данные в одном месте и упрощает сопровождение настольного клиента.",
            styles["BodyTNR"],
        )
    )
    if diagrams.get("02_architecture"):
        flow.append(scaled_image(diagrams["02_architecture"], 16.0, 8.8))
        flow.append(p("Рисунок 5 - Архитектура взаимодействия JavaFX-клиента и PostgreSQL", styles["CaptionTNR"]))
    flow.append(
        p(
            "Выбранная архитектура обеспечивает достаточный уровень безопасности за счет аутентификации "
            "средствами СУБД, уменьшает вероятность рассинхронизации данных и хорошо соответствует учебному "
            "проекту, в котором основным пользователем является администратор гостиницы.",
            styles["BodyTNR"],
        )
    )

    flow.append(p("2.2. Моделирование базы данных", styles["SubsectionTNR"]))
    flow.append(p("2.2.1. ER-диаграмма (логическая модель)", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Логическая модель данных включает сущности «Гость», «Номер», «Бронирование», «Проживание», "
            "«Услуга», «Оказанная услуга» и техническую сущность «Журнал аудита». Связи между сущностями "
            "имеют типы 1:N и M:N, причем связь между проживанием и услугами реализована через отдельную "
            "ассоциативную сущность. Модель нормализована и исключает избыточное хранение информации.",
            styles["BodyTNR"],
        )
    )
    if diagrams.get("03_logical_model"):
        flow.append(scaled_image(diagrams["03_logical_model"], 16.0, 10.0))
        flow.append(p("Рисунок 6 - Логическая модель данных системы", styles["CaptionTNR"]))

    flow.append(p("2.2.2. Физическая схема БД", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Физическая модель реализована в PostgreSQL и описана в файле schema.sql. В ней используются таблицы "
            "mehmonlar, xonalar, band_qilishlar, turarlar, xizmatlar, korsatilgan_xizmatlar и audit_jurnal. "
            "Для идентификаторов выбран тип SERIAL, для дат бронирования - DATE, для отметок времени - TIMESTAMP, "
            "для денежных значений - DECIMAL(10,2). Ограничения PRIMARY KEY, FOREIGN KEY, UNIQUE и CHECK "
            "обеспечивают целостность данных.",
            styles["BodyTNR"],
        )
    )
    if diagrams.get("04_physical_model"):
        flow.append(scaled_image(diagrams["04_physical_model"], 16.0, 10.0))
        flow.append(p("Рисунок 7 - Физическая схема базы данных PostgreSQL", styles["CaptionTNR"]))
    flow.append(
        p(
            "Отдельного внимания заслуживает таблица audit_jurnal. В методических указаниях аудит допускается "
            "реализовывать триггерами, однако в текущем проекте аналогичный эффект достигается на прикладном уровне: "
            "базовый DAO-класс добавляет запись в audit_jurnal внутри той же транзакции, в которой выполняется бизнес-операция.",
            styles["BodyTNR"],
        )
    )

    flow.append(p("2.2.3. Хранимые функции и серверная логика", styles["SubsectionTNR"]))
    server_logic_rows = [
        [p("Объект БД", styles["SmallTNR"]), p("Назначение", styles["SmallTNR"]), p("Параметры и результат", styles["SmallTNR"])],
        [
            p("bosh_xona_topish()", styles["SmallTNR"]),
            p("Возвращает список свободных номеров нужного типа на заданный период.", styles["SmallTNR"]),
            p("Вход: дата начала, дата окончания, тип номера. Выход: id_room, room_number, type, price_per_day.", styles["SmallTNR"]),
        ],
        [
            p("chiqish_rasmiylashtirish()", styles["SmallTNR"]),
            p("Вычисляет итоговую стоимость проживания, фиксирует выезд и освобождает номер.", styles["SmallTNR"]),
            p("Вход: id проживания. Выход: итоговая сумма DECIMAL.", styles["SmallTNR"]),
        ],
        [
            p("audit_jurnal", styles["SmallTNR"]),
            p("Служебная таблица фиксации изменений данных.", styles["SmallTNR"]),
            p("Заполняется методом auditYoz() прикладного слоя при INSERT, UPDATE и DELETE.", styles["SmallTNR"]),
        ],
    ]
    flow.append(make_table(server_logic_rows, [3.7 * cm, 5.9 * cm, 6.9 * cm]))

    flow.append(p("2.2.4. Механизм аутентификации через СУБД", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Аутентификация построена на стандартном механизме PostgreSQL. В файле schema.sql создается роль "
            "hotel_admin с логином и паролем, после чего ей выдаются права на подключение к базе, работу с таблицами, "
            "последовательностями и функциями. Пользователь вводит учетные данные в окне авторизации, а приложение "
            "пытается открыть соединение через DriverManager.getConnection().",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "Преимущество такого подхода состоит в том, что проверка подлинности пользователя делегируется СУБД, "
            "а приложение не хранит в коде отдельный список пар логин-пароль. Дополнительно в будущем можно гибко "
            "настраивать права доступа на уровне ролей и отдельных SQL-объектов.",
            styles["BodyTNR"],
        )
    )

    flow.append(p("2.3. Проектирование пользовательского интерфейса", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Пользовательский интерфейс реализован на JavaFX с использованием FXML-разметки. Основное окно проекта "
            "состоит из бокового меню навигации, верхней панели с названием текущего раздела и переключателем языка, "
            "а также центральной области, в которую динамически подгружаются страницы предметной области. "
            "Такое решение делает интерфейс единообразным и упрощает расширение проекта новыми модулями.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "В проекте предусмотрены следующие основные окна и страницы: форма авторизации, страница просмотра номеров, "
            "страница работы с гостями, страница бронирования, страница заселения, страница управления услугами, "
            "страница формирования счета и оформления выезда. Все текстовые элементы вынесены в ResourceBundle, "
            "что позволяет переключать интерфейс между русским и узбекским языками.",
            styles["BodyTNR"],
        )
    )
    flow.append(login_mockup())
    flow.append(p("Рисунок 8 - Эскиз окна авторизации", styles["CaptionTNR"]))
    flow.append(dashboard_mockup())
    flow.append(p("Рисунок 9 - Эскиз главного окна приложения", styles["CaptionTNR"]))

    flow.append(p("2.4. Диаграмма классов приложения", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Структура проекта организована по шаблону MVC. В корневом пакете находятся стартовые классы, "
            "в пакете controller - контроллеры JavaFX-форм, в dao - классы доступа к данным, в model - простые "
            "POJO-сущности, в util - вспомогательные классы подключения, печати и локализации. Такое разделение "
            "ответственности упрощает сопровождение кода и делает проект понятным для дальнейшего развития.",
            styles["BodyTNR"],
        )
    )
    if diagrams.get("05_application_classes"):
        flow.append(scaled_image(diagrams["05_application_classes"], 16.0, 10.5))
        flow.append(p("Рисунок 10 - Диаграмма основных классов и пакетов приложения", styles["CaptionTNR"]))
    return flow


def section3(styles):
    flow = [p("3. Руководство программиста", styles["SectionTNR"])]
    flow.append(p("3.1. Используемые технологии и инструменты", styles["SubsectionTNR"]))
    tech_rows = [
        [p("Технология", styles["SmallTNR"]), p("Назначение в проекте", styles["SmallTNR"])],
        [p("Java 17", styles["SmallTNR"]), p("Основной язык программирования и LTS-платформа проекта.", styles["SmallTNR"])],
        [p("JavaFX 17.0.11", styles["SmallTNR"]), p("Построение настольного графического интерфейса.", styles["SmallTNR"])],
        [p("FXML", styles["SmallTNR"]), p("Декларативное описание структуры окон и форм.", styles["SmallTNR"])],
        [p("Maven", styles["SmallTNR"]), p("Сборка проекта и управление зависимостями.", styles["SmallTNR"])],
        [p("JDBC", styles["SmallTNR"]), p("Подключение к PostgreSQL и выполнение SQL-запросов.", styles["SmallTNR"])],
        [p("PostgreSQL", styles["SmallTNR"]), p("Хранение данных, аутентификация пользователя и функции БД.", styles["SmallTNR"])],
        [p("pgAdmin 4", styles["SmallTNR"]), p("Подготовка учебной базы данных и запуск schema.sql.", styles["SmallTNR"])],
        [p("Git / GitHub", styles["SmallTNR"]), p("Контроль версий проекта.", styles["SmallTNR"])],
    ]
    flow.append(make_table(tech_rows, [4.2 * cm, 11.8 * cm]))

    flow.append(p("3.2. Структура Maven-проекта и пакетов", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Проект имеет стандартную структуру Maven: исходный Java-код размещен в src/main/java, "
            "ресурсы JavaFX и локализации - в src/main/resources, DDL-скрипт базы данных находится в корне проекта. "
            "Главная идея структуры заключается в разделении графического интерфейса, моделей предметной области, "
            "SQL-доступа и утилитных функций.",
            styles["BodyTNR"],
        )
    )
    package_rows = [
        [p("Пакет / путь", styles["SmallTNR"]), p("Содержимое и назначение", styles["SmallTNR"])],
        [p("uz.hotel.arm", styles["SmallTNR"]), p("Стартовые классы HotelApp и IshgaTushiruvchi.", styles["SmallTNR"])],
        [p("uz.hotel.arm.controller", styles["SmallTNR"]), p("Контроллеры экранов: авторизация, номера, гости, бронирование, заселение, услуги, выезд.", styles["SmallTNR"])],
        [p("uz.hotel.arm.dao", styles["SmallTNR"]), p("Доступ к данным через JDBC, транзакции и запись аудита.", styles["SmallTNR"])],
        [p("uz.hotel.arm.model", styles["SmallTNR"]), p("POJO-классы сущностей и расчетная модель строки счета.", styles["SmallTNR"])],
        [p("uz.hotel.arm.util", styles["SmallTNR"]), p("Подключение к БД, переключение языка интерфейса, печать документов.", styles["SmallTNR"])],
        [p("src/main/resources/fxml", styles["SmallTNR"]), p("FXML-файлы окон и страниц приложения.", styles["SmallTNR"])],
        [p("src/main/resources/i18n", styles["SmallTNR"]), p("Файлы локализации messages_ru.properties и messages_uz.properties.", styles["SmallTNR"])],
        [p("schema.sql", styles["SmallTNR"]), p("DDL-скрипт создания схемы, функций, роли и тестовых данных.", styles["SmallTNR"])],
    ]
    flow.append(make_table(package_rows, [4.7 * cm, 11.3 * cm]))

    flow.append(p("3.3. Аутентификация через механизмы СУБД", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Экран авторизации состоит из двух полей ввода - логина и пароля PostgreSQL - и кнопки входа. "
            "После нажатия кнопки контроллер вызывает метод kirishTekshir(), который сохраняет введенные данные "
            "и проверяет возможность открытия JDBC-соединения. При успехе пользователь переводится в главное окно, "
            "при ошибке получает сообщение о неверных учетных данных.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        code_block(
            """
public static boolean kirishTekshir(String foydalanuvchi, String parol) {
    joriyFoydalanuvchi = foydalanuvchi;
    joriyParol = parol;
    try (Connection ignored = ulanish()) {
        return true;
    } catch (SQLException xato) {
        joriyFoydalanuvchi = null;
        joriyParol = null;
        return false;
    }
}
            """,
            styles["CodeTNR"],
        )
    )
    flow.append(
        code_block(
            """
if (MaBaseUlanish.kirishTekshir(foydalanuvchi, parol)) {
    HotelApp.oynaAlmashtir("/fxml/bosh.fxml", "app.title");
} else {
    xabar(Alert.AlertType.ERROR, TilOzgartiruvchi.matn("msg.error.login"));
}
            """,
            styles["CodeTNR"],
        )
    )

    flow.append(p("3.4. Вызов функций базы данных из Java", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Несколько ключевых операций вынесены в серверную логику PostgreSQL и вызываются из DAO-классов. "
            "Поиск свободных номеров реализуется функцией bosh_xona_topish(), а расчет итоговой суммы и оформление "
            "выезда - функцией chiqish_rasmiylashtirish(). Это позволяет централизовать критичные вычисления.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        code_block(
            """
String sql = "SELECT id_room, room_number, type, price_per_day, "
        + "'свободен' AS status FROM bosh_xona_topish(?, ?, ?)";
PreparedStatement sorov = ulanish.prepareStatement(sql);
sorov.setDate(1, Date.valueOf(boshlanish));
sorov.setDate(2, Date.valueOf(tugash));
sorov.setString(3, turi);
            """,
            styles["CodeTNR"],
        )
    )
    flow.append(
        code_block(
            """
String sql = "SELECT chiqish_rasmiylashtirish(?) AS jami";
PreparedStatement sorov = ulanish.prepareStatement(sql);
sorov.setInt(1, turarId);
ResultSet natija = sorov.executeQuery();
natija.next();
BigDecimal jami = natija.getBigDecimal("jami");
            """,
            styles["CodeTNR"],
        )
    )

    flow.append(p("3.5. Контроль ошибок и журналирование действий", styles["SubsectionTNR"]))
    flow.append(
        p(
            "В текущей учебной версии проекта отдельный фреймворк логирования вроде Logback или Log4j не подключен. "
            "Вместо этого используется комбинация из сообщений Alert в пользовательском интерфейсе, исключений JDBC "
            "и прикладного журнала аудита. Такой подход достаточен для локального учебного приложения, хотя в "
            "промышленной эксплуатации целесообразно добавить полноценное файловое логирование.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "Преобразование SQLException в unchecked-исключение выполняется в базовом классе AsosiyDao, "
            "что позволяет единообразно обрабатывать ошибки доступа к данным и не дублировать код в каждом DAO.",
            styles["BodyTNR"],
        )
    )

    flow.append(p("3.6. Аудит операций с данными", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Каждая операция изменения данных выполняется внутри транзакции и сопровождается записью в таблицу "
            "audit_jurnal. Механизм реализован в базовом классе AsosiyDao методом auditYoz(). Он принимает "
            "имя таблицы, тип операции и краткое описание действия, после чего сохраняет запись с именем текущего "
            "пользователя и временем выполнения.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        code_block(
            """
protected void auditYoz(Connection ulanish, String jadvalNomi,
                        String amal, String tavsif) throws SQLException {
    String sql = "INSERT INTO audit_jurnal "
               + "(jadval_nomi, amal, foydalanuvchi, tavsif) "
               + "VALUES (?, ?, ?, ?)";
    PreparedStatement sorov = ulanish.prepareStatement(sql);
    sorov.setString(1, jadvalNomi);
    sorov.setString(2, amal);
    sorov.setString(3, MaBaseUlanish.joriyFoydalanuvchi());
    sorov.setString(4, tavsif);
    sorov.executeUpdate();
}
            """,
            styles["CodeTNR"],
        )
    )
    audit_rows = [
        [p("Таблица", styles["SmallTNR"]), p("Тип действия", styles["SmallTNR"]), p("Пример события", styles["SmallTNR"])],
        [p("mehmonlar", styles["SmallTNR"]), p("INSERT / UPDATE / DELETE", styles["SmallTNR"]), p("Добавление или изменение карточки гостя.", styles["SmallTNR"])],
        [p("band_qilishlar", styles["SmallTNR"]), p("INSERT / UPDATE", styles["SmallTNR"]), p("Создание брони и перевод в состояние «выполнено».", styles["SmallTNR"])],
        [p("xonalar", styles["SmallTNR"]), p("UPDATE", styles["SmallTNR"]), p("Смена статуса номера: свободен, забронирован, занят.", styles["SmallTNR"])],
        [p("turarlar", styles["SmallTNR"]), p("INSERT / UPDATE", styles["SmallTNR"]), p("Заселение и оформление выезда.", styles["SmallTNR"])],
        [p("xizmatlar", styles["SmallTNR"]), p("INSERT / UPDATE / DELETE", styles["SmallTNR"]), p("Поддержка справочника услуг.", styles["SmallTNR"])],
        [p("korsatilgan_xizmatlar", styles["SmallTNR"]), p("INSERT", styles["SmallTNR"]), p("Добавление услуги к счету проживания.", styles["SmallTNR"])],
    ]
    flow.append(make_table(audit_rows, [3.8 * cm, 4.1 * cm, 8.1 * cm]))

    flow.append(p("3.7. Интернационализация и локализация", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Локализация интерфейса реализована через ResourceBundle и два файла: messages_ru.properties "
            "и messages_uz.properties. Класс TilOzgartiruvchi хранит текущую локаль, возвращает соответствующий "
            "bundle и при смене языка перезагружает главное окно. Благодаря этому все подписи кнопок, меню, "
            "сообщений и заголовков выводятся на выбранном языке без изменения бизнес-логики.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        code_block(
            """
public static void tilniOzgartir(String tilKodi) {
    if ("uz".equalsIgnoreCase(tilKodi)) {
        joriyTil = Locale.forLanguageTag("uz");
    } else {
        joriyTil = Locale.forLanguageTag("ru");
    }
}
            """,
            styles["CodeTNR"],
        )
    )
    flow.append(
        code_block(
            """
app.title=АРМ Администратора Гостиницы
nav.rooms=Номера
btn.book=Забронировать

app.title=Mehmonxona Administratori ARM
nav.rooms=Xonalar
btn.book=Bron qilish
            """,
            styles["CodeTNR"],
        )
    )

    flow.append(p("3.8. Пользовательский интерфейс на JavaFX", styles["SubsectionTNR"]))
    ui_rows = [
        [p("FXML-файл", styles["SmallTNR"]), p("Контроллер", styles["SmallTNR"]), p("Назначение окна / страницы", styles["SmallTNR"])],
        [p("kirish.fxml", styles["SmallTNR"]), p("KirishController", styles["SmallTNR"]), p("Форма авторизации пользователя PostgreSQL.", styles["SmallTNR"])],
        [p("bosh.fxml", styles["SmallTNR"]), p("BoshController", styles["SmallTNR"]), p("Главное окно приложения с навигацией и сменой языка.", styles["SmallTNR"])],
        [p("xonalar.fxml", styles["SmallTNR"]), p("XonalarController", styles["SmallTNR"]), p("Просмотр статуса номеров и поиск свободных номеров.", styles["SmallTNR"])],
        [p("mehmonlar.fxml", styles["SmallTNR"]), p("MehmonlarController", styles["SmallTNR"]), p("CRUD-операции для карточек гостей.", styles["SmallTNR"])],
        [p("band_qilish.fxml", styles["SmallTNR"]), p("BandQilishController", styles["SmallTNR"]), p("Оформление бронирования и подбор свободного номера.", styles["SmallTNR"])],
        [p("turar.fxml", styles["SmallTNR"]), p("TurarController", styles["SmallTNR"]), p("Проверка документов, заселение и печать карточки.", styles["SmallTNR"])],
        [p("xizmatlar.fxml", styles["SmallTNR"]), p("XizmatlarController", styles["SmallTNR"]), p("Ведение справочника услуг и добавление услуги к счету.", styles["SmallTNR"])],
        [p("hisob.fxml", styles["SmallTNR"]), p("HisobController", styles["SmallTNR"]), p("Формирование счета, печать и оформление выезда.", styles["SmallTNR"])],
    ]
    flow.append(make_table(ui_rows, [3.6 * cm, 4.4 * cm, 8.0 * cm]))
    flow.append(
        p(
            "Контроллеры взаимодействуют с формами через аннотацию @FXML, привязывают поля таблиц к свойствам "
            "моделей с помощью PropertyValueFactory и по обработчикам событий вызывают операции DAO-слоя. "
            "Таким образом, FXML отвечает за композицию интерфейса, а контроллер - за поведение экрана.",
            styles["BodyTNR"],
        )
    )

    flow.append(p("3.9. Иллюстрации основных окон", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Ниже приведены структурные эскизы двух ключевых окон системы: формы авторизации и главного рабочего окна. "
            "Они отражают реальное построение интерфейса по FXML-файлам и показывают расположение полей, кнопок, "
            "таблиц и навигационных элементов.",
            styles["BodyTNR"],
        )
    )
    flow.append(login_mockup())
    flow.append(p("Рисунок 11 - Структурная схема окна авторизации", styles["CaptionTNR"]))
    flow.append(dashboard_mockup())
    flow.append(p("Рисунок 12 - Структурная схема главного окна и навигации", styles["CaptionTNR"]))
    return flow


def conclusion(styles):
    flow = [p("Заключение", styles["SectionTNR"])]
    flow.append(
        p(
            "В результате проектирования информационной системы для администратора гостиницы была сформирована "
            "целостная структура приложения, охватывающая анализ предметной области, архитектуру клиент-серверного "
            "взаимодействия, проектирование базы данных, пользовательского интерфейса и структуры исходного кода. "
            "Проект опирается на связку JavaFX и PostgreSQL, что позволяет сочетать удобный настольный интерфейс "
            "с централизованным хранением данных и проверкой учетных данных средствами СУБД.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "Подготовленные диаграммы, таблицы и пояснения показывают, что разработанное приложение способно "
            "решать ключевые задачи администратора: искать свободные номера, регистрировать гостей, оформлять "
            "бронирование и заселение, учитывать дополнительные услуги и формировать итоговый счет. "
            "Следовательно, система соответствует учебной цели курсового проекта и может служить основой "
            "для дальнейшего функционального расширения.",
            styles["BodyTNR"],
        )
    )
    return flow


def appendices(styles):
    flow = [PageBreak(), p("Приложение А. DDL-скрипты и функции БД", styles["SectionTNR"])]
    flow.append(
        p(
            "Ниже приведены ключевые фрагменты DDL-скрипта schema.sql, которые определяют структуру базы данных, "
            "серверные функции и права доступа пользователя hotel_admin.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        code_block(
            """
CREATE TABLE mehmonlar (
    id_guest      SERIAL PRIMARY KEY,
    fio           VARCHAR(255) NOT NULL,
    passport_data VARCHAR(50)  NOT NULL UNIQUE,
    phone_number  VARCHAR(20)
);

CREATE TABLE xonalar (
    id_room       SERIAL PRIMARY KEY,
    room_number   INT           NOT NULL UNIQUE,
    type          VARCHAR(50)   NOT NULL,
    price_per_day DECIMAL(10,2) NOT NULL,
    status        VARCHAR(20)   NOT NULL DEFAULT 'свободен'
);
            """,
            styles["CodeTNR"],
        )
    )
    flow.append(
        code_block(
            """
CREATE OR REPLACE FUNCTION bosh_xona_topish(
    p_start DATE, p_end DATE, p_type VARCHAR
) RETURNS TABLE(id_room INT, room_number INT, type VARCHAR, price_per_day DECIMAL) AS $$
BEGIN
    RETURN QUERY
    SELECT x.id_room, x.room_number, x.type, x.price_per_day
    FROM xonalar x
    WHERE x.type = p_type;
END;
$$ LANGUAGE plpgsql;
            """,
            styles["CodeTNR"],
        )
    )
    flow.append(
        code_block(
            """
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'hotel_admin') THEN
        CREATE ROLE hotel_admin WITH LOGIN PASSWORD 'hotel2026';
    END IF;
END
$$;

GRANT CONNECT ON DATABASE hotel_arm TO hotel_admin;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO hotel_admin;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO hotel_admin;
            """,
            styles["CodeTNR"],
        )
    )
    flow.append(PageBreak())
    flow.append(p("Приложение Б. Примеры файлов локализации", styles["SectionTNR"]))
    flow.append(
        p(
            "Файлы локализации содержат одинаковые ключи для двух языков интерфейса. Ниже показан фрагмент "
            "русской и узбекской версий одного и того же набора сообщений.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        code_block(
            """
messages_ru.properties
app.title=АРМ Администратора Гостиницы
login.title=Авторизация
nav.booking=Бронирование
btn.checkout=Оформить выезд
msg.error.login=Неверный логин или пароль!

messages_uz.properties
app.title=Mehmonxona Administratori ARM
login.title=Tizimga kirish
nav.booking=Band qilish
btn.checkout=Chiqishni rasmiylashtirish
msg.error.login=Noto'g'ri login yoki parol!
            """,
            styles["CodeTNR"],
        )
    )
    return flow


def build_pdf():
    register_fonts()
    diagrams = prepare_diagrams()
    styles = build_styles()
    doc = SimpleDocTemplate(
        str(OUTPUT),
        pagesize=A4,
        leftMargin=30 * mm,
        rightMargin=15 * mm,
        topMargin=20 * mm,
        bottomMargin=20 * mm,
        title="Проектирование информационной системы",
        author="Арзимуротов А.М.",
        subject="Отчет по курсовому проекту",
    )

    story = []
    story.extend(title_page(styles))
    story.extend(contents_page(styles))
    story.extend(intro_section(styles))
    story.extend(section1(styles, diagrams))
    story.extend(section2(styles, diagrams))
    story.extend(section3(styles))
    story.extend(conclusion(styles))
    story.extend(appendices(styles))

    doc.build(story, onFirstPage=page_number, onLaterPages=page_number)


if __name__ == "__main__":
    build_pdf()
