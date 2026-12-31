package com.friendlyNeighbours.data.repositories;
import com.friendlyNeighbours.data.models.User;

public class UserRepository {
    private final Database database;

    public UserRepository(Database database) {
        this.database = database;
    }

    public void add(User user) {
        database.users.add(user);
        database.save();
    }

    public User findByEmail(String email) {
        for (User user : database.users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
        }
        return null;
    }

    public boolean isEmpty() {
        return database.users.isEmpty();
    }
}
