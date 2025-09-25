package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ticket.booking.entities.TicketList;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserBookingService {

    private User user;
    private List<User> userList;
    private final ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private static final String USER_PATH = "app/src/main/resources/localDB/users.json";

    public UserBookingService() throws IOException {
        loadUsers();
    }

    public List<User> loadUsers() throws IOException {
        File users = new File(USER_PATH);
        if (!users.exists() || users.length() == 0) {
            userList = new ArrayList<>();
        } else {
            userList = objectMapper.readValue(users, new TypeReference<List<User>>() {});
        }
        return userList;
    }

    private void saveUserListToFile() throws IOException {
        objectMapper.writeValue(new File(USER_PATH), userList);
    }

    public Boolean login(String username, String password) {
        Optional<User> foundUser = userList.stream()
                .filter(u -> u.getName().equalsIgnoreCase(username) &&
                        UserServiceUtil.checkPassword(password, u.getHashPassword()))
                .findFirst();

        if (foundUser.isPresent()) {
            user = foundUser.get();
            System.out.println("✅ Login successful. Welcome, " + user.getName() + "!");
            return true;
        }

        System.out.println("❌ Invalid username or password.");
        return false;
    }

    public Boolean signUp(User newUser) {
        try {
            if (userList.stream().anyMatch(u -> u.getName().equalsIgnoreCase(newUser.getName()))) {
                System.out.println("⚠ Username already exists.");
                return false;
            }

            if (newUser.getTicketsBooked() == null) {
                newUser.setTicketsBooked(new ArrayList<>());
            }

            userList.add(newUser);
            saveUserListToFile();
            System.out.println("✅ Sign up successful. You can now log in!");
            return true;
        } catch (IOException e) {
            System.out.println("❌ Error saving user: " + e.getMessage());
            return false;
        }
    }

    public void fetchBooking() {
        if (user == null) {
            System.out.println("⚠ You must log in first to fetch your tickets.");
            return;
        }
        List<TicketList> tickets = user.getTicketsBooked();
        if (tickets == null || tickets.isEmpty()) {
            System.out.println("📄 You have no tickets booked yet.");
            return;
        }
        tickets.forEach(ticket -> System.out.println(ticket.getTicketInfo()));
    }

    public Boolean cancelBooking(String ticketId) {
        if (user == null || ticketId == null || ticketId.isEmpty()) return false;

        Optional<TicketList> ticketOpt = user.getTicketsBooked().stream()
                .filter(t -> t.getTicketId().equalsIgnoreCase(ticketId))
                .findFirst();

        if (!ticketOpt.isPresent()) return false;

        TicketList ticket = ticketOpt.get();
        boolean removed = user.getTicketsBooked().remove(ticket);
        try { saveUserListToFile(); } catch (IOException ignored) {}
        return removed;
    }

    // Case-insensitive train search
    public List<Train> getTrains(String source, String destination) {
        try {
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source, destination);
        } catch (IOException e) {
            System.out.println("❌ Error loading trains: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Boolean bookSeat(Train train, int row, int seat, String source, String destination, String dateOfTravel) {
        if (user == null) return false;

        List<List<Integer>> seats = train.getSeats();
        if (row < 0 || row >= seats.size() || seat < 0 || seat >= seats.get(row).size() || seats.get(row).get(seat) != 0)
            return false;

        seats.get(row).set(seat, 1);
        train.setSeats(seats);

        try {
            TrainService trainService = new TrainService();
            trainService.addTrain(train);

            TicketList ticket = new TicketList(UUID.randomUUID().toString(),
                    dateOfTravel != null ? dateOfTravel : LocalDate.now().toString(),
                    train, source, destination, user.getUserId());

            if (user.getTicketsBooked() == null) user.setTicketsBooked(new ArrayList<>());
            user.getTicketsBooked().add(ticket);
            saveUserListToFile();
            return true;

        } catch (IOException e) {
            System.out.println("❌ Error booking seat: " + e.getMessage());
            return false;
        }
    }

    public void viewSeats(String trainId) {
        if (user == null) {
            System.out.println("⚠ You must log in first to view seats.");
            return;
        }
        try {
            TrainService trainService = new TrainService();
            trainService.fetchSeats(trainId);
        } catch (IOException e) {
            System.out.println("❌ Error fetching seats: " + e.getMessage());
        }
    }

    // New helper method to get all trains
    public List<Train> getAllTrains() {
        try {
            TrainService trainService = new TrainService();
            return trainService.getAllTrains();
        } catch (IOException e) {
            System.out.println("❌ Error loading trains: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}

