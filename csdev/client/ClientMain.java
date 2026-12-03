package csdev.client;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import csdev.*;


public class ClientMain {

	public static void main( String[] args ) {
		if ( args.length < 2 || args.length > 3 ) {
			System.err.println( "Invalid number of arguments\nUse: nic name [host]" );
			return;
		}
		try ( Socket sock = ( args.length == 2 ?
				new Socket( InetAddress.getLocalHost(), Protocol.PORT ) :
				new Socket( args[2], Protocol.PORT ))) {
			System.err.println( "initialized" );
			session( sock, args[0], args[1] );
		} catch ( Exception e ) {
			System.err.println( e );
		} finally {
			System.err.println( "bye..." );
		}
	}

	static void session( Socket s, String nic, String name ) {
		try ( Scanner in = new Scanner( System.in );
			  DataInputStream is = new DataInputStream( new BufferedInputStream( s.getInputStream()));
			  DataOutputStream os = new DataOutputStream( new BufferedOutputStream( s.getOutputStream()))) {

			MessageResult cr = MessageXml.query( new MessageConnect( nic, name ), is, os );
			if ( cr.Error()) {
				System.err.println( "Unable to connect: " + cr.getErrorMessage());
				return;
			}
			System.err.println( "connected" );
			try {
				while ( true ) {
					Message msg = getCommand( in );
					if ( msg == null ) break;
					// query: контекст + сообщение + результат, всё в виде XML с проверкой DTD/XML-schema
					MessageResult res = MessageXml.query( msg, is, os );
					if ( res.Error()) {
						System.err.println( "Error: " + res.getErrorMessage());
					} else if ( res.getID() == Protocol.CMD_MENU ) {
						printMenu(( MessageMenuResult ) res );
					} else if ( res.getID() == Protocol.CMD_ORDER ) {
						printOrder(( MessageOrderResult ) res );
					}
				}
			} finally {
				try {
					MessageXml.query( new MessageDisconnect(), is, os );
				} catch ( IOException e ) { /* связь уже потеряна */ }
			}
		} catch ( Exception e ) {
			System.err.println( e );
		}
	}

	/** @return сообщение для сервера или null для выхода */
	static Message getCommand( Scanner in ) {
		while ( true ) {
			System.out.print( "\n(q)uit/(m)enu/(o)rder >" );
			System.out.flush();
			if ( !in.hasNextLine()) return null;
			String str = in.nextLine().trim();
			if ( str.equals( "q" ) || str.equals( "quit" )) return null;
			if ( str.equals( "m" ) || str.equals( "menu" )) return new MessageMenu();
			if ( str.equals( "o" ) || str.equals( "order" )) {
				Message m = inputOrder( in );
				if ( m != null ) return m;
			} else if ( !str.isEmpty()) {
				System.err.println( "Unknown command!" );
			}
		}
	}

	static MessageOrder inputOrder( Scanner in ) {
		List<OrderItem> items = new ArrayList<OrderItem>();
		System.out.println( "Enter: <dish id> <quantity>, empty line to finish" );
		while ( true ) {
			System.out.print( "item > " );
			if ( !in.hasNextLine()) return null;
			String line = in.nextLine().trim();
			if ( line.isEmpty()) break;
			String[] p = line.split( "\\s+" );
			try {
				items.add( new OrderItem( Integer.parseInt( p[0] ), Integer.parseInt( p[1] )));
			} catch ( Exception e ) {
				System.err.println( "Use format: <dish id> <quantity>" );
			}
		}
		if ( items.isEmpty()) {
			System.err.println( "Order is empty, cancelled" );
			return null;
		}
		System.out.print( "Delivery address: " );
		String address = in.hasNextLine() ? in.nextLine() : "";
		return new MessageOrder( items.toArray( new OrderItem[0] ), address );
	}

	static void printMenu( MessageMenuResult m ) {
		System.out.println( "Menu {" );
		for ( Dish d : m.dishes ) {
			System.out.println( "\t" + d );
		}
		System.out.println( "}" );
	}

	static void printOrder( MessageOrderResult m ) {
		System.out.println( "Order #" + m.orderId + " accepted {" );
		for ( String l : m.lines ) {
			System.out.println( "\t" + l );
		}
		System.out.println( "} Total: " + String.format( "%.2f", m.total ));
	}
}
