package services;

import network.Message;
import network.MySession;

public class Service {
    private static Service instance;

    public static Service gI() {
        if (instance == null) {
            instance = new Service();
        }
        return instance;
    }


    //send
    public void sendThongBaoOK(MySession session, String text){
        
        try{
           Message msg = new Message(-26);
           msg.writeUTF(text);
           session.sendMessage(msg);
           msg.cleanup();
        }catch(Exception e){
            
        }
    }
    public void sendAuthResult(MySession session,int option, int res, String text){
        try{
            Message msg = new Message(-29);
            msg.writeByte(option); 
            msg.writeByte(res);
            msg.writeUTF(text);
            session.doSendMessage(msg);
            msg.cleanup();
        }catch(Exception e){

        }
    }

   
}
