# Service for Ordering Food

Client-server food ordering system with XML messaging via JAXB and validation using DTD and XML-Schema. Course project — Variant 4 ("Food ordering over network", IZ 10).

## Project Structure

The project has the following layout: `src/csdev/server/ServerMain.java` is the server entry point, `src/csdev/client/ClientMain.java` is the console client, and `src/csdev/XMLTest.java` is a protocol test that runs without network. The `dtd/` folder contains DTD schemas, `xml-schema/` contains XSD schemas, and `lib/` contains libraries such as JAXB. In the root you will find `menu.txt` (menu in "Name;price" format), `orders.txt` (saved orders), `PROTOCOL.md` (protocol description), `compile.cmd`, `server.cmd`, `client.cmd` for Windows, and this `README.md`. Note that `dtd/`, `xml-schema/`, and `lib/` must be in the project root because they are read relative to the working directory.

## Running in Eclipse

Import the project via File → Import → General → Existing Projects into Workspace and select the folder. Then run the server by right-clicking `csdev/server/ServerMain.java` → Run As → Java Application. Run the protocol test the same way via `csdev/XMLTest.java`. Run the client via `csdev/client/ClientMain.java` with arguments `nick name [host]`.

## Running from Command Line (Windows)

Use `compile.cmd` to compile, `server.cmd` to start the server, and `client.cmd <nick> <name> [host]` to start the client. Always run from the project root so that `dtd/`, `xml-schema/`, `lib/`, and `menu.txt` are found.

## Data Files

`menu.txt` stores the menu with one item per line in the format `Name;price` in UTF-8, for example "Пицца Маргарита;450", "Бургер Классический;320", "Кола 0.5;120". `orders.txt` is appended by the server each time an order is confirmed.

## Protocol

The full specification is in `PROTOCOL.md`. Briefly, the exchange has four steps. First, the client sends `<hello nick="..." name="..."/>` and the server replies `<hello-ack/>`. Second, the client sends `<get-menu/>` and the server replies `<menu>...</menu>`. Third, the client sends `<order>...</order>` and the server replies `<order-accepted id="..."/>` or `<error .../>`. Fourth, the client sends `<bye/>` and the server closes the connection. Transport is TCP on default port 5555, encoding is UTF-8, and each message is a standalone XML document validated against DTD or XSD.

## XML Validation

Incoming messages are validated two ways. DTD files in `dtd/` are applied via `DocumentBuilderFactory` with `setValidating(true)`. XSD files in `xml-schema/` are applied via `SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)`, then `schema.newValidator().validate(new StreamSource(new File("order.xml")))`. If a document fails validation, the server responds with `<error code="invalid-xml" .../>` and keeps the connection open.

## JAXB

Models are annotated with `@XmlRootElement`, `@XmlElement`, and `@XmlAttribute`. To marshal, create `JAXBContext.newInstance(Order.class)`, get a `Marshaller`, set `Marshaller.JAXB_FORMATTED_OUTPUT` to true, and call `marshal(order, new File("order.xml"))`. To unmarshal, call `ctx.createUnmarshaller().unmarshal(new File("order.xml"))` and cast to `Order`. For JDK 11+ the JAXB libraries are in `lib/` and added to the classpath by `compile.cmd`.

## Testing

`csdev/XMLTest.java` serializes sample messages to XML, validates them against DTD and XSD, unmarshals them back, and checks the fields. It requires no network and is launched via Run As → Java Application in Eclipse or via `java -cp ... csdev.XMLTest`.

## Common Issues

If you see `fatal: not a git repository`, run `git init` in the project root. If you see `FileNotFoundException: menu.txt`, launch from the project root. If you see `JAXBException`, add `lib/*` to the classpath. If you see `SAXParseException` during validation, check the root element and attributes against the schema. If you see `Connection refused`, start the server and verify the port.

## Author

Aryna Kachaharava — Variant 4, IZ 10. Repository: https://github.com/aryna-kachaharava/service_for_ordering_food

## License

Created for educational purposes. Free to use and modify.
