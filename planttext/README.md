PlantUML uchun tayyor diagramma kodlari:

- `01_logical_model.puml` - logik ma'lumotlar modeli
- `02_physical_model.puml` - PostgreSQL fizik ma'lumotlar modeli
- `03_java_entity_classes.puml` - Java entity klasslar diagrammasi

Foydalanish:

1. `https://editor.plantuml.com/` saytini oching.
2. Kerakli `.puml` fayl ichidagi kodni to'liq nusxalang.
3. PlantUML editor oynasiga joylang.
4. Diagramma avtomatik chiziladi.
5. Tayyor diagrammani `PNG` yoki `SVG` formatida yuklab oling.

Hisobot uchun kerak bo'ladigan 4 ta natija:

1. Logik model: `planttext/01_logical_model.puml`
2. Fizik model: `planttext/02_physical_model.puml`
3. DDL-script: `schema.sql`
4. Java entity klasslar: `planttext/03_java_entity_classes.puml`

`schema.sql` fayli `hotel_arm` bazasida `postgres` foydalanuvchisi bilan to'liq ishga tushiriladi.
Skript oxirida `hotel_admin` roli uchun owner va grant huquqlari beriladi.
