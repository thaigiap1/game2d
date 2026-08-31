package network;

import java.io.IOException;
import java.net.Socket;

import database.Account;
import database.Account.RegisterResult;
import database.Account.LoginResult;
import services.Service;

public class MySession extends Session{
    public static final byte[] KEYS = {0};
    public boolean sentKey;
    public String ipAddress;
    public MySession(Socket socket) {
        super(socket);
        ipAddress = socket.getInetAddress().getHostAddress();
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

    public void login(String username, String password){
        if(username == null){
            Service.gI().sendAuthResult(this,0, 5,"Username không được để trống");
            return;
        }
        username = username.trim();
        if(username == null){
            Service.gI().sendAuthResult(this,0, 5,"Username không được để trống");
            return;
        }
        if (username.length() < 4 || username.length() > 20) {
            Service.gI().sendAuthResult(
                this,0, 5, "Username phải từ 4 đến 20 ký tự"
            );
        return;
        }
        if(password == null){
            Service.gI().sendAuthResult(this,0, 5,"Password không được để trống");
            return;
        }
        if (username.length() < 4 || username.length() > 20) {
            Service.gI().sendAuthResult(
                this,0, 5, "Password phải từ 8 đến 64 ký tự"
            );
            return;
        }
        LoginResult result =  Account.Login(username, password);
        System.out.println(result);
        switch (result) {

            case SUCCESS:
                Service.gI().sendAuthResult(
                    this,0, 0, "Login thành công"
                );
                break;

            case  INVALID_CREDENTIALS:
                Service.gI().sendAuthResult(
                    this,0, 1, "Thông tin đăng nhập sai"
                );
                break;
           

            case DATABASE_ERROR:
                Service.gI().sendAuthResult(
                    this, 0,4, "Đăng ký thất bại do lỗi hệ thống"
                );
                break;
    
        }
    }

    


    
 public void register(String username, String password, String email) {

    // Kiểm tra username
    if (username == null) {
        Service.gI().sendAuthResult(
            this,1, 4, "Username không được để trống"
        );
        return;
    }

    username = username.trim();

    if (username.isEmpty()) {
        Service.gI().sendAuthResult(
            this,1, 4, "Username không được để trống"
        );
        return;
    }

    if (username.length() < 4 || username.length() > 20) {
        Service.gI().sendAuthResult(
            this,1, 4, "Username phải từ 4 đến 20 ký tự"
        );
        return;
    }


    // Kiểm tra password
    if (password == null) {
        Service.gI().sendAuthResult(
            this,1, 4, "Password không được để trống"
        );
        return;
    }

    if (password.length() < 8 || password.length() > 64) {
        Service.gI().sendAuthResult(
            this,1, 4, "Password phải từ 8 đến 64 ký tự"
        );
        return;
    }


    // Kiểm tra email
    if (email == null) {
        Service.gI().sendAuthResult(
            this,1, 4, "Email không được để trống"
        );
        return;
    }

    email = email.trim();

    if (email.isEmpty()) {
        Service.gI().sendAuthResult(
            this,1, 4, "Email không được để trống"
        );
        return;
    }

    if (email.length() > 254) {
        Service.gI().sendAuthResult(
            this,1, 4, "Email không hợp lệ"
        );
        return;
    }

    if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
       Service.gI().sendAuthResult(
            this,1, 4, "Email không đúng định dạng"
        );
        return;
    }


    // TODO: Giới hạn đăng ký theo IP để chống spam.

      System.out.print(" muSession ");
    RegisterResult result =  Account.register(username, password, email);
    System.out.print(" send ");
    switch (result) {

        case SUCCESS:
            Service.gI().sendAuthResult(
                this,1, 0, "Đăng ký thành công"
            );
            break;

        case USERNAME_EXISTS:
            Service.gI().sendAuthResult(
                this,1, 1, "Username đã tồn tại"
            );
            break;

        case EMAIL_EXISTS:
            Service.gI().sendAuthResult(
                this,1, 2, "Email đã tồn tại"
            );
            break;

        case DATABASE_ERROR:
            Service.gI().sendAuthResult(
                this, 1,3, "Đăng ký thất bại do lỗi hệ thống"
            );
            break;
    }
}
}
