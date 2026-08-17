package network.inetwork;

import java.io.DataOutputStream;

public interface IMessage {
    //public int read() throws IOException;

    public DataOutputStream writer();
    public void cleanup();
     public byte[] getData();
}
