package database;

public class Account {
    public enum RegisterResult{
        SUCCESS,
        USERNAME_EXISTS,
        EMAIL_EXISTS,
        DATABASE_ERROR
    }
    public enum LoginResult{
        SUCCESS, 
        INVALID_CREDENTIALS,
        ALREADY_LOGGED_IN, 
        ACCOUNT_BANNED ,
        DATABASE_ERROR ,
        INVALID_INPUT
    }
    public static LoginResult Login(String username, String password){
        DatabaseResultSet rs = null;
        try{
            //
            rs = DatabaseManager.executeQuery( 
                "SELECT username, password FROM account "
                + "WHERE username = ?",
                username);
            if(!rs.first()){
                return LoginResult.INVALID_CREDENTIALS;
            }
            String passwordDB = rs.getString("password");
            if (!password.equals(passwordDB)) {
                return LoginResult.INVALID_CREDENTIALS;
            }
            return LoginResult.SUCCESS;
        }catch(Exception e){
            e.printStackTrace();
            return LoginResult.DATABASE_ERROR;
        }finally{
            if(rs != null) rs.dispose();
        }
    }
    
    public static RegisterResult register(String username, String password, String email){
        
        DatabaseResultSet rs = null;
        try{
      
            rs = DatabaseManager.executeQuery(
                "SELECT username, email FROM account "
                + "WHERE username = ? OR email = ?",
                username,
                email
            );
            if(rs.first()){ // ktra xem có hàng đầu tiên ko
                if(username.equals(rs.getString("username"))){
                    return RegisterResult.USERNAME_EXISTS;
                }
                if (email.equals(rs.getString("email"))) {
                   return RegisterResult.EMAIL_EXISTS;
                }
            }

            int rows = DatabaseManager.executeUpdate(
                "INSERT INTO account (username, password, email) "
                + "VALUES (?, ?, ?)",
                username,
                password,
                email
            );
            if(rows == 1)  return RegisterResult.SUCCESS;
            return RegisterResult.DATABASE_ERROR;
        }catch(Exception e){
            e.printStackTrace();
            return RegisterResult.DATABASE_ERROR;
        }finally{
            if(rs != null) rs.dispose();
        }
    }
}
