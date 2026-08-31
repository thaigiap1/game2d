package database;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;// đối tượng đại diện cho connection
import java.sql.PreparedStatement;// đối tượng đại diện cho câu lệnh SQL
import java.sql.ResultSet;  // đối tượng đại diện cho kết quả trả về
import java.sql.SQLException;
import java.util.Properties;
import data.ResultSetImpl;
import com.mysql.cj.jdbc.result.ResultSetImpl;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class DatabaseManager {
    private static final String CONFIG_FILE = "Config.properties";

    private static String DRIVER;
    private static String DB_HOST;
    private static String DB_PORT;
    public static String DB_NAME;
    private static String DB_USER;
    private static String DB_PASSWORD;
    private static int MIN_CONN;
    private static int MAX_CONN;
    private static long MAX_LIFE_TIME;

    private static HikariConfig config;
    private static HikariDataSource ds;

    static {
        try {
            loadProperties();
            config = createConfig("User GameDatabase", DB_NAME);
            ds = new HikariDataSource(config);
        } catch (Exception e) {
        }
    }
    public static Connection getConnection() throws SQLException{
        return DatabaseManager.ds.getConnection();
    }
    public static void close() {
        DatabaseManager.ds.close();
    }
    private static void loadProperties() {
        Properties properties = new Properties();

        try (FileInputStream input = new FileInputStream(CONFIG_FILE)) {
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Không thể đọc file " + CONFIG_FILE, e);
        }

        DRIVER = getRequiredProperty(properties, "database.driver");
        DB_HOST = getRequiredProperty(properties, "database.host");
        DB_PORT = getRequiredProperty(properties, "database.port");
        DB_NAME = getRequiredProperty(properties, "database.name");
        DB_USER = getRequiredProperty(properties, "database.user");
        DB_PASSWORD = getRequiredProperty(properties, "database.pass");
        MIN_CONN = getIntProperty(properties, "database.min");
        MAX_CONN = getIntProperty(properties, "database.max");
        MAX_LIFE_TIME = getLongProperty(properties, "database.lifetime");

        if (MIN_CONN < 0 || MAX_CONN < 1 || MIN_CONN > MAX_CONN) {
            throw new IllegalArgumentException(
                    "Cấu hình connection pool không hợp lệ: database.min=" + MIN_CONN
                            + ", database.max=" + MAX_CONN);
        }
    }
    public static DatabaseResultSet executeQuery(final String query) throws Exception{
        try(Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(query,
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_READ_ONLY)){
    
            return new ResultSetImpl(ps.executeQuery());
            
        }
    }
    public static DatabaseResultSet executeQuery(final String query, final Object... objs) throws  Exception{
        try(Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(query,
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_READ_ONLY)){
            for(int i = 0; i < objs.length; i++){
                ps.setObject(i+1, objs[i]);
            }
            return new ResultSetImpl(ps.executeQuery());// thực thi câu lệnh
        }
    }
    //insert vào sql và trả về số dòng insert dc
    public static int executeUpdate(final String query) throws Exception{
        try(Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(query)){
            return ps.executeUpdate();
        }
    }
    public static int executeUpdate(final String query, final Object... objs) throws Exception{

        try(Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(query)){
            for(int j = 0; j < objs.length; j++){
                ps.setObject(j+1, objs[j]);
            }
            return  ps.executeUpdate();
        }
    }
    private static HikariConfig createConfig(String poolName, String databaseName) {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setPoolName(poolName);
        hikariConfig.setDriverClassName(DRIVER);
        hikariConfig.setJdbcUrl(
                "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + databaseName
                        + "?useSSL=false&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8");
        hikariConfig.setUsername(DB_USER);
        hikariConfig.setPassword(DB_PASSWORD);
        hikariConfig.setMinimumIdle(MIN_CONN);
        hikariConfig.setMaximumPoolSize(MAX_CONN);
        hikariConfig.setMaxLifetime(MAX_LIFE_TIME);
        return hikariConfig;
    }
    private static String getRequiredProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Thiếu cấu hình: " + key);
        }
        return value.trim();
    }

    private static int getIntProperty(Properties properties, String key) {
        try {
            return Integer.parseInt(getRequiredProperty(properties, key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cấu hình " + key + " phải là số nguyên", e);
        }
    }

    private static long getLongProperty(Properties properties, String key) {
        try {
            return Long.parseLong(getRequiredProperty(properties, key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cấu hình " + key + " phải là số nguyên", e);
        }
    }
}
