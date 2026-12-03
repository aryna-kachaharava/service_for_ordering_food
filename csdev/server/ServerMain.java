package csdev.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

import csdev.Protocol;

public class ServerMain {

	private static final int MAX_USERS = 100;

	private static volatile boolean stopFlag = false;

	private static final ConcurrentHashMap<String, ServerThread> users =
			new ConcurrentHashMap<String, ServerThread>();

	public static void main( String[] args ) {
		Restaurant.init();
		try ( ServerSocket serv = new ServerSocket( Protocol.PORT )) {
			serv.setSoTimeout( 1000 );
			System.err.println( "initialized, port " + Protocol.PORT );
			startStopThread();
			while ( !stopFlag ) {
				Socket sock;
				try {
					sock = serv.accept();
				} catch ( SocketTimeoutException e ) {
					continue;
				}
				if ( users.size() < MAX_USERS ) {
					System.err.println( sock.getInetAddress().getHostName() + " connected" );
					new ServerThread( sock ).start();
				} else {
					System.err.println( sock.getInetAddress().getHostName() + " connection rejected" );
					sock.close();
				}
			}
		} catch ( IOException e ) {
			System.err.println( e );
		} finally {
			for ( ServerThread t : users.values()) {
				t.disconnect();
			}
			System.err.println( "stopped" );
		}
	}

	private static void startStopThread() {
		Thread t = new Thread( new Runnable() {
			public void run() {
				System.err.println( "Enter 'q' or 'quit' to stop server\n" );
				Scanner in = new Scanner( System.in );
				while ( in.hasNextLine()) {
					String s = in.nextLine().trim();
					if ( s.equals( "q" ) || s.equals( "quit" )) {
						System.err.println( "stop server..." );
						stopFlag = true;
						return;
					}
				}
			}
		});
		t.setDaemon( true );
		t.start();
	}

	/** @return null если ник свободен и пользователь зарегистрирован, иначе уже существующий поток */
	static ServerThread registerUser( String nic, ServerThread user ) {
		return users.putIfAbsent( nic, user );
	}

	static void unregisterUser( String nic, ServerThread user ) {
		users.remove( nic, user );
	}
}
