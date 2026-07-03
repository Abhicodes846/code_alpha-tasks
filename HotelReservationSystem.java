import java.io.*;
import java.util.*;

// ---------------- Room Class ----------------
class Room implements Serializable {
    private int roomNumber;
    private String category; // Standard, Deluxe, Suite
    private double pricePerNight;
    private boolean isAvailable;

    public Room(int roomNumber, String category, double pricePerNight, boolean isAvailable) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.isAvailable = isAvailable;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getCategory() { return category; }
    public double getPricePerNight() { return pricePerNight; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    // Format for saving to file: roomNumber,category,price,available
    public String toFileString() {
        return roomNumber + "," + category + "," + pricePerNight + "," + isAvailable;
    }

    public static Room fromFileString(String line) {
        String[] parts = line.split(",");
        return new Room(Integer.parseInt(parts[0]), parts[1],
                Double.parseDouble(parts[2]), Boolean.parseBoolean(parts[3]));
    }

    @Override
    public String toString() {
        return String.format("Room #%-4d | %-10s | Rs.%-8.2f/night | %s",
                roomNumber, category, pricePerNight, isAvailable ? "Available" : "Booked");
    }
}

// ---------------- Reservation Class ----------------
class Reservation implements Serializable {
    private static int counter = 1000;
    private int reservationId;
    private String guestName;
    private int roomNumber;
    private String checkIn;
    private String checkOut;
    private int nights;
    private double totalAmount;
    private String paymentStatus; // PAID / PENDING

    public Reservation(String guestName, int roomNumber, String checkIn,
                        String checkOut, int nights, double totalAmount, String paymentStatus) {
        this.reservationId = ++counter;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nights = nights;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
    }

    // Constructor used while loading from file (keeps original ID)
    public Reservation(int reservationId, String guestName, int roomNumber, String checkIn,
                        String checkOut, int nights, double totalAmount, String paymentStatus) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nights = nights;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
        if (reservationId > counter) counter = reservationId;
    }

    public int getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public int getRoomNumber() { return roomNumber; }
    public double getTotalAmount() { return totalAmount; }

    public String toFileString() {
        return reservationId + "," + guestName + "," + roomNumber + "," + checkIn + "," +
                checkOut + "," + nights + "," + totalAmount + "," + paymentStatus;
    }

    public static Reservation fromFileString(String line) {
        String[] p = line.split(",");
        return new Reservation(Integer.parseInt(p[0]), p[1], Integer.parseInt(p[2]),
                p[3], p[4], Integer.parseInt(p[5]), Double.parseDouble(p[6]), p[7]);
    }

    public void printDetails() {
        System.out.println("------------------------------------------------");
        System.out.println("Reservation ID : " + reservationId);
        System.out.println("Guest Name     : " + guestName);
        System.out.println("Room Number    : " + roomNumber);
        System.out.println("Check-In       : " + checkIn);
        System.out.println("Check-Out      : " + checkOut);
        System.out.println("Nights         : " + nights);
        System.out.println("Total Amount   : Rs." + totalAmount);
        System.out.println("Payment Status : " + paymentStatus);
        System.out.println("------------------------------------------------");
    }
}

// ---------------- File Handler (handles all File I/O) ----------------
class FileHandler {
    private static final String ROOMS_FILE = "rooms.txt";
    private static final String RESERVATIONS_FILE = "reservations.txt";

    public static List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        File file = new File(ROOMS_FILE);
        if (!file.exists()) {
            // Seed default rooms on first run
            rooms.add(new Room(101, "Standard", 1500, true));
            rooms.add(new Room(102, "Standard", 1500, true));
            rooms.add(new Room(201, "Deluxe", 2800, true));
            rooms.add(new Room(202, "Deluxe", 2800, true));
            rooms.add(new Room(301, "Suite", 5000, true));
            saveRooms(rooms);
            return rooms;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) rooms.add(Room.fromFileString(line));
            }
        } catch (IOException e) {
            System.out.println("Error loading rooms: " + e.getMessage());
        }
        return rooms;
    }

    public static void saveRooms(List<Room> rooms) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ROOMS_FILE))) {
            for (Room r : rooms) {
                bw.write(r.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving rooms: " + e.getMessage());
        }
    }

    public static List<Reservation> loadReservations() {
        List<Reservation> list = new ArrayList<>();
        File file = new File(RESERVATIONS_FILE);
        if (!file.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) list.add(Reservation.fromFileString(line));
            }
        } catch (IOException e) {
            System.out.println("Error loading reservations: " + e.getMessage());
        }
        return list;
    }

    public static void saveReservations(List<Reservation> reservations) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RESERVATIONS_FILE))) {
            for (Reservation r : reservations) {
                bw.write(r.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving reservations: " + e.getMessage());
        }
    }
}

