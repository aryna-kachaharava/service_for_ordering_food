package csdev;

import java.io.Serializable;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class MessageOrder extends Message implements Serializable {

	private static final long serialVersionUID = 1L;

	public OrderItem[] items;
	public String address;

	public Message.Data data = new Message.Data();
	protected Message.Data getData() {
		return data;
	}

	public MessageOrder() { 
	}

	public MessageOrder( OrderItem[] items, String address ) {
		super.setup( Protocol.CMD_ORDER );
		this.items = items;
		this.address = address;
	}

	public String toString() {
		String res = super.toString() + ", " + address;
		if ( items != null )
			for ( OrderItem it : items )
				res += ", " + it;
		return res;
	}
}
