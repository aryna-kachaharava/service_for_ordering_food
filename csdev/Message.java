package csdev;

import java.io.Serializable;
import jakarta.xml.bind.annotation.XmlAttribute;


public abstract class Message extends MessageXml implements Serializable {

    public static class Data implements Serializable {

		private static final long serialVersionUID = 1L;

		protected byte id;

		@XmlAttribute
		public byte getID() {
			return id;
		}
		public void setID(byte id) {
			this.id = id;
		}
		public Data() {
		}

		public String toString() {
			return "" + id;
		}
    }

	private static final long serialVersionUID = 1L;

	protected abstract Message.Data getData();

	public byte getID() {
		return getData().getID();
	}

	protected Message() {
	}

	protected void setup( byte id ) {
		getData().setID(id);
	}

	public String toString() {
		return getData().toString();
	}
}