// ---------------- Main System Class ----------------
public class HotelReservationSystem {
    private List<Room> rooms;
    private List<Reservation> reservations;
    private Scanner sc = new Scanner(System.in);

    public HotelReservationSystem() {
        rooms = FileHandler.loadRooms();
        reservations = FileHandler.loadReservations();
    }

    public static void main(String[] args) {
        HotelReservationSystem system = new HotelReservationSystem();
        system.run();
    }

    public void run() {
        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> searchRooms();
                case 2 -> bookRoom();
                case 3 -> cancelReservation();
                case 4 -> viewBookingDetails();
                case 5 -> viewAllReservations();
                case 6 -> System.out.println("Thank you for using Hotel Reservation System!");
                default -> System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 6);
    }

    private void printMenu() {
        System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
        System.out.println("1. Search Available Rooms");
        System.out.println("2. Book a Room");
        System.out.println("3. Cancel a Reservation");
        System.out.println("4. View Booking Details");
        System.out.println("5. View All Reservations");
        System.out.println("6. Exit");
    }

    // -------- Search Rooms (filter by category, optional) --------
    private void searchRooms() {
        System.out.print("Filter by category (Standard/Deluxe/Suite) or press Enter for all: ");
        String filter = sc.nextLine().trim();
        System.out.println("\nAvailable Rooms:");
        System.out.println("------------------------------------------------------");
        boolean found = false;
        for (Room r : rooms) {
            if (r.isAvailable() && (filter.isEmpty() || r.getCategory().equalsIgnoreCase(filter))) {
                System.out.println(r);
                found = true;
            }
        }
        if (!found) System.out.println("No available rooms match your search.");
    }

    // -------- Book Room (with payment simulation) --------
    private void bookRoom() {
        System.out.print("Enter room number to book: ");
        int roomNum = Integer.parseInt(sc.nextLine().trim());
        Room selected = findRoomByNumber(roomNum);

        if (selected == null) {
            System.out.println("Room not found.");
            return;
        }
        if (!selected.isAvailable()) {
            System.out.println("Sorry, this room is already booked.");
            return;
        }

        System.out.print("Enter guest name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter check-in date (DD-MM-YYYY): ");
        String checkIn = sc.nextLine().trim();
        System.out.print("Enter check-out date (DD-MM-YYYY): ");
        String checkOut = sc.nextLine().trim();
        int nights = readInt("Enter number of nights: ");

        double total = nights * selected.getPricePerNight();
        System.out.println("\nTotal Amount Payable: Rs." + total);
        boolean paymentSuccess = simulatePayment(total);

        if (!paymentSuccess) {
            System.out.println("Payment failed. Booking cancelled.");
            return;
        }

        Reservation res = new Reservation(name, roomNum, checkIn, checkOut, nights, total, "PAID");
        reservations.add(res);
        selected.setAvailable(false);

        FileHandler.saveRooms(rooms);
        FileHandler.saveReservations(reservations);

        System.out.println("\nBooking Confirmed! Reservation ID: " + res.getReservationId());
    }

    // Simulated payment gateway
    private boolean simulatePayment(double amount) {
        System.out.println("Processing payment of Rs." + amount + " ...");
        try { Thread.sleep(800); } catch (InterruptedException ignored) {}
        System.out.print("Confirm payment? (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (confirm.equals("yes")) {
            System.out.println("Payment Successful.");
            return true;
        }
        return false;
    }

    // -------- Cancel Reservation --------
    private void cancelReservation() {
        int id = readInt("Enter Reservation ID to cancel: ");
        Reservation toCancel = null;
        for (Reservation r : reservations) {
            if (r.getReservationId() == id) {
                toCancel = r;
                break;
            }
        }
        if (toCancel == null) {
            System.out.println("Reservation not found.");
            return;
        }
        reservations.remove(toCancel);
        Room room = findRoomByNumber(toCancel.getRoomNumber());
        if (room != null) room.setAvailable(true);

        FileHandler.saveRooms(rooms);
        FileHandler.saveReservations(reservations);
        System.out.println("Reservation #" + id + " cancelled successfully. Room is now available.");
    }

    // -------- View specific booking --------
    private void viewBookingDetails() {
        int id = readInt("Enter Reservation ID: ");
        for (Reservation r : reservations) {
            if (r.getReservationId() == id) {
                r.printDetails();
                return;
            }
        }
        System.out.println("No reservation found with ID " + id);
    }

    private void viewAllReservations() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations yet.");
            return;
        }
        for (Reservation r : reservations) r.printDetails();
    }

    private Room findRoomByNumber(int num) {
        for (Room r : rooms) if (r.getRoomNumber() == num) return r;
        return null;
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextInt()) {
            System.out.print("Invalid input. Enter a number: ");
            sc.next();
        }
        int val = sc.nextInt();
        sc.nextLine(); // consume newline
        return val;
    }
}