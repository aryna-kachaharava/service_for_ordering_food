package csdev;


public class XMLTest {

	static void test( MessageXml msg ) throws Exception {
		String xml = MessageXml.toXmlString( msg );
		String err = MessageXml.validate( xml, msg.getClass());
		MessageXml back = MessageXml.fromXmlString( msg.getClass(), xml );
		System.out.println( msg.getClass().getSimpleName() + ( err == null ? "  VALID" : "  INVALID: " + err ));
		System.out.println( "  " + xml );
		System.out.println( "  write: " + msg );
		System.out.println( "  read : " + back );
	}

	public static void main( String[] args ) throws Exception {
		test( new MessageContext( new MessageMenu()));
		test( new MessageContextResult());
		test( new MessageContextResult( "Error id" ));
		test( new MessageConnect( "ivan", "Ivan Petrov" ));
		test( new MessageConnectResult());
		test( new MessageConnectResult( "Error connect" ));
		test( new MessageDisconnect());
		test( new MessageMenu());
		test( new MessageMenuResult( new Dish[] { new Dish( 1, "Pizza", 9.5 ), new Dish( 2, "Tea", 1.5 ) }));
		test( new MessageMenuResult( "Error menu" ));
		test( new MessageOrder( new OrderItem[] { new OrderItem( 1, 2 ), new OrderItem( 2, 1 ) }, "Lenina 5" ));
		test( new MessageOrderResult( 1, 22.5, new String[] { "Pizza x2 = 19.00", "Tea x1 = 1.50" }));
		test( new MessageOrderResult( "Error order" ));
	}
}
