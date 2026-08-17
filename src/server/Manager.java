package server;

public  final class Manager {
    private static Manager instance;

    public static Manager gI(){
        if(instance == null){
            instance = new Manager();
        }
        return instance;
    }

    private Manager(){

    }
}
