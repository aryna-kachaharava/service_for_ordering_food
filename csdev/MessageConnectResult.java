package csdev;

import java.io.Serializable;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class MessageConnectResult extends MessageResult implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	public MessageResult.Data data = new MessageResult.Data(); 
	protected MessageResult.Data getData() {
		return data;
	}
	
	public MessageConnectResult( String errorMessage ) { // Error
		super.setup( Protocol.CMD_CONNECT, errorMessage );
	}
	
	public MessageConnectResult() { // No error
		super.setup( Protocol.CMD_CONNECT );
	}
}