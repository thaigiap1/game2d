package server;

import database.DatabaseManager;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.sql.Connection;
public  final class Manager {
    private static Manager instance;
    public static byte SECOND_WAIT_LOGIN = 5;

    public static Manager gI(){
        if(instance == null){
            instance = new Manager();
        }
        return instance;
    }

    private Manager(){
        try{
            loadProperties();
        }catch(IOException e){
        }
        this.loadDatabase();
    }
    private void loadProperties() throws IOException{
        Properties properties = new Properties();
        properties.load(new FileInputStream("Config.properties"));
        //đọc thông tin
        Object value;
        if ((value = properties.get("server.name")) != null) {
            String name = String.valueOf(value);
            ServerManager.NAME = name.equals("BlackGoku") ? " BlackGoku 1" : name;
        }

        if ((value = properties.get("server.port")) != null) {
            ServerManager.PORT = Integer.parseInt(String.valueOf(value));
        }
        if ((value = properties.get("server.ip")) != null) {
            ServerManager.IP = String.valueOf(value);
        }
        if ((value = properties.get("server.waitlogin")) != null) {
            SECOND_WAIT_LOGIN = Byte.parseByte(String.valueOf(value));
        }
    }
    private void loadDatabase(){
        //load data game
        //nếu kết nối - thất bại -> catch
        //            - thành công -> try{} - nếu trong này lỗi -> catch và connection tự gọi hàm close() quy định
        try(Connection connection = DatabaseManager.getConnection()){
            System.out.println("Database connected!");
        }catch(Exception e){
            e.printStackTrace();
        }finally{
            
        }
    }
}
