package network.inetwork;

public interface INetwork  extends Runnable{
    public INetwork init();
    public INetwork start(int var1) throws Exception;
    public INetwork setAcceptHandler(ISessionAcceptHandler var1);
    public INetwork setTypeSessionClone(Class var1) throws Exception;
    public INetwork setDoSomeThingWhenClose(IServerClose var1);
    public INetwork randomKey(boolean var1);
    public boolean isRandomKey();
}
