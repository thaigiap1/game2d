package network.inetwork;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public interface IMessage {
    //public int read() throws IOException;

    public DataOutputStream writer();
    public DataInputStream reader();

    public byte readByte() throws IOException;
    public String readUTF() throws IOException;

    public void writeUTF(String var1) throws IOException;
    public void writeByte(int var1) throws IOException;
    
    public void cleanup();
     public byte[] getData();
}
