# Протокол, версия с XML (ИЗ 10, вариант 4: заказ еды)

Транспорт: TCP, порт 8071. Объекты передаются как XML (JAXB, пакет jakarta.xml.bind).
Использовать нужно ТОЛЬКО методы класса `csdev.MessageXml`, вручную работать с сокетом не надо.

## Как отправить запрос (клиент)

```java
DataInputStream  is = new DataInputStream(new BufferedInputStream(sock.getInputStream()));
DataOutputStream os = new DataOutputStream(new BufferedOutputStream(sock.getOutputStream()));

MessageResult res = MessageXml.query(new MessageMenu(), is, os);
if (res.Error()) { /* res.getErrorMessage() */ }
else { Dish[] dishes = ((MessageMenuResult) res).dishes; }
```

`query` сам делает всё: отправляет контекст, ждёт согласия сервера, отправляет сообщение,
получает ответ, проверяет его по DTD и XML-schema.
Ошибка связи с сервером = `IOException`. Любая другая ошибка (сервер отказал, сообщение не прошло
проверку, неверный заказ) = результат, у которого `res.Error() == true`.
Для `MessageDisconnect` результата нет, `query` вернёт null.

## Сообщения

| Клиент шлёт                          | Сервер отвечает         | Содержимое ответа                    |
|--------------------------------------|-------------------------|---------------------------------------|
| `MessageConnect(nic, fullName)`      | `MessageConnectResult`  | только признак ошибки                 |
| `MessageMenu()`                      | `MessageMenuResult`     | `Dish[] dishes` (id, name, price)     |
| `MessageOrder(OrderItem[], address)` | `MessageOrderResult`    | `orderId`, `total`, `String[] lines`  |
| `MessageDisconnect()`                | нет                     |                                       |

Первым всегда `MessageConnect`. Ник уникален среди подключённых.
Адрес доставки не должен быть пустым, позиций минимум одна, количество порций 1..100.

## Что передаётся по сети (для понимания)

Каждое сообщение: 4 байта длины + XML в UTF-8. На один запрос сервер получает ДВА сообщения:
1. `MessageContext` (номер команды) -> сервер отвечает `MessageContextResult`;
2. само сообщение -> сервер отвечает результатом.
Это нужно, потому что сервер заранее не знает, какого класса придёт сообщение.

## Проверка

Любое принятое сообщение (и клиентом, и сервером), кроме регистрации (Connect, ConnectResult),
проверяется по `dtd/csdev/*.dtd` и `xml-schema/csdev/*.xsd`.
Эти каталоги должны лежать в рабочем каталоге программы (корень проекта Eclipse).
Файлы протокола (csdev/*, dtd, xml-schema) без согласования не менять.
