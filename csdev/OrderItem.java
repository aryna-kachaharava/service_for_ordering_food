package csdev;

import java.io.Serializable;
import jakarta.xml.bind.annotation.XmlAttribute;


public class OrderItem implements Serializable {

	private static final long serialVersionUID = 1L;

	@XmlAttribute public int dishId;
	@XmlAttribute public int quantity;

	public OrderItem() {
	}

	public OrderItem( int dishId, int quantity ) {
		this.dishId = dishId;
		this.quantity = quantity;
	}

	@Override
	public String toString() {
		return dishId + " x" + quantity;
	}
}
