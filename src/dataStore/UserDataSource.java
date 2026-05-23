package dataStore;

import entities.user.User;
import exceptions.MembershipException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserDataSource {
    private static final Map<String, User>  users = new ConcurrentHashMap<>();

    public static void saveUser(User user) {
        User existing = users.putIfAbsent(user.getId(), user);
        if (existing != null) {
            throw new MembershipException("User already exists with id " + user.getId());
        }
    }
    public static User getUser(String userId){
        return users.get(userId);
    }

    public static List<User> getAllUsers(){
        return List.copyOf(users.values());
    }

}
