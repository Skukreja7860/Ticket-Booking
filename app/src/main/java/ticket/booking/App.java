package ticket.booking;

import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.services.UserBookingService;
import ticket.booking.services.TrainService;
import ticket.booking.util.UserServiceUtil;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class App {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) throws IOException {
        UserBookingService bookingService = new UserBookingService();
        TrainService trainService = new TrainService();
        boolean running = true;

        while (running) {
            System.out.println("\n================= TRAIN BOOKING SYSTEM =================");
            System.out.println("1. Sign Up");
            System.out.println("2. Login");
            System.out.println("3. Search Trains by Route");
            System.out.println("4. View All Trains");
            System.out.println("5. Book Seat");
            System.out.println("6. View My Tickets");
            System.out.println("7. Cancel Booking");
            System.out.println("8. View Seats of a Train");
            System.out.println("0. Exit");
            System.out.print("👉 Enter choice: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("⚠ Invalid input! Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    signUp(bookingService);
                    break;
                case 2:
                    login(bookingService);
                    break;
                case 3:
                    searchTrains(bookingService);
                    break;
                case 4:
                    viewAllTrains(trainService);
                    break;
                case 5:
                    bookSeat(bookingService, trainService);
                    break;
                case 6:
                    bookingService.fetchBooking();
                    break;
                case 7:
                    cancelBooking(bookingService);
                    break;
                case 8:
                    viewSeats(trainService);
                    break;
                case 0:
                    System.out.println("👋 Exiting system. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("⚠ Invalid choice, try again!");

            }

        }
    }

    private static void signUp(UserBookingService bookingService) {
        System.out.print("Enter username (3-15 alphanumeric chars): ");
        String name = scanner.nextLine().trim();
        if (!name.matches("[a-zA-Z0-9]{3,15}")) {
            System.out.println("⚠ Invalid username! Only 3-15 alphanumeric characters allowed.");
            return;
        }

        System.out.print("Enter password (min 6 chars, at least 1 letter & 1 number): ");
        String password = scanner.nextLine().trim();
        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$")) {
            System.out.println("⚠ Invalid password! Must be at least 6 chars, include letters & numbers.");
            return;
        }

//        System.out.print("Enter date of birth (YYYY-MM-DD): ");
//        String dob = scanner.nextLine().trim();
//        if (!isValidDate(dob)) {
//            System.out.println("⚠ Invalid date of birth! Use format YYYY-MM-DD.");
//            return;
//        }

        User newUser = new User();
        newUser.setUserId(generateRandomId());
        newUser.setName(name);
        newUser.setHashPassword(UserServiceUtil.hashPassword(password));

        bookingService.signUp(newUser);
    }

    private static void login(UserBookingService bookingService) {
        System.out.print("Enter username: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();
        bookingService.login(name, password);
    }

    private static void searchTrains(UserBookingService bookingService) {
        System.out.print("Enter source station: ");
        String source = scanner.nextLine().trim().toLowerCase();
        System.out.print("Enter destination station: ");
        String dest = scanner.nextLine().trim().toLowerCase();

        List<Train> trains = bookingService.getTrains(source, dest);
        if (trains == null || trains.isEmpty()) {
            System.out.println("⚠ No trains found for this route.");
        } else {
            System.out.println("🚆 Available Trains:");
            trains.forEach(train -> System.out.println("ID: " + train.getTrainId() + " | Name: " + train.getTrainName()));
        }
    }

    private static void viewAllTrains(TrainService trainService) {
        try {
            List<Train> trains = trainService.getAllTrains();
            if (trains == null || trains.isEmpty()) {
                System.out.println("⚠ No trains available.");
            } else {
                System.out.println("🚆 All Trains:");
                trains.forEach(train -> {
                    List<String> stations = train.getStations();
                    String from = stations.isEmpty() ? "N/A" : stations.get(0);
                    String to = stations.size() < 2 ? "N/A" : stations.get(stations.size() - 1);
                    System.out.println("ID: " + train.getTrainId() +
                            " | Name: " + train.getTrainName() +
                            " | From: " + from +
                            " | To: " + to);
                });
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void bookSeat(UserBookingService bookingService, TrainService trainService) {
        System.out.print("Enter Train ID (or type 'list' to see all trains): ");
        String trainId = scanner.nextLine().trim();
        if (trainId.equalsIgnoreCase("list")) {
            viewAllTrains(trainService);
            System.out.print("Enter Train ID to book: ");
            trainId = scanner.nextLine().trim();
        }

        System.out.print("Enter source station: ");
        String source = scanner.nextLine().trim();
        System.out.print("Enter destination station: ");
        String dest = scanner.nextLine().trim();

        int row, seat;
        try {
            System.out.print("Enter row number: ");
            row = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter seat number: ");
            seat = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("⚠ Invalid row or seat number!");
            return;
        }

        System.out.print("Enter date of travel (YYYY-MM-DD): ");
        String date = scanner.nextLine().trim();
        if (!isValidDate(date)) {
            System.out.println("⚠ Invalid date! Please use format YYYY-MM-DD.");
            return;
        }

        Optional<Train> trainOpt = trainService.findTrainById(trainId);
        if (!trainOpt.isPresent()) {
            System.out.println("⚠ Train not found.");
            return;
        }

        Train train = trainOpt.get();
        List<List<Integer>> seats = train.getSeats();

        // Validate row
        if (row < 0 || row >= seats.size()) {
            System.out.println("⚠ Invalid row number! Available rows: 0 to " + (seats.size() - 1));
            return;
        }

        // Validate seat
        if (seat < 0 || seat >= seats.get(row).size()) {
            System.out.println("⚠ Invalid seat number! Available seats in row " + row + ": 0 to " + (seats.get(row).size() - 1));
            return;
        }

        // Check if seat is already booked
        if (seats.get(row).get(seat) == 1) {
            System.out.println("⚠ Seat already booked! Choose another seat.");
            return;
        }

        // Proceed with booking
        if (bookingService.bookSeat(train, row, seat, source, dest, date)) {
            System.out.println("✅ Seat booked successfully!");
        } else {
            System.out.println("❌ Booking failed. Seat may be unavailable or You need to log in.");
        }
    }

    private static void cancelBooking(UserBookingService bookingService) {
        System.out.print("Enter Ticket ID to cancel: ");
        String ticketId = scanner.nextLine().trim();
        if (ticketId.isEmpty()) {
            System.out.println("⚠ Ticket ID cannot be empty.");
            return;
        }

        if (bookingService.cancelBooking(ticketId)) {
            System.out.println("✅ Ticket cancelled successfully.");
        } else {
            System.out.println("❌ Ticket cancellation failed.");
        }
    }

    private static void viewSeats(TrainService trainService) {
        System.out.print("Enter Train ID: ");
        String trainId = scanner.nextLine().trim();
        Optional<Train> trainOpt = trainService.findTrainById(trainId);
        if (!trainOpt.isPresent()) {
            System.out.println("⚠ Train not found.");
            return;
        }

        List<List<Integer>> seats = trainOpt.get().getSeats();
        System.out.println("🚆 Seats layout (0 = available, 1 = booked):");
        for (int i = 0; i < seats.size(); i++) {
            System.out.print("Row " + i + ": ");
            for (int j = 0; j < seats.get(i).size(); j++) {
                System.out.print(seats.get(i).get(j) + " ");
            }
            System.out.println();
        }
    }

    // Helper methods
    private static String generateRandomId() {
        return "U" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }

    private static boolean isValidDate(String dateStr) {
        if (!dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) return false;
        try {
            LocalDate.parse(dateStr);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
