# Електронна книжарница (ebook shop) — Sample Coursework

**Изготвил:** Хари Радков  
**Факултетен номер:** 24180114  
**Тема:** Електронна книжарница (ebook shop)

## Функционалности

- **Преглед и сортиране на книги:** Зарежда записите от таблицата `books` (подредени по `id`) в таблица с колони `ID`, `Title`, `Author`, `Price` и `Qty`.
- **Добавяне на книга (`Data -> Create new`):** Отваря прозорец за въвеждане на заглавие, автор, цена и количество и записва новия ред в базата.
- **Изтриване на книга (`Data -> Delete row`):** Изтрива избрания ред от таблицата след потвърждение.
- **Обновяване (`Data -> Refresh table`):** Презарежда данните от базата.
- **Изход (`File -> Exit`):** Затваря приложението.

## Настройка на сървъра и базата данни

За да работи връзката между VS Code и SQL Server без проблеми, на локалния компютър са направени следните настройки:

1. В **SQL Server Configuration Manager** е пуснат **TCP/IP** на порт `1433` за `SQLEXPRESS` и услугата `SQL Server (SQLEXPRESS)` е рестартирана.
2. За сървъра `localhost\SQLEXPRESS` е разрешен режим **SQL Server and Windows Authentication mode** и услугата е рестартирана.
3. Създадени са базата данни `ebookshop` и таблицата `books` (`id`, `title`, `author`, `price`, `qty`).
4. Създаден е потребител `ebook_user` (парола `12345`, без изисквания за сложност и изтичане на паролата) с права `db_owner` върху `ebookshop`.

## Стартиране

- Добавете JDBC драйвера на Microsoft за SQL Server (`.jar`) към библиотеките на проекта във VS Code.
- Проверете низа за връзка в `SampleCoursework.java`:
  ```text
  jdbc:sqlserver://localhost\SQLEXPRESS:1433;databaseName=ebookshop;user=ebook_user;password=12345;encrypt=true;trustServerCertificate=true;