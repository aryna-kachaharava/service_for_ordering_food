package csdev;

import java.io.Serializable;
import jakarta.xml.bind.annotation.XmlRootElement;


@XmlRootElement
public class MessageDisconnect extends Message implements Serializable {
		
	private static final long serialVersionUID = 1L;
	
	public Message.Data data = new Message.Data();
	protected Message.Data getData() {
		return data;
	}
	
	public MessageDisconnect() {
		super.setup( Protocol.CMD_DISCONNECT );
	}
}

