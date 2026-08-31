package network;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import network.inetwork.*; 
public class Network implements INetwork {
    private static Network instance;
    private int port = -1;
    private ServerSocketChannel serverSocketChannel;
    private Selector selector;
    private boolean start;
    private ISessionAcceptHandler acceptHandler;
    private Class sessionClone = Session.class;
    private IServerClose serverClose;
    private Thread loopServer;
    private boolean randomKey;
    private SessionManager sessionManager;

    public static Network gI(){
        if(instance == null){
            instance = new Network();
        }
        return instance;
    }

    private Network(){

    }

    @Override
    public INetwork init(){
        try{
            this.selector = Selector.open();
            this.sessionManager = SessionManager.gI();
        }catch(IOException e){
            System.out.println(e.toString());
        }
        this.loopServer = new Thread((Runnable) this, "Network");
        return this;
    }
    @Override
    public INetwork start(int PORT) throws Exception{
        if(PORT < 0){
            throw new Exception("Please initialize the server port!");
        }
        if (this.acceptHandler == null) {
            throw new Exception("AcceptHandler has not been initialized!");
        }
        if (!ISession.class.isAssignableFrom(this.sessionClone)) {
            throw new Exception("The session clone type is invalid!");
        }
        try{
            this.port = PORT;
            this.serverSocketChannel = ServerSocketChannel.open();
            this.serverSocketChannel.configureBlocking(false);
            this.serverSocketChannel.bind( new InetSocketAddress(PORT) );
            this.serverSocketChannel.register(this.selector, 16);
            System.out.println("Server đang mở ở port: " + port);
        }catch(IOException e){
            System.out.println("Error initializing server at port " + PORT);
            System.exit(0);
        }
        this.start = true;
        this.loopServer.start();
        return this;
    }
    @Override
    public void run(){
        while(this.start){
            try{
                this.selector.select();
                for(SelectionKey key : this.selector.selectedKeys()){
                    if(!key.isAcceptable()){
                        continue;
                    }
                    //tạo socket
                    ServerSocketChannel server = (ServerSocketChannel) key.channel();
                    Socket socket = server.accept().socket();
                    
                    //tạo session
                    ISession session = SessionFactory.gI().cloneSession(sessionClone, socket);
                    this.acceptHandler.sessionInit(session);
                    this.sessionManager.putSession(session);
                }
                this.selector.selectedKeys().clear();
            }catch(IOException e){

            }catch(Exception e){
                System.out.println(e.toString());
            }
        }
    }

    @Override
    public INetwork setAcceptHandler(ISessionAcceptHandler handler){ //handler đối tượng chứa logical xử lý sk
        this.acceptHandler = handler;
        return this;
    }

    @Override
    public INetwork setTypeSessionClone(Class var1) throws Exception{
        this.sessionClone = var1;
        return this;
    }
    @Override
    public INetwork setDoSomeThingWhenClose(IServerClose serverClose){
        this.serverClose = serverClose;
        return this;
    }
    @Override
    public INetwork randomKey(boolean isRandom){
        this.randomKey = isRandom;
        return this;
    }
    @Override
    public boolean isRandomKey(){
        return this.randomKey;
    }
}
