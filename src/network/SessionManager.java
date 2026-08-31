package network;
import java.util.List;
import java.util.ArrayList;
import network.inetwork.ISession;


public class SessionManager {
    private static SessionManager instance;
    private final List<ISession> sessions = new ArrayList<ISession>();

    private SessionManager(){
        
    }
    public static SessionManager gI(){
        if(instance == null){
            instance = new SessionManager();
        }
        return instance;
    }



    public void putSession(ISession session){
        this.sessions.add(session);
    }
}
