package server;
import java.io.IOException;
import network.Message;
import network.MySession;
import network.inetwork.IMessageHandler;
import network.inetwork.ISession;


public class Controller implements IMessageHandler{
    private static Controller instance;

    public static Controller gI(){
        if(instance == null){
            instance = new Controller();
        }
        return instance;
    }

    @Override
    public void onMessage(ISession s, Message _msg){
        System.out.println("messageNotLogin");
        MySession _session = (MySession) s;

        try{
            byte cmd = _msg.command;
            switch(cmd){
                case -29:
                    messageNotLogin(_session, _msg);
                    break;
            }
        }catch(Exception e){

        }finally{

        }
    }

    private void messageNotLogin(MySession session, Message msg){
        if(msg != null){
            //nếu format message sai thì disconnect
            try{

                byte cmd = msg.readByte();
                switch(cmd){
                    case 0:// đã có player
                        session.login(msg.readUTF(), msg.readUTF());
                        break;
                    case 1:
                        System.out.print(" controller ");
                        session.register(msg.readUTF(), msg.readUTF(), msg.readUTF());
                        break;
                    case 2: //chưa có player
                }

            }catch(IOException e){
                //chua xong ham nay
                session.disconnect();
            }
        }
    }
}
