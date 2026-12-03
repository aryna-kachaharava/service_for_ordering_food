package csdev;


interface CMD {
	byte CMD_CONTEXT    = 1, // служебное: клиент сообщает серверу класс следующего сообщения
	     CMD_CONNECT    = 2, // подключиться к серверу
	     CMD_DISCONNECT = 3, // отключиться
	     CMD_MENU       = 4, // получить меню
	     CMD_ORDER      = 5; // сделать заказ
}


interface RESULT {
	int RESULT_CODE_OK    = 0,
	    RESULT_CODE_ERROR = -1;
}


interface PORT {
	int PORT = 8071;
}

public class Protocol implements CMD, RESULT, PORT {
	public static final byte CMD_MIN = CMD_CONTEXT,
	                         CMD_MAX = CMD_ORDER;

	public static boolean validID( byte id ) {
		return id >= CMD_MIN && id <= CMD_MAX;
	}
}
