package com.friendlyNeighbours.data.repositories;
import com.friendlyNeighbours.data.models.Neighbour;
import java.util.ArrayList;
import java.util.List;

public class NeighbourRepository {
    private final Database database;

    public NeighbourRepository(Database database) {
        this.database = database;
    }

    public void add(Neighbour neighbour) {
        database.neighbours.add(neighbour);
        database.save();
    }

    public List<Neighbour> findAll() {
        return new ArrayList<>(database.neighbours);

    }

    public Neighbour findByEmail(String email) {
        for (Neighbour neighbour : database.neighbours) {
            if (neighbour.getUser().getEmail().equalsIgnoreCase(email)) {
                return neighbour;
            }
        }
        return null;
    }

    public void save() {
        database.save();
    }
}

