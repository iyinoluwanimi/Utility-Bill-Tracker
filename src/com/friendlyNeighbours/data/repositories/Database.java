package com.friendlyNeighbours.data.repositories;
import com.friendlyNeighbours.data.models.BillAllocation;
import com.friendlyNeighbours.data.models.Neighbour;
import com.friendlyNeighbours.data.models.User;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Database implements Serializable {
    final List<User> users = new ArrayList<>();
    final List<Neighbour> neighbours = new ArrayList<>();
    final List<BillAllocation> allocations = new ArrayList<>();

    private transient boolean savesToFile = false;
    private static final File FILE = new File("friendlyneighbours.dat");

    public static Database load() throws IOException, ClassNotFoundException {
        Database database;
        if (FILE.exists()) {
            ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE));
            database = (Database) in.readObject();
            in.close();
        } else {
            database = new Database();
        }
        database.savesToFile = true;
        return database;
    }

    void save() {
        if (!savesToFile) {
            return;
        }
        try {
            ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE));
            out.writeObject(this);
            out.close();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

