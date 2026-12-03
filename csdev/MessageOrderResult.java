package csdev;

import java.io.Serializable;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class MessageOrderResult extends MessageResult implements Serializable {

	private static final long serialVersionUID = 1L;

	public int orderId;       // номер заказа
	public double total;      // итоговая стоимость
	public String[] lines;    // строки чека: "Название x2 = 900.00"

	public MessageResult.Data data = new MessageResult.Data();
	protected MessageResult.Data getData() {
		return data;
	}

	public MessageOrderResult() {
	}

	public MessageOrderResult( String errorMessage ) { 
		super.setup( Protocol.CMD_ORDER, errorMessage );
	}

	public MessageOrderResult( int orderId, double total, String[] lines ) { 
		super.setup( Protocol.CMD_ORDER );
		this.orderId = orderId;
		this.total = total;
		this.lines = lines;
	}

	public String toString() {
		String res = super.toString() + ", " + orderId + ", " + total;
		if ( lines != null )
			for ( String l : lines )
				res += ", " + l;
		return res;
	}
}
