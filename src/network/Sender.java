package network;
import network.inetwork.IMessageSendCollect;
import network.inetwork.ISession;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;
public class Sender implements Runnable{
    private ISession session;
    private DataOutputStream dos;
    private BlockingDeque<Message> messages;
     private IMessageSendCollect sendCollect;
    public Sender(ISession session, Socket socket){
        if (session == null) {
            throw new NullPointerException("session is marked non-null but is null");
        }
        if (socket == null) {
            throw new NullPointerException("socket is marked non-null but is null");
        }

        try{
            this.session = session;
             this.messages = new LinkedBlockingDeque<Message>();
            this.setSocket(socket);
        }catch(Exception e){

        }
    }

    public Sender setSocket(Socket socket){
         if (socket == null) {
            throw new NullPointerException("socket is marked non-null but is null");
        }
        try {
            this.dos = new DataOutputStream(socket.getOutputStream());
        } catch (IOException iOException) {
        }
        return this;
    }
     public synchronized void doSendMessage(Message message) throws Exception {
        this.sendCollect.doSendMessage(this.session, this.dos, message);
    }
    @Override
    public void run(){
        try{
            while(this.session.isConnected()){
                while(!this.messages.isEmpty()){
                    Message msg = this.messages.poll(5L, TimeUnit.SECONDS);// thử lấy nếu rỗng chờ 5s
                    if(msg == null) continue;
                    this.doSendMessage(msg);
                    msg.cleanup();
                }
                TimeUnit.MILLISECONDS.sleep(10L);
            }
        }catch (Exception exception) {
        }
    }
    public void setSend(IMessageSendCollect sendCollect) {
        this.sendCollect = sendCollect;
    }
     public void sendMessage(Message msg) {
        try {
            if (this.session.isConnected()) {
                this.messages.add(msg);
            }
        } catch (Exception exception) {
        }
    }
}
