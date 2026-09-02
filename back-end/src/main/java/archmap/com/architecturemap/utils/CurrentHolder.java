package archmap.com.architecturemap.utils;

public class CurrentHolder {
    private static final ThreadLocal<Long> LOCAL = new ThreadLocal<>();

    public static void set(Long userId){
        LOCAL.set(userId);
    }

    public static Long get(){
        return LOCAL.get();
    }

    public static void remove(){
        LOCAL.remove();
    }
}
