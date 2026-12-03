# Protocol, XML version (IZ 10, variant 4: food ordering)

Transport: TCP, port 8071. Objects are transferred as XML (JAXB, package `jakarta.xml.bind`). You must use ONLY the methods of the `csdev.MessageXml` class; do not work with the socket manually.

## How to send a request (client)

```java
DataInputStream  is = new DataInputStream(new BufferedInputStream(sock.getInputStream()));
DataOutputStream os = new DataOutputStream(new BufferedOutputStream(sock.getOutputStream()));

MessageResult res = MessageXml.query(new MessageMenu(), is, os);
if (res.Error()) { /* res.getErrorMessage() */ }
else { Dish[] dishes = ((MessageMenuResult) res).dishes; }
```

`query` does everything itself: sends the context, waits for the server's acknowledgement, sends the message, receives the response, and validates it against the DTD and XML-schema. A connection error with the server = `IOException`. Any other error (server refused, message failed validation, invalid order) = a result where `res.Error() == true`. For `MessageDisconnect` there is no result; `query` returns null.

## Messages

| Client sends                          | Server responds         | Response contents                     |
|---------------------------------------|-------------------------|---------------------------------------|
| `MessageConnect(nic, fullName)`       | `MessageConnectResult`  | only the error flag                   |
| `MessageMenu()`                       | `MessageMenuResult`     | `Dish[] dishes` (id, name, price)     |
| `MessageOrder(OrderItem[], address)`  | `MessageOrderResult`    | `orderId`, `total`, `String[] lines`  |
| `MessageDisconnect()`                 | none                    |                                       |

The first message is always `MessageConnect`. The nickname is unique among connected clients. The delivery address must not be empty, there must be at least one item, and the portion count must be 1..100.

## What is transmitted over the network (for understanding)

Each message: 4 bytes of length + XML in UTF-8. For one request the server receives TWO messages:
1. `MessageContext` (command number) -> the server responds with `MessageContextResult`;
2. the message itself -> the server responds with the result.

This is needed because the server does not know in advance which class the incoming message will be.

## Validation

Any received message (both by the client and by the server), except registration (Connect, ConnectResult), is validated against `dtd/csdev/*.dtd` and `xml-schema/csdev/*.xsd`. These directories must be in the working directory of the program (the Eclipse project root). Do not change the protocol files (csdev/*, dtd, xml-schema) without coordination.
