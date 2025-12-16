package api.endpoints.utils;

public class TokenManager {
    private static String token;
    
    public static String getToken() {
        return token;
    }
    
    public static void setToken(String newToken) {
        token = newToken;
    }
}