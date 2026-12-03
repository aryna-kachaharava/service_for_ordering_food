package csdev;

import java.io.Serializable;
import jakarta.xml.bind.annotation.XmlAttribute;

public class Dish implements Serializable {

	private static final long serialVersionUID = 1L;

	@XmlAttribute public int id;        // номер блюда в меню
	@XmlAttribute public String name;   // название
	@XmlAttribute public double price;  // цена за одну порцию

	public Dish() { 
	}

	public Dish( int id, String name, double price ) {
		this.id = id;
		this.name = name;
		this.price = price;
	}

	@Override
	public String toString() {
		return id + ". " + name + " - " + String.format( "%.2f", price );
	}
}
