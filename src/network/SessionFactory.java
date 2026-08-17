package network;

import java.net.Socket;
import network.inetwork.ISession;

//nhận vào một Class Session và một Socket
//=>  rồi tạo object Session tương ứng.
public class SessionFactory {

    private static SessionFactory instance;
    public  static SessionFactory gI(){
        if(instance == null){
            instance = new SessionFactory();
        }
        return instance;
    }
    //clazz = session.class
    public ISession cloneSession(Class clazz, Socket socket) throws Exception{
        return (ISession)clazz.getConstructor(Socket.class) //tìm constructor truyền class socket
                              .newInstance(socket);// gọi constructor vừa tìm dc và truyền socket
    }
}
