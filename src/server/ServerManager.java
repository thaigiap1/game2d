package server;


import network.Network;
import network.inetwork.*;
import network.MessageSendCollect;
import network.MyKeyHandler;
import network.MySession;
public class ServerManager {

    public static String NAME_SERVER = "Game Server";
    public static String NAME = "Game AI";

    public static  int PORT = 8080;
    public static String IP = "GameOnline";
    private static ServerManager instance;
    public static boolean isRunning;

    public ServerManager init(){
        Manager.gI();
        return this;
    }
    
    public static ServerManager gI(){   
        if(instance == null){
            instance = new ServerManager();
        }
        return instance;
    }
    
    public static void main(String[] args){
        ServerManager.gI().init().run();
    }
    
    public void run(){
        isRunning = true;
        activeServerSocket();
    
    }

    public void activeServerSocket(){
        try{
            Network.gI().init()  // → Khởi tạo Network
                        .setAcceptHandler(  //→ Đăng ký xử lý khi Client connect/disconnect
                            new ISessionAcceptHandler(){ 
                                @Override
                                public void sessionInit(ISession session){
                                    // cấu hình session sau khi client vừa connect
                                    session.setSendCollect(new MessageSendCollect()) //-> ai giải mã
                                           .setMessageHandler(Controller.gI()) // -> giai mã xong ai xử lý
                                          
                                           .setKeyHandler(new MyKeyHandler()) //  → Quy định cách xử lý key của Session
                                           .startCollect(); //  → Bắt đầu luồng nhận Message
                                }

                                // @Override
                                // public void sessionDisconnect(ISession session){
                                //    // Client.gI().kickSession((MySession) session);  //→ Xóa/kick Session khỏi hệ thống Client
                           
                                // }
                                

                           }
                       )
                        .setTypeSessionClone(MySession.class)  //→ Quy định Session được tạo là MySession
                        // .setDoSomeThingWhenClose(  //→ Quy định việc cần làm khi Server đóng
                        //     new IServerClose() {
                        //         @Override
                        //         public void serverClose() {
                        //               System.out.println("SERVER CLOSE");
                        //              System.exit(0);
                        //         }
                        //     }
                        //)
                        .randomKey(true)
                        .start(PORT);  // → Bắt đầu lắng nghe Client
        }catch(Exception e){
            System.out.println("Loi khi khoi dong may chu: " + e.getMessage());
        }
    }
}
