package csdev;

import java.io.Serializable;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class MessageConnect extends Message implements Serializable {

	private static final long serialVersionUID = 1L;

	public String userNic;
	public String userFullName;

	public Message.Data data = new Message.Data();
	protected Message.Data getData() {
		return data;
	}

	public MessageConnect() {
		//super.setup( Protocol.CMD_CONNECT );
	}

	public MessageConnect( String userNic, String userFullName ) {
		super.setup( Protocol.CMD_CONNECT );
		this.userNic = userNic;
		this.userFullName = userFullName;
	}

	public String toString() {
		return super.toString() + ", " + userNic + ", " + userFullName;
	}
}
