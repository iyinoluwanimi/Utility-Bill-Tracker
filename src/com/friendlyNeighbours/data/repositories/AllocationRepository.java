package com.friendlyNeighbours.data.repositories;
import com.friendlyNeighbours.data.models.BillAllocation;
import com.friendlyNeighbours.data.models.Neighbour;
import java.util.ArrayList;
import java.util.List;

public class AllocationRepository {
    private final Database database;

    public AllocationRepository(Database database) {
        this.database = database;
    }

    public void add(BillAllocation allocation) {
        database.allocations.add(allocation);
        database.save();
    }

    public List<BillAllocation> findAll() {
        return new ArrayList<>(database.allocations);
    }

    public List<BillAllocation> findByNeighbour(Neighbour neighbour) {
        List<BillAllocation> found = new ArrayList<>();
        for (BillAllocation allocation : database.allocations) {
            if (allocation.getNeighbour() == neighbour) {
                found.add(allocation);
            }
        }
        return found;
    }

    public void save() {
        database.save();
    }

}
