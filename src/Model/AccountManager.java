package Model;

public class AccountManager {
    private static String currentUsername;
    private static String currentRole; //


    public static void setInfo(String username, String role) {
        currentUsername = username;
        currentRole = role;
    }


    public static String getCurrentUsername() {
        return currentUsername;
    }


    public static String getCurrentRole() {
        return currentRole;
    }


    public static void logout() {
        currentUsername = null;
        currentRole = null;
    }
}