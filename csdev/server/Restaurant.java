package csdev.server;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import csdev.Dish;
import csdev.MessageOrder;
import csdev.MessageOrderResult;
import csdev.OrderItem;


class Restaurant {

	private static final String MENU_FILE   = "menu.txt";
	private static final String ORDERS_FILE = "orders.txt";

	private static Dish[] menu = new Dish[0];
	private static int lastOrderId = 0;

	static synchronized void init() {
		List<Dish> list = new ArrayList<Dish>();
		File f = new File( MENU_FILE );
		if ( f.exists() ) {
			try ( BufferedReader br = new BufferedReader(
					new InputStreamReader( new FileInputStream( f ), StandardCharsets.UTF_8 ))) {
				String line;
				while (( line = br.readLine()) != null ) {
					line = line.replace( "\uFEFF", "" ).trim();
					String[] p = line.split( ";" );
					if ( p.length < 2 ) continue;
					try {
						double price = Double.parseDouble( p[1].trim().replace( ',', '.' ));
						if ( price > 0 ) {
							list.add( new Dish( list.size() + 1, p[0].trim(), price ));
						}
					} catch ( NumberFormatException e ) {
						System.err.println( "menu.txt: bad line skipped: " + line );
					}
				}
			} catch ( IOException e ) {
				System.err.println( "Unable to read " + MENU_FILE + ": " + e );
			}
		}
		if ( list.isEmpty() ) {
			String[] names  = { "Pizza Margherita", "Pizza Pepperoni", "Caesar salad",
					"Borscht", "Burger", "French fries", "Pasta Carbonara", "Cola 0.5L", "Tea" };
			double[] prices = { 9.50, 11.00, 7.50, 6.00, 8.50, 3.50, 9.00, 2.00, 1.50 };
			for ( int i = 0; i < names.length; i++ ) {
				list.add( new Dish( i + 1, names[i], prices[i] ));
			}
		}
		menu = list.toArray( new Dish[0] );
		System.err.println( "Menu loaded: " + menu.length + " dishes" );
	}

	static synchronized Dish[] getMenu() {
		return menu.clone(); 
	}

	private static Dish findDish( int id ) {
		for ( Dish d : menu ) {
			if ( d.id == id ) return d;
		}
		return null;
	}

	
	static synchronized MessageOrderResult placeOrder( String nic, String fullName, MessageOrder msg ) {

		if ( msg.address == null || msg.address.trim().isEmpty() ) {
			return new MessageOrderResult( "Delivery address is empty" );
		}
		if ( msg.items == null || msg.items.length == 0 ) {
			return new MessageOrderResult( "Order is empty" );
		}
		double total = 0;
		List<String> lines = new ArrayList<String>();
		for ( OrderItem it : msg.items ) {
			if ( it == null ) {
				return new MessageOrderResult( "Bad order item" );
			}
			Dish d = findDish( it.dishId );
			if ( d == null ) {
				return new MessageOrderResult( "Dish #" + it.dishId + " is not found in menu" );
			}
			if ( it.quantity <= 0 || it.quantity > 100 ) {
				return new MessageOrderResult( "Bad quantity for dish #" + it.dishId + " (must be 1..100)" );
			}
			double sum = d.price * it.quantity;
			total += sum;
			lines.add( d.name + " x" + it.quantity + " = " + String.format( "%.2f", sum ));
		}
		total = Math.round( total * 100 ) / 100.0;

		int id = ++lastOrderId;
		try ( PrintWriter pw = new PrintWriter( new OutputStreamWriter(
				new FileOutputStream( ORDERS_FILE, true ), StandardCharsets.UTF_8 ))) {
			pw.println( "Order #" + id + " | "
					+ new SimpleDateFormat( "yyyy-MM-dd HH:mm:ss" ).format( new Date()) );
			pw.println( "Client : " + nic + " (" + fullName + ")" );
			pw.println( "Address: " + msg.address.trim() );
			for ( String l : lines ) {
				pw.println( "  " + l );
			}
			pw.println( "Total  : " + String.format( "%.2f", total ));
			pw.println();
		} catch ( IOException e ) {
			lastOrderId--;
			return new MessageOrderResult( "Server is unable to save the order" );
		}
		System.err.println( "Order #" + id + " from " + nic + ", total " + String.format( "%.2f", total ));
		return new MessageOrderResult( id, total, lines.toArray( new String[0] ));
	}
}
