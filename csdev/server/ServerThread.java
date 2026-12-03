package csdev.server;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

import csdev.*;


class ServerThread extends Thread {

	private final Socket sock;
	private final InetAddress addr;
	private DataOutputStream os;
	private DataInputStream is;

	private String userNic = null;
	private String userFullName = null;

	ServerThread( Socket s ) {
		sock = s;
		addr = s.getInetAddress();
		this.setDaemon( true );
	}

	@Override
	public void run() {
		try {
			os = new DataOutputStream( new BufferedOutputStream( sock.getOutputStream()));
			is = new DataInputStream( new BufferedInputStream( sock.getInputStream()));

			while ( true ) {
				Message msg = MessageXml.getMessage( is, os );
				if ( msg == null ) continue;

				switch ( msg.getID()) {
					case Protocol.CMD_CONNECT:
						if ( !connect(( MessageConnect ) msg )) return;
						break;
					case Protocol.CMD_DISCONNECT:
						return;
					case Protocol.CMD_MENU:
						menu();
						break;
					case Protocol.CMD_ORDER:
						order(( MessageOrder ) msg );
						break;
				}
			}
		} catch ( IOException e ) {
		} finally {
			disconnect();
		}
	}

	private boolean connect( MessageConnect msg ) throws IOException {
		if ( userNic != null ) {
			MessageXml.answer( new MessageConnectResult( "Already connected as " + userNic ), os );
			return true;
		}
		if ( msg.userNic == null || msg.userNic.trim().isEmpty()) {
			MessageXml.answer( new MessageConnectResult( "Empty user nick" ), os );
			return false;
		}
		String nic = msg.userNic.trim();
		if ( ServerMain.registerUser( nic, this ) != null ) {
			MessageXml.answer( new MessageConnectResult( "User '" + nic + "' is already connected" ), os );
			return false;
		}
		userNic = nic;
		userFullName = msg.userFullName;
		System.err.println( "User '" + userFullName + "' registered as '" + nic + "'" );
		MessageXml.answer( new MessageConnectResult(), os );
		return true;
	}

	private void menu() throws IOException {
		if ( userNic == null ) {
			MessageXml.answer( new MessageMenuResult( "Not connected" ), os );
			return;
		}
		MessageXml.answer( new MessageMenuResult( Restaurant.getMenu()), os );
	}

	private void order( MessageOrder msg ) throws IOException {
		if ( userNic == null ) {
			MessageXml.answer( new MessageOrderResult( "Not connected" ), os );
			return;
		}
		MessageXml.answer( Restaurant.placeOrder( userNic, userFullName, msg ), os );
	}

	private boolean disconnected = false;

	public synchronized void disconnect() {
		if ( disconnected ) return;
		disconnected = true;
		System.err.println( addr.getHostName() + " disconnected" );
		if ( userNic != null ) {
			ServerMain.unregisterUser( userNic, this );
			userNic = null;
		}
		try { if ( os != null ) os.close(); } catch ( IOException e ) { }
		try { if ( is != null ) is.close(); } catch ( IOException e ) { }
		try { sock.close(); } catch ( IOException e ) { }
	}
}
