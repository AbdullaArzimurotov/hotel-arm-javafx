from pathlib import Path
from xml.sax.saxutils import escape

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY, TA_RIGHT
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
)


ROOT = Path("/Users/abdulla/Documents/Yangi kurs ishi")
OUTPUT = ROOT / "Проектирование моделей данных Арзимуротов А.М..pdf"
ER_DIAGRAM = ROOT / "photo_2_2026-05-21_18-47-08.jpg"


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
            spaceBefore=10,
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
            spaceBefore=8,
            spaceAfter=6,
            textColor=colors.black,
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
            spaceAfter=8,
        )
    )
    styles.add(
        ParagraphStyle(
            name="CodeTNR",
            parent=styles["Code"],
            fontName="TimesNewRoman",
            fontSize=12,
            leading=16,
            leftIndent=0.5 * cm,
            rightIndent=0.5 * cm,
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
    return styles


def p(text: str, style) -> Paragraph:
    return Paragraph(text, style)


def code(text: str, style) -> Preformatted:
    return Preformatted(text.strip("\n"), style)


def title_page(styles):
    flow = []
    flow.append(
        p(
            "Муромский институт (филиал) федерального государственного бюджетного "
            "образовательного учреждения высшего образования «Владимирский "
            "государственный университет имени Александра Григорьевича и Николая "
            "Григорьевича Столетовых»",
            styles["CenterTNR"],
        )
    )
    flow.append(p("Факультет информационных технологий и радиоэлектроники", styles["CenterTNR"]))
    flow.append(p("Кафедра программной инженерии", styles["CenterTNR"]))
    flow.append(Spacer(1, 1.8 * cm))
    flow.append(p("ОТЧЕТ", styles["TitleLarge"]))
    flow.append(p("по разделу «Проектирование моделей данных»", styles["TitleLarge"]))
    flow.append(
        p(
            "к курсовой работе по дисциплине «Разработка кроссплатформенных приложений»",
            styles["CenterTNR"],
        )
    )
    flow.append(Spacer(1, 0.8 * cm))
    flow.append(
        p(
            "Тема проекта: «АРМ администратора гостиницы»",
            styles["SubsectionTNR"],
        )
    )
    flow.append(
        p(
            "В отчете представлены логическая модель предметной области, физическая "
            "модель для PostgreSQL, описание DDL-скриптов и соответствие таблиц "
            "Java-классам проекта.",
            styles["BodyTNR"],
        )
    )
    flow.append(Spacer(1, 1.5 * cm))
    flow.append(p("Выполнил: студент гр. ПИН-123 Арзимуротов А.М.", styles["RightTNR"]))
    flow.append(p("Проверил: ________________________________", styles["RightTNR"]))
    flow.append(Spacer(1, 3.6 * cm))
    flow.append(p("Муром, 2026", styles["CenterTNR"]))
    flow.append(PageBreak())
    return flow


def logical_model_section(styles):
    flow = [p("1. Логическая модель данных", styles["SectionTNR"])]
    flow.append(
        p(
            "Логическая модель для приложения «АРМ администратора гостиницы» "
            "определяет состав информационных объектов, их атрибуты и связи, "
            "не завися от конкретной технологии хранения данных. Основной задачей "
            "модели является формализация процессов поиска свободных номеров, "
            "бронирования, заселения, учета дополнительных услуг, расчета итоговой "
            "стоимости проживания и аудита действий администратора.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "На основании описания предметной области и структуры исходного проекта "
            "выделены шесть основных сущностей: <b>Гость</b>, <b>Номер</b>, "
            "<b>Бронирование</b>, <b>Проживание</b>, <b>Услуга</b> и "
            "<b>Оказанная услуга</b>. Отдельно введена техническая сущность "
            "<b>Журнал аудита</b>, обеспечивающая фиксацию операций с данными.",
            styles["BodyTNR"],
        )
    )
    if ER_DIAGRAM.exists():
        image = Image(str(ER_DIAGRAM))
        image.drawWidth = 16.0 * cm
        image.drawHeight = image.drawHeight * (image.drawWidth / image.drawWidth) * (16.0 * cm / image.drawWidth)
        image._restrictSize(16.0 * cm, 11.0 * cm)
        flow.append(Spacer(1, 0.2 * cm))
        flow.append(image)
        flow.append(
            p(
                "Рисунок 1 - ER-диаграмма логической модели данных приложения",
                styles["CaptionTNR"],
            )
        )
    flow.append(p("1.1 Описание сущностей и связей", styles["SubsectionTNR"]))
    logical_entities = [
        "<b>Гость.</b> Сущность хранит персональные данные клиента гостиницы: "
        "Ф.И.О., паспортные сведения и номер телефона. Один гость может иметь "
        "несколько бронирований и несколько записей о проживании в разные периоды.",
        "<b>Номер.</b> Сущность описывает единицу номерного фонда. Для каждого "
        "номера фиксируются номер комнаты, тип, стоимость за сутки и текущий статус. "
        "Один номер может многократно участвовать в бронированиях и проживаниях.",
        "<b>Бронирование.</b> Сущность связывает гостя и выбранный номер на "
        "интервал дат. В записи бронирования дополнительно хранится статус "
        "(активно, выполнено, отменено), что позволяет разделить этап брони и "
        "фактического заселения.",
        "<b>Проживание.</b> Сущность отражает реальный факт заселения гостя "
        "в номер. В ней сохраняются дата и время заезда, дата и время выезда, "
        "а также итоговая стоимость проживания после расчета.",
        "<b>Услуга.</b> Справочная сущность, содержащая перечень дополнительных "
        "услуг гостиницы и их стоимость. Это исключает дублирование названий и "
        "цен в документах проживания.",
        "<b>Оказанная услуга.</b> Ассоциативная сущность, реализующая связь "
        "между проживанием и услугой. В ней хранится ссылка на конкретное "
        "проживание, выбранную услугу и количество единиц услуги.",
        "<b>Журнал аудита.</b> Техническая сущность фиксирует название таблицы, "
        "тип операции, пользователя, время и краткое описание события. Журнал "
        "не участвует в бизнес-логике гостиницы напрямую, но обеспечивает "
        "контроль изменений.",
    ]
    for item in logical_entities:
        flow.append(p(item, styles["BodyTNR"]))

    flow.append(p("1.2 Кардинальности связей", styles["SubsectionTNR"]))
    relationships = [
        "<b>Гость - Бронирование:</b> связь «один ко многим». Один клиент может "
        "создавать несколько броней, однако каждая бронь относится только к одному гостю.",
        "<b>Номер - Бронирование:</b> связь «один ко многим». Один номер может "
        "быть забронирован много раз в разные даты, а конкретная бронь указывает "
        "на один выбранный номер.",
        "<b>Гость - Проживание:</b> связь «один ко многим». Гость может проживать "
        "в гостинице неоднократно, а каждая запись проживания принадлежит одному гостю.",
        "<b>Номер - Проживание:</b> связь «один ко многим». Один номер используется "
        "во множестве фактов проживания, при этом каждая запись проживания относится к одному номеру.",
        "<b>Проживание - Оказанная услуга:</b> связь «один ко многим». В течение "
        "одного проживания клиент может получить несколько дополнительных услуг.",
        "<b>Услуга - Оказанная услуга:</b> связь «один ко многим». Одна и та же "
        "услуга может быть оказана множеству клиентов в разных проживаниях.",
        "<b>Проживание - Услуга:</b> логически это связь «многие ко многим», "
        "которая в модели корректно разложена через ассоциативную сущность "
        "«Оказанная услуга».",
    ]
    for item in relationships:
        flow.append(p(item, styles["BodyTNR"]))

    flow.append(p("1.3 Обоснование нормализации", styles["SubsectionTNR"]))
    normalization = [
        "Модель соответствует требованиям первой нормальной формы, поскольку "
        "все атрибуты атомарны: Ф.И.О., номер паспорта, цена за сутки, статус, "
        "даты и количество услуг хранятся как одиночные значения без повторяющихся групп.",
        "Требования второй нормальной формы выполняются за счет того, что "
        "в таблицах отсутствуют неключевые атрибуты, зависящие только от части "
        "составного ключа. Для разрешения потенциальной связи многие-ко-многим "
        "между проживанием и услугой выделена отдельная сущность "
        "korsatilgan_xizmatlar.",
        "Третья нормальная форма обеспечивается тем, что справочная информация "
        "о цене услуги хранится только в таблице xizmatlar, сведения о госте "
        "сосредоточены в таблице mehmonlar, а данные о номере - в таблице xonalar. "
        "Итоговая сумма total_cost фиксируется в момент выезда как результат "
        "расчетной процедуры и выступает допустимым элементом контролируемой "
        "денормализации для финансовой отчетности.",
    ]
    for item in normalization:
        flow.append(p(item, styles["BodyTNR"]))
    return flow


def physical_model_section(styles):
    flow = [p("2. Физическая модель данных", styles["SectionTNR"])]
    flow.append(
        p(
            "В качестве целевой СУБД в проекте выбрана <b>PostgreSQL</b>. "
            "Это подтверждается файлом конфигурации Maven, наличием зависимости "
            "org.postgresql:postgresql и JDBC-строкой подключения "
            "jdbc:postgresql://localhost:5432/hotel_arm. Выбор PostgreSQL "
            "обоснован поддержкой транзакций, ограничений целостности, "
            "PL/pgSQL-функций и удобной интеграцией с Java-приложением через JDBC.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "Физическая модель реализована в файле <b>schema.sql</b>. Имена таблиц "
            "и большинства столбцов записаны в нижнем регистре с разделением слов "
            "символом подчеркивания, что соответствует общепринятому стилю "
            "snake_case. Для идентификаторов применен тип <b>SERIAL</b>, для "
            "денежных значений - <b>DECIMAL(10,2)</b>, для дат - <b>DATE</b>, "
            "для отметок времени заселения и выезда - <b>TIMESTAMP</b>.",
            styles["BodyTNR"],
        )
    )
    flow.append(p("2.1 Таблица mehmonlar", styles["SubsectionTNR"]))
    flow.append(
        p(
            "<b>Назначение.</b> Хранение сведений о клиентах гостиницы. "
            "<b>Поля:</b> id_guest - первичный ключ; fio - полное имя клиента, "
            "обязательное поле; passport_data - уникальные паспортные данные, "
            "обязательное поле; phone_number - контактный телефон. "
            "Ограничение UNIQUE на passport_data исключает дублирование клиента "
            "в базе данных.",
            styles["BodyTNR"],
        )
    )
    flow.append(p("2.2 Таблица xonalar", styles["SubsectionTNR"]))
    flow.append(
        p(
            "<b>Назначение.</b> Хранение номерного фонда гостиницы. "
            "<b>Поля:</b> id_room - первичный ключ; room_number - уникальный номер "
            "комнаты; type - тип номера; price_per_day - стоимость за сутки; "
            "status - текущее состояние номера со значением по умолчанию «свободен». "
            "Уникальность room_number исключает повторное заведение одного номера.",
            styles["BodyTNR"],
        )
    )
    flow.append(p("2.3 Таблица band_qilishlar", styles["SubsectionTNR"]))
    flow.append(
        p(
            "<b>Назначение.</b> Хранение информации о предварительном бронировании. "
            "<b>Поля:</b> id_booking - первичный ключ; id_guest - внешний ключ на "
            "mehmonlar; id_room - внешний ключ на xonalar; start_date и end_date - "
            "границы периода бронирования; status - состояние брони. Ограничение "
            "CHECK (end_date &gt; start_date) предотвращает некорректный диапазон дат. "
            "Внешние ключи используют ON DELETE SET NULL, что позволяет сохранить "
            "историю бронирований даже при удалении связанных записей.",
            styles["BodyTNR"],
        )
    )
    flow.append(p("2.4 Таблица turarlar", styles["SubsectionTNR"]))
    flow.append(
        p(
            "<b>Назначение.</b> Фиксация фактов проживания в гостинице. "
            "<b>Поля:</b> id_stay - первичный ключ; id_guest - внешний ключ на "
            "mehmonlar; id_room - внешний ключ на xonalar; check_in_date - дата "
            "и время заселения со значением по умолчанию NOW(); check_out_date - "
            "дата и время выезда; total_cost - итоговая стоимость проживания с "
            "учетом услуг. Пока клиент проживает в гостинице, поле check_out_date "
            "остается пустым.",
            styles["BodyTNR"],
        )
    )
    flow.append(p("2.5 Таблица xizmatlar", styles["SubsectionTNR"]))
    flow.append(
        p(
            "<b>Назначение.</b> Справочник дополнительных услуг гостиницы. "
            "<b>Поля:</b> id_service - первичный ключ; service_name - название "
            "услуги; price - стоимость услуги. Выделение услуг в самостоятельную "
            "таблицу упрощает редактирование тарифов и исключает избыточность.",
            styles["BodyTNR"],
        )
    )
    flow.append(p("2.6 Таблица korsatilgan_xizmatlar", styles["SubsectionTNR"]))
    flow.append(
        p(
            "<b>Назначение.</b> Хранение перечня услуг, оказанных в рамках "
            "конкретного проживания. <b>Поля:</b> id_provided_service - первичный "
            "ключ; id_stay - внешний ключ на turarlar; id_service - внешний ключ "
            "на xizmatlar; quantity - количество единиц услуги. Ограничение "
            "CHECK (quantity &gt; 0) защищает базу от нулевых и отрицательных значений. "
            "Для связи id_stay применено ON DELETE CASCADE, так как набор услуг "
            "теряет смысл без основного факта проживания.",
            styles["BodyTNR"],
        )
    )
    flow.append(p("2.7 Таблица audit_jurnal", styles["SubsectionTNR"]))
    flow.append(
        p(
            "<b>Назначение.</b> Технический журнал контроля операций. "
            "<b>Поля:</b> id_audit - первичный ключ; jadval_nomi - имя таблицы; "
            "amal - тип операции; foydalanuvchi - пользователь, выполнивший "
            "изменение; vaqt - время события со значением по умолчанию NOW(); "
            "tavsif - текстовое пояснение. Такой подход позволяет выполнять "
            "аудит централизованно, даже без добавления служебных колонок "
            "created_at и updated_at в каждую бизнес-таблицу.",
            styles["BodyTNR"],
        )
    )
    flow.append(p("2.8 Ограничения целостности и вопросы производительности", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Физическая модель использует первичные и внешние ключи, ограничения "
            "NOT NULL, UNIQUE, CHECK, значения по умолчанию и транзакционную "
            "обработку изменений. Индексы для первичных и уникальных ключей "
            "создаются автоматически. Для учебной версии этого достаточно, однако "
            "для промышленной эксплуатации целесообразно дополнительно индексировать "
            "внешние ключи id_guest, id_room, id_stay и диапазоны дат бронирования, "
            "так как именно по ним выполняются наиболее частые поиски и соединения.",
            styles["BodyTNR"],
        )
    )
    return flow


def ddl_section(styles):
    flow = [p("3. DDL-скрипты и серверная логика", styles["SectionTNR"])]
    flow.append(
        p(
            "Создание схемы базы данных выполняется единым DDL-скриптом "
            "<b>schema.sql</b>. Скрипт организован последовательно: сначала "
            "удаляются ранее существовавшие объекты, затем создаются таблицы, "
            "функции, тестовые данные, роль приложения и необходимые права доступа. "
            "Такая структура позволяет воспроизводимо развернуть систему в новой базе.",
            styles["BodyTNR"],
        )
    )
    flow.append(p("3.1 Фрагменты DDL создания таблиц", styles["SubsectionTNR"]))
    flow.append(
        code(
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
        code(
            """
CREATE TABLE band_qilishlar (
    id_booking SERIAL PRIMARY KEY,
    id_guest   INT REFERENCES mehmonlar(id_guest) ON DELETE SET NULL,
    id_room    INT REFERENCES xonalar(id_room) ON DELETE SET NULL,
    start_date DATE NOT NULL,
    end_date   DATE NOT NULL,
    status     VARCHAR(20) NOT NULL DEFAULT 'активно',
    CONSTRAINT band_qilish_sana_chk CHECK (end_date > start_date)
);
            """,
            styles["CodeTNR"],
        )
    )
    flow.append(
        p(
            "Приведенные фрагменты демонстрируют использование первичных ключей, "
            "уникальных ограничений, значений по умолчанию и ссылочной целостности. "
            "По такому же принципу создаются таблицы turarlar, xizmatlar, "
            "korsatilgan_xizmatlar и audit_jurnal.",
            styles["BodyTNR"],
        )
    )
    flow.append(p("3.2 Функция поиска свободного номера", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Функция <b>bosh_xona_topish</b> реализована на PL/pgSQL и возвращает "
            "список номеров, удовлетворяющих введенному типу и выбранному интервалу дат. "
            "Внутри функции исключаются номера, которые уже присутствуют в активных "
            "бронированиях с пересечением дат, а также номера, занятые текущими проживаниями.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        code(
            """
CREATE OR REPLACE FUNCTION bosh_xona_topish(
    p_start DATE, p_end DATE, p_type VARCHAR
) RETURNS TABLE(id_room INT, room_number INT, type VARCHAR, price_per_day DECIMAL) AS $$
BEGIN
    RETURN QUERY
    SELECT x.id_room, x.room_number, x.type, x.price_per_day
    FROM xonalar x
    WHERE x.type = p_type
      AND x.id_room NOT IN (
          SELECT b.id_room
          FROM band_qilishlar b
          WHERE b.status = 'активно'
            AND b.start_date < p_end
            AND b.end_date > p_start
      );
END;
$$ LANGUAGE plpgsql;
            """,
            styles["CodeTNR"],
        )
    )
    flow.append(p("3.3 Функция оформления выезда", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Функция <b>chiqish_rasmiylashtirish</b> вычисляет число суток, "
            "стоимость проживания, сумму дополнительных услуг, записывает итог "
            "в поле total_cost, проставляет время выезда и освобождает номер. "
            "Перенос этого расчета на сторону СУБД обеспечивает единообразие "
            "бизнес-логики и уменьшает риск рассогласования между интерфейсом и базой данных.",
            styles["BodyTNR"],
        )
    )
    flow.append(
        p(
            "Кроме создания таблиц и функций, DDL-скрипт заполняет справочные "
            "данные по номерам и услугам, создает роль <b>hotel_admin</b> и выдает "
            "ей права на подключение, использование схемы, работу с таблицами, "
            "последовательностями и функциями. Это соответствует требованию "
            "аутентификации средствами СУБД.",
            styles["BodyTNR"],
        )
    )
    return flow


def java_section(styles):
    flow = [p("4. Java-классы сущностей и их соответствие таблицам", styles["SectionTNR"])]
    flow.append(
        p(
            "На стороне приложения работа с базой данных реализована в виде "
            "POJO-классов пакета <b>uz.hotel.arm.model</b>. В качестве стратегии "
            "отображения выбран простой и надежный вариант: классы хранят "
            "идентификаторы связанных сущностей, а полные объекты загружаются "
            "через DAO-слой по мере необходимости. Такой подход соответствует "
            "рекомендациям методических указаний и хорошо подходит для JDBC-приложения без ORM.",
            styles["BodyTNR"],
        )
    )
    mappings = [
        "<b>Mehmon - таблица mehmonlar.</b> Поля класса id, fio, passportMalumoti "
        "и telefonRaqami соответствуют столбцам id_guest, fio, passport_data "
        "и phone_number. Класс описывает гостя и используется в операциях регистрации и поиска.",
        "<b>Xona - таблица xonalar.</b> Поля id, xonaRaqami, turi, kunlikNarx, "
        "holati соответствуют id_room, room_number, type, price_per_day и status.",
        "<b>BandQilish - таблица band_qilishlar.</b> В классе содержатся идентификаторы "
        "mehmonId и xonaId, даты broni va holati. Дополнительные поля mehmonFio, "
        "passportMalumoti, xonaRaqami и xonaTuri заполняются результатами JOIN-запросов "
        "для отображения информации в интерфейсе.",
        "<b>Turar - таблица turarlar.</b> Класс хранит идентификаторы гостя и номера, "
        "время заезда и выезда, итоговую стоимость, а также производные поля для "
        "отображения данных о клиенте и номере в таблице текущих проживаний.",
        "<b>Xizmat - таблица xizmatlar.</b> Класс содержит id, xizmatNomi и narx, "
        "что полностью соответствует структуре справочника услуг.",
        "<b>KorsatilganXizmat - таблица korsatilgan_xizmatlar.</b> Класс содержит "
        "поля id, turarId, xizmatId и miqdor; дополнительное поле xizmatNomi "
        "используется для вывода названия услуги в счете.",
        "<b>HisobQatori - вспомогательная расчетная модель.</b> Данный класс не "
        "соответствует отдельной таблице, а используется как представление одной "
        "строки счета: название позиции, количество, цена и сумма.",
    ]
    for item in mappings:
        flow.append(p(item, styles["BodyTNR"]))

    flow.append(p("4.1 Роль DAO-слоя в объектно-реляционном отображении", styles["SubsectionTNR"]))
    flow.append(
        p(
            "Для каждого набора сущностей в проекте реализованы DAO-классы: "
            "MehmonDao, XonaDao, BandQilishDao, TurarDao, XizmatDao и "
            "KorsatilganXizmatDao. Они отвечают за выполнение SQL-запросов, "
            "создание объектов моделей по данным ResultSet и ведение аудита "
            "через базовый класс AsosiyDao. Тем самым достигается четкое "
            "разделение ответственности: модель хранит данные, DAO выполняет "
            "доступ к БД, а контроллеры JavaFX работают с уже подготовленными объектами.",
            styles["BodyTNR"],
        )
    )
    flow.append(p("4.2 Преимущества выбранного способа маппинга", styles["SubsectionTNR"]))
    advantages = [
        "простота маппинга между таблицей и классом без дополнительного фреймворка;",
        "отсутствие циклических ссылок между объектами;",
        "прозрачный контроль SQL-запросов и транзакций;",
        "удобство тестирования бизнес-логики и повторного использования моделей;",
        "соответствие принципу Single Responsibility: модели не зависят от JavaFX.",
    ]
    for item in advantages:
        flow.append(p(f"• {escape(item)}", styles["BodyTNR"]))
    return flow


def conclusion_section(styles):
    flow = [p("Заключение", styles["SectionTNR"])]
    flow.append(
        p(
            "В результате проектирования данных для приложения «АРМ администратора "
            "гостиницы» получена непротиворечивая модель, которая охватывает "
            "основные процессы предметной области: регистрацию гостей, поиск "
            "свободных номеров, бронирование, заселение, учет оказанных услуг, "
            "расчет итоговой стоимости и аудит операций. Логическая модель "
            "нормализована, физическая модель адаптирована под PostgreSQL, "
            "DDL-скрипт обеспечивает полное развертывание схемы, а Java-классы "
            "корректно отражают структуру таблиц и связи между ними. Это делает "
            "разработанную подсистему готовой к дальнейшему использованию в "
            "курсовом проекте и к расширению при развитии функциональности.",
            styles["BodyTNR"],
        )
    )
    return flow


def build_pdf():
    register_fonts()
    styles = build_styles()
    doc = SimpleDocTemplate(
        str(OUTPUT),
        pagesize=A4,
        leftMargin=30 * mm,
        rightMargin=15 * mm,
        topMargin=20 * mm,
        bottomMargin=20 * mm,
        title="Проектирование моделей данных",
        author="Арзимуротов А.М.",
        subject="Отчет по разделу курсовой работы",
    )

    story = []
    story.extend(title_page(styles))
    story.extend(logical_model_section(styles))
    story.extend(physical_model_section(styles))
    story.extend(ddl_section(styles))
    story.extend(java_section(styles))
    story.extend(conclusion_section(styles))

    doc.build(story, onFirstPage=page_number, onLaterPages=page_number)


if __name__ == "__main__":
    build_pdf()
