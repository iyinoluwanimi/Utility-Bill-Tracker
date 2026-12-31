package com.friendlyNeighbours.services;
import com.friendlyNeighbours.data.models.*;
import com.friendlyNeighbours.data.models.BillType;
import com.friendlyNeighbours.data.models.Neighbour;
import com.friendlyNeighbours.data.models.User;
import com.friendlyNeighbours.data.models.UserRole;
import com.friendlyNeighbours.data.repositories.NeighbourRepository;
import com.friendlyNeighbours.data.repositories.UserRepository;
import com.friendlyNeighbours.dtos.requests.RegisterRequest;
import com.friendlyNeighbours.exceptions.AppException;
import com.friendlyNeighbours.utils.PasswordUtil;
import java.util.List;

public class UserService {
    private final UserRepository userRepository;
    private final NeighbourRepository neighbourRepository;

    public UserService(UserRepository userRepository, NeighbourRepository neighbourRepository) {
        this.userRepository = userRepository;
        this.neighbourRepository = neighbourRepository;
    }

    public boolean hasNoUsers() { return userRepository.isEmpty(); }

    public User createUser(RegisterRequest request, UserRole role) {
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            throw new AppException("Password needs 6+ characters");
        }
        if (request.getEmail() != null && userRepository.findByEmail(request.getEmail()) != null) {
            throw new AppException("Email already registered");
        }
        User user = new User(request.getName(), request.getEmail(),
                PasswordUtil.hash(request.getPassword()), role);
        userRepository.add(user);
        return user;
    }

    public void addNeighbour(RegisterRequest request) {
        Neighbour.validate(request.getFlatNumber(), request.getAdults(), request.getChildren());
        User user = userRepository.findByEmail(request.getEmail());

        boolean isAdminWithoutFlat = user != null && user.getRole() == UserRole.ADMIN
                && neighbourRepository.findByEmail(user.getEmail()) == null;

        if (!isAdminWithoutFlat) {
            user = createUser(request, UserRole.NEIGHBOUR);
        }

        neighbourRepository.add(new Neighbour(user, request.getFlatNumber(),
                request.getAdults(), request.getChildren()));
    }

    public User login(String email, String password) {
        User user = userRepository.findByEmail(email);
        if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
            throw new AppException("Wrong email or password");
        }
        return user;
    }

    public Neighbour profile(User user) {
        return neighbourRepository.findByEmail(user.getEmail());
    }

    public List<Neighbour> neighbours() {
        return neighbourRepository.findAll();
    }

    public void updateNeighbour(Neighbour neighbour, String flat, int adults, int children, boolean active) {
        neighbour.update(flat, adults, children, active);
        neighbourRepository.save();
    }

    public boolean toggleExemption(Neighbour neighbour, BillType type) {
        boolean nowExempt = neighbour.getExempt().add(type);
        if (!nowExempt) {
            neighbour.getExempt().remove(type);
        }
        neighbourRepository.save();
        return nowExempt;
    }
}

