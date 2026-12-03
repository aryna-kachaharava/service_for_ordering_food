Вариант 4) Заказ еды по сети. ИЗ 10: обмен в виде XML (JAXB), проверка DTD и XML-schema.

Eclipse: File -> Import -> General -> Existing Projects into Workspace -> выбрать папку.
  Сервер: csdev/server/ServerMain.java (Run As -> Java Application)
  Тест протокола: csdev/XMLTest.java
  Консольный клиент: csdev/client/ClientMain.java (аргументы: ник имя [хост])
Командная строка (Windows): compile.cmd, server.cmd, client.cmd ник имя [хост]
Каталоги dtd, xml-schema и lib должны быть в корне проекта (рабочий каталог программы).
Меню: menu.txt (строки "Название;цена"). Заказы сохраняются в orders.txt.
Описание протокола: PROTOCOL.md
