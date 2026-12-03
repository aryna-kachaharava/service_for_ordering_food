package csdev;

import java.io.Serializable;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * MessageMenuResult: ответ сервера со списком блюд
 */
@XmlRootElement
public class MessageMenuResult extends MessageResult implements Serializable {

	private static final long serialVersionUID = 1L;

	public Dish[] dishes = null;

	public MessageResult.Data data = new MessageResult.Data();
	protected MessageResult.Data getData() {
		return data;
	}

	public MessageMenuResult() { // нужен для JAXB
	}

	public MessageMenuResult( String errorMessage ) { // Error
		super.setup( Protocol.CMD_MENU, errorMessage );
	}

	public MessageMenuResult( Dish[] dishes ) { // No errors
		super.setup( Protocol.CMD_MENU );
		this.dishes = dishes;
	}

	public String toString() {
		String res = super.toString();
		if ( dishes != null )
			for ( Dish d : dishes )
				res += ", " + d;
		return res;
	}
}
