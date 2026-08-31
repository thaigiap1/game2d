package network;
import java.io.DataInputStream;
import java.io.IOException;
import java.net.Socket;
import network.inetwork.IMessageHandler;
import network.inetwork.IMessageSendCollect;
import network.inetwork.ISession;
public final class Collector implements Runnable {
    private ISession session; //đại diện client nào
    private IMessageSendCollect collect; // gán MessageSendCollect cc xử lý mã hóa 
    private IMessageHandler messageHandler; // mã hóa xong sẽ xử lý ntn
    private DataInputStream dis; // cc tiện ích xử lý data cần truyền InputStream
 
    public Collector(ISession session, Socket socket){  // cần session và socket để biết connect , lấy data
        this.session = session;
        this.setSocket(socket);
    }

    public Collector setSocket(Socket socket){
        try{
            this.dis = new DataInputStream(socket.getInputStream()); //lấy data byte[] dạng InputStream ném vào DataInputStream
        }catch(IOException e){

        }
        return this;
    }
    
    public void setCollect(IMessageSendCollect collect){
        this.collect = collect;
    }

    public void setMessageHandler(IMessageHandler handler){
        this.messageHandler = handler;
    }
    @Override
    public void run(){
        try{
            while(this.session != null && this.session.isConnected()){
                Message msg = this.collect.readMessage(this.session, this.dis);
                if(msg.command == -27){
                    this.session.sendKey();
                }else {
                    System.out.println("đã nhận -29");
                   this.messageHandler.onMessage(this.session, msg);
                }
            }
        }catch(Exception e){

        }
    }
}
