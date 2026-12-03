package csdev;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;

import org.xml.sax.EntityResolver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

public abstract class MessageXml implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final String DTD_DIR = "dtd/csdev/";
	private static final String XSD_DIR = "xml-schema/csdev/";

	private static final int MAX_FRAME = 1024 * 1024;

	public MessageXml() {
	}

	private static final ConcurrentHashMap<Class<?>, JAXBContext> contexts =
			new ConcurrentHashMap<Class<?>, JAXBContext>();

	private static JAXBContext context( Class<?> c ) throws JAXBException {
		JAXBContext ctx = contexts.get( c );
		if ( ctx == null ) {
			ctx = JAXBContext.newInstance( c );
			contexts.put( c, ctx );
		}
		return ctx;
	}

	public static String toXmlString( MessageXml msg ) throws JAXBException {
		StringWriter w = new StringWriter();
		context( msg.getClass()).createMarshaller().marshal( msg, w );
		return w.toString();
	}

	public static MessageXml fromXmlString( Class<? extends MessageXml> what, String xml )
			throws JAXBException {
		return ( MessageXml ) context( what ).createUnmarshaller().unmarshal( new StringReader( xml ));
	}


	public static void writeMsg( DataOutputStream os, MessageXml msg ) throws IOException {
		byte[] raw;
		try {
			raw = toXmlString( msg ).getBytes( StandardCharsets.UTF_8 );
		} catch ( JAXBException e ) {
			throw new IOException( "Cannot convert message to XML: " + e, e );
		}
		os.writeInt( raw.length );
		os.write( raw );
		os.flush();
	}


	public static MessageXml readMsg( DataInputStream is, Class<? extends MessageXml> what )
			throws IOException, InvalidMessageException {
		int length = is.readInt();
		if ( length <= 0 || length > MAX_FRAME ) {
			throw new IOException( "Bad message length: " + length );
		}
		byte[] raw = new byte[length];
		is.readFully( raw );
		String xml = new String( raw, StandardCharsets.UTF_8 );

		if ( xml.contains( "<!DOCTYPE" ) || xml.contains( "<!ENTITY" )) {
			throw new InvalidMessageException( "DOCTYPE and ENTITY are not allowed" );
		}
		if ( needCheck( what )) {
			String err = validate( xml, what );
			if ( err != null ) {
				throw new InvalidMessageException( err );
			}
		}
		try {
			return fromXmlString( what, xml );
		} catch ( JAXBException e ) {
			throw new InvalidMessageException( "Cannot read XML: " + e );
		}
	}


	private static boolean needCheck( Class<? extends MessageXml> what ) {
		return what != MessageConnect.class && what != MessageConnectResult.class;
	}

	private static final Object sync_validate = new Object();
	private static final Map<String, Schema> schemas = new HashMap<String, Schema>();

	
	public static String validate( String xml, Class<? extends MessageXml> what ) {
		synchronized ( sync_validate ) {
			String name = what.getSimpleName();
			String err = validateDtd( xml, name );
			if ( err == null ) {
				err = validateXsd( xml, name );
			}
			return err;
		}
	}

	private static String validateDtd( String xml, String name ) {
		final File dtd = new File( DTD_DIR + name + ".dtd" );
		if ( !dtd.isFile()) {
			return "DTD file not found: " + dtd.getPath();
		}
		int end = xml.indexOf( "?>" );
		String body = ( xml.startsWith( "<?xml" ) && end >= 0 ) ? xml.substring( end + 2 ) : xml;
		String root = Character.toLowerCase( name.charAt( 0 )) + name.substring( 1 );
		String doc = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><!DOCTYPE " + root
				+ " SYSTEM \"" + name + ".dtd\">" + body;
		try {
			DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
			f.setValidating( true );
			DocumentBuilder b = f.newDocumentBuilder();
			b.setErrorHandler( new ErrorHandler() {
				public void warning( SAXParseException e ) { }
				public void error( SAXParseException e ) throws SAXException { throw e; }
				public void fatalError( SAXParseException e ) throws SAXException { throw e; }
			});
			b.setEntityResolver( new EntityResolver() {
				public InputSource resolveEntity( String publicId, String systemId ) throws IOException {
					return new InputSource( new FileInputStream( dtd ));
				}
			});
			b.parse( new InputSource( new StringReader( doc )));
			return null;
		} catch ( SAXException | IOException | ParserConfigurationException e ) {
			return "DTD: " + e.getMessage();
		}
	}

	private static String validateXsd( String xml, String name ) {
		try {
			Schema schema = schemas.get( name );
			if ( schema == null ) {
				File f = new File( XSD_DIR + name + ".xsd" );
				if ( !f.isFile()) {
					return "XML-schema file not found: " + f.getPath();
				}
				schema = SchemaFactory.newInstance( XMLConstants.W3C_XML_SCHEMA_NS_URI ).newSchema( f );
				schemas.put( name, schema );
			}
			schema.newValidator().validate( new StreamSource( new StringReader( xml )));
			return null;
		} catch ( SAXException | IOException e ) {
			return "XML-schema: " + e.getMessage();
		}
	}



	public static Class<? extends Message> classById( byte id ) {
		switch ( id ) {
			case Protocol.CMD_CONNECT:    return MessageConnect.class;
			case Protocol.CMD_DISCONNECT: return MessageDisconnect.class;
			case Protocol.CMD_MENU:       return MessageMenu.class;
			case Protocol.CMD_ORDER:      return MessageOrder.class;
			default:                      return null;
		}
	}

	/** Класс результата по идентификатору сообщения (null - результата нет) */
	public static Class<? extends MessageResult> classResultById( byte id ) {
		switch ( id ) {
			case Protocol.CMD_CONTEXT:    return MessageContextResult.class;
			case Protocol.CMD_CONNECT:    return MessageConnectResult.class;
			case Protocol.CMD_MENU:       return MessageMenuResult.class;
			case Protocol.CMD_ORDER:      return MessageOrderResult.class;
			default:                      return null;
		}
	}


	public static MessageResult errorResultById( byte id, String text ) {
		switch ( id ) {
			case Protocol.CMD_CONTEXT:    return new MessageContextResult( text );
			case Protocol.CMD_CONNECT:    return new MessageConnectResult( text );
			case Protocol.CMD_MENU:       return new MessageMenuResult( text );
			case Protocol.CMD_ORDER:      return new MessageOrderResult( text );
			default:                      return null;
		}
	}


	
	public static MessageResult query( Message msg, DataInputStream is, DataOutputStream os )
			throws IOException {
		byte id = msg.getID();

		writeMsg( os, new MessageContext( msg ));
		try {
			MessageContextResult cr = ( MessageContextResult ) readMsg( is, MessageContextResult.class );
			if ( cr.Error()) {
				return errorResultById( id, cr.getErrorMessage());
			}
		} catch ( InvalidMessageException e ) {
			return errorResultById( id, "Invalid server response: " + e.getMessage());
		}

		writeMsg( os, msg );
		Class<? extends MessageResult> what = classResultById( id );
		if ( what == null ) {
			return null;
		}
		try {
			MessageResult res = ( MessageResult ) readMsg( is, what );
			if ( res.getID() != id ) {
				return errorResultById( id, "Invalid server response: wrong message ID" );
			}
			return res;
		} catch ( InvalidMessageException e ) {
			return errorResultById( id, "Invalid server response: " + e.getMessage());
		}
	}


	
	public static Message getMessage( DataInputStream is, DataOutputStream os ) throws IOException {


		MessageContext ctx;
		try {
			ctx = ( MessageContext ) readMsg( is, MessageContext.class );
		} catch ( InvalidMessageException e ) {
			writeMsg( os, new MessageContextResult( "Invalid context: " + e.getMessage()));
			return null;
		}
		Class<? extends Message> what = ( ctx.classID == null ) ? null : classById( ctx.classID );
		if ( what == null ) {
			writeMsg( os, new MessageContextResult( "Invalid XML-class ID" ));
			return null;
		}
		byte id = ctx.classID;
		writeMsg( os, new MessageContextResult());

		try {
			Message msg = ( Message ) readMsg( is, what );
			if ( msg.getID() != id ) {
				throw new InvalidMessageException( "Message ID does not match its class" );
			}
			return msg;
		} catch ( InvalidMessageException e ) {
			MessageResult err = errorResultById( id, "Invalid message: " + e.getMessage());
			if ( err != null ) {
				writeMsg( os, err );
				return null;
			}
			return new MessageDisconnect(); 		
			}
	}

	public static void answer( MessageResult msg, DataOutputStream os ) throws IOException {
		writeMsg( os, msg );
	}
}
