package network.inetwork;
import network.Message;

public interface ISession {
    public ISession setMessageHandler(IMessageHandler var1);
    public ISession setSendCollect(IMessageSendCollect var1);
    public ISession setKeyHandler(IKeySessionHandler var1);

    public ISession startCollect();
    public ISession startSend();

    public boolean isConnected();
    public void disconnect();
    //key
    public void sendKey() throws Exception;
    public byte[] getKey();
    public boolean sentKey();
    //gửi
    public void sendMessage(Message var1);
    public void doSendMessage(Message var1) throws Exception;

    public void setSentKey(boolean var1);
}