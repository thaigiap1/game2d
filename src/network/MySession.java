package network;

import java.io.IOException;
import java.net.Socket;

public class MySession extends Session{
    public static final byte[] KEYS = {0};
    public boolean sentKey;
    public MySession(Socket socket) {
        super(socket);
    }
    @Override
    public void sendKey() throws Exception {
        super.sendKey();
        this.startSend();
    }
     public void sendSessionKey() {
        Message msg = new Message(-27);
        try {
            msg.writer().writeByte(KEYS.length);
            msg.writer().writeByte(KEYS[0]);
            for (int i = 1; i < KEYS.length; i++) {
                msg.writer().writeByte(KEYS[i] ^ KEYS[i - 1]);
            }
            sendMessage(msg);
            msg.cleanup();
            sentKey = true;
        } catch (IOException e) {
        }
    }
}
