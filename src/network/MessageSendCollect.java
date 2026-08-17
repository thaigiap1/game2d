package network;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import network.inetwork.IMessageSendCollect;
import network.inetwork.ISession;


public class MessageSendCollect implements IMessageSendCollect{
    

    @Override
    public Message readMessage(ISession session, DataInputStream dis) throws Exception{
        
        byte cmd = dis.readByte(); // đọc 1byte tiếp 

        int size = dis.readUnsignedShort(); // đọc 2byte tiếp rồi chuyển về int

        byte[] data = new byte[size];
        int len = 0;
        for(int byteRead = 0; len != -1 && byteRead < size; byteRead += len){
            len = dis.read(data, byteRead, size - byteRead);
        }


        return new Message(cmd, data);
    }

    @Override
    public void doSendMessage(ISession session, DataOutputStream dos, Message msg) throws Exception {
        try {
            byte[] data = msg.getData();
            
                dos.writeByte(msg.command);
        
            if (data != null) {
                int size = data.length;
                dos.writeShort(size);
                dos.write(data);
            } else {
                dos.writeShort(0);
            }
            dos.flush();
            msg.cleanup();
        } catch (IOException iOException) {
        }
    }
}
