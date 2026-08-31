package network;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import network.inetwork.IMessage;

public class Message implements IMessage{
    public byte command;
    private ByteArrayInputStream is;
    private DataInputStream dis;
    private ByteArrayOutputStream os;
    private DataOutputStream dos;
    public Message(int command){
        this((byte)command);

    }
    public Message(byte command){
        this.command = command;
        this.os = new ByteArrayOutputStream();
        this.dos = new DataOutputStream(this.os);
    }
    public Message(byte command, byte[] data){
        this.command = command;
        this.is = new ByteArrayInputStream(data);
        this.dis = new DataInputStream(this.is);
    }
    @Override
    public DataOutputStream writer(){
        return this.dos;
    }
    @Override
    public DataInputStream reader() {
        return this.dis;
    }
    @Override
    public byte readByte() throws IOException {
        return this.reader().readByte();
    }
    @Override
    public String readUTF() throws IOException {
        return this.reader().readUTF();
    }
    @Override
    public void cleanup(){
        try{
            if(this.is != null){
                this.is.close();
            }
            if (this.os != null) {
                this.os.close();
            }
            if (this.dis != null) {
                this.dis.close();
            }
            if (this.dos != null) {
                this.dos.close();
            }
        }catch(IOException e){

        }
    }
    @Override
    public byte[] getData() {
        return this.os.toByteArray();
    }
    @Override
    public void writeUTF(String str) throws IOException {
        this.writer().writeUTF(str);
    }
    @Override
    public void writeByte(int v) throws IOException {
        this.writer().writeByte(v);
    }
}
