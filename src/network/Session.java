package network;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;
import network.inetwork.IKeySessionHandler;
import network.inetwork.IMessageHandler;
import network.inetwork.IMessageSendCollect;
import network.inetwork.ISession;
import utils.StringUtil;

public class Session implements ISession{
    private static ISession instance;

    private Socket socket;
    private boolean connected;
    private String ip;
    private Collector collector; // nhận
    private Sender sender; // gửi
    private final Thread tSender;
    private final Thread tCollector;
    private IKeySessionHandler keyHandler;
    private byte[] KEYS = "NRO".getBytes();
    private boolean sentKey;
    public static ISession gI() throws Exception{
        if(instance == null){
            throw new Exception("Instance has not been initialized!");
        }

        return instance;
    }

    public Session(Socket socket){
        this.socket = socket;
        try{
            this.socket.setSendBufferSize(0x100000);
            this.socket.setReceiveBufferSize(0x100000);
        }catch(SocketException se){

        }
        this.connected = true;
        //                  /192.168.1.10:54321            ->     /192.168.1.10 -> "/192.168.1.10"  ->   "192.168.1.10"
        this.ip = ((InetSocketAddress)socket.getRemoteSocketAddress()).getAddress().toString().replace("/", "");
        System.out.println("Client[ " + this.ip + " ] : Connected" );

        //                     gán socket cho sender để sender bt gửi cho ai   :   tạo sender cho session này và gán socket
        this.sender = this.sender != null ? this.sender.setSocket(this.socket) : new Sender(this, this.socket);
        this.collector = this.collector != null ? this.collector.setSocket(this.socket) : new Collector(this, this.socket);

        this.tSender = new Thread((Runnable)(this.sender != null ? this.sender.setSocket(this.socket) : (this.sender = new Sender(this, this.socket))), "Sender - IP : " + this.ip);
        this.tCollector = new Thread((Runnable)(this.collector != null ? this.collector.setSocket(this.socket) : (this.collector = new Collector(this, this.socket))), "Collector - IP : " + this.ip);
    }
    @Override
    public ISession setSendCollect(IMessageSendCollect collect){ //gán object quy định cách gửi/nhận packet
        this.sender.setSend(collect);
        this.collector.setCollect(collect);
        return this;
    }
    @Override
    public ISession setMessageHandler(IMessageHandler handler){
        this.collector.setMessageHandler(handler);
        return this;
    }

    @Override
    public ISession setKeyHandler(IKeySessionHandler handler){
        this.keyHandler = handler;
        return this;
    }

    @Override
    public ISession startCollect(){
        this.tCollector.start();
        return this;
    }
     @Override
    public ISession startSend(){
        this.tSender.start();
        return this;
    }
    @Override
    public boolean isConnected(){
        return this.connected;
    }

    @Override
    public void sendKey() throws Exception{
        if(this.keyHandler == null){
             throw new Exception("Key handler has not been initialized!");
        }
        if(Network.gI().isRandomKey()){
            this.KEYS = StringUtil.randomText(7).getBytes();
        }
        this.keyHandler.sendKey(this);
    }
    @Override
    public byte[] getKey(){
        return this.KEYS;
    }
    @Override
    public void doSendMessage(Message msg) throws Exception{
        this.sender.doSendMessage(msg);
    }
    @Override
    public void setSentKey(boolean sent){
        this.sentKey = sent;
    }
    @Override
    public void sendMessage(Message msg) {
        if (this.isConnected() && msg != null) {
            this.sender.sendMessage(msg);
        }
    }

       @Override
    public boolean sentKey() {
        return this.sentKey;
    }
    @Override
    public void disconnect(){
        this.connected = false;
        this.sentKey = false;
        
    }
}
