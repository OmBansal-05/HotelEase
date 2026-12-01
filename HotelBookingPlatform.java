
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

// ============== ABSTRACT ROOM CLASS ==============
abstract class Room {
    private int roomNumber;
    private double pricePerNight;

    public Room(int roomNumber, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.pricePerNight = pricePerNight;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public abstract String getRoomType();
    public abstract double calculateBill(int nights);

    public void displayRoom() {
        System.out.println(
            "Room Number: " + roomNumber +
            " | Type: " + getRoomType() +
            " | Price/Night: Rs." + pricePerNight
        );
    }
}

// ============== STANDARD ROOM ==============
class StandardRoom extends Room {
    public StandardRoom(int roomNumber) {
        super(roomNumber, 1500);
    }

    @Override
    public String getRoomType() {
        return "Standard";
    }

    @Override
    public double calculateBill(int nights) {
        return getPricePerNight() * nights;
    }
}

// ============== DELUXE ROOM ==============
class DeluxeRoom extends Room {
    public DeluxeRoom(int roomNumber) {
        super(roomNumber, 2500);
    }

    @Override
    public String getRoomType() {
        return "Deluxe";
    }

    @Override
    public double calculateBill(int nights) {
        double amount = getPricePerNight() * nights;
        return amount + (amount * 0.10);
    }
}

// ============== SUITE ROOM ==============
class SuiteRoom extends Room {
    public SuiteRoom(int roomNumber) {
        super(roomNumber, 4000);
    }

    @Override
    public String getRoomType() {
        return "Suite";
    }

    @Override
    public double calculateBill(int nights) {
        double amount = getPricePerNight() * nights;
        return amount + (amount * 0.15);
    }
}

// ============== BOOKING CLASS ==============
class Booking {
    private int bookingId;
    private String customerName;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double totalBill;

    public Booking(int bookingId, String customerName, Room room, LocalDate checkIn, LocalDate checkOut) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;

        int nights = (int) ChronoUnit.DAYS.between(checkIn, checkOut);
        this.totalBill = room.calculateBill(nights);
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public double getTotalBill() {
        return totalBill;
    }

    public void displayBooking() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
        int nights = (int) ChronoUnit.DAYS.between(checkIn, checkOut);

        System.out.println("----------------------------------");
        System.out.println("Booking ID: " + bookingId);
        System.out.println("Customer Name: " + customerName);
        System.out.println("Room Number: " + room.getRoomNumber());
        System.out.println("Room Type: " + room.getRoomType());
        System.out.println("Check-in: " + checkIn.format(formatter));
        System.out.println("Check-out: " + checkOut.format(formatter));
        System.out.println("Total Nights: " + nights);
        System.out.println("Total Bill: Rs." + totalBill);
        System.out.println("----------------------------------");
    }
}

// ============== HOTEL MANAGER CLASS ==============
class HotelManager {
    private ArrayList<Room> rooms = new ArrayList<>();
    private ArrayList<Booking> bookings = new ArrayList<>();
    private int nextBookingId = 1001;

    // Find room using room number
    private Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }

    // Find booking using booking ID
    private Booking findBooking(int bookingId) {
        for (Booking booking : bookings) {
            if (booking.getBookingId() == bookingId) {
                return booking;
            }
        }
        return null;
    }

    // Validate booking dates
    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Dates cannot be empty!");
        }

        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date cannot be in the past!");
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out must be after check-in!");
        }
    }

    // Check room availability for selected dates
    private boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        for (Booking booking : bookings) {
            if (booking.getRoom().getRoomNumber() == room.getRoomNumber()) {
                boolean overlap =
                    checkIn.isBefore(booking.getCheckOut()) &&
                    checkOut.isAfter(booking.getCheckIn());

                if (overlap) {
                    return false;
                }
            }
        }
        return true;
    }

    // Add a new room
    public void addRoom(int roomNumber, int type) {
        if (roomNumber <= 0) {
            throw new IllegalArgumentException("Room number must be positive!");
        }

        if (findRoom(roomNumber) != null) {
            throw new IllegalArgumentException("Room number already exists!");
        }

        Room room;

        switch (type) {
            case 1:
                room = new StandardRoom(roomNumber);
                break;
            case 2:
                room = new DeluxeRoom(roomNumber);
                break;
            case 3:
                room = new SuiteRoom(roomNumber);
                break;
            default:
                throw new IllegalArgumentException("Invalid room type!");
        }

        rooms.add(room);
        System.out.println("Room added successfully!");
    }

    // View all rooms and their booking details
    public void viewAllRooms() {
        if (rooms.isEmpty()) {
            System.out.println("No rooms have been added yet.");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
        System.out.println("\n========== ALL HOTEL ROOMS ==========");

        for (Room room : rooms) {
            System.out.println("\n----------------------------------");
            room.displayRoom();
            boolean hasBooking = false;

            for (Booking booking : bookings) {
                if (booking.getRoom().getRoomNumber() == room.getRoomNumber()) {
                    hasBooking = true;
                    System.out.println("Booking ID: " + booking.getBookingId());
                    System.out.println("Customer: " + booking.getCustomerName());
                    System.out.println("Check-in: " + booking.getCheckIn().format(formatter));
                    System.out.println("Check-out: " + booking.getCheckOut().format(formatter));
                }
            }

            if (!hasBooking) {
                System.out.println("No reservations for this room.");
            }
        }
    }

    // Search available rooms for selected dates
    public void searchRooms(int type, LocalDate checkIn, LocalDate checkOut) {
        validateDates(checkIn, checkOut);
        String roomType;

        switch (type) {
            case 1:
                roomType = "Standard";
                break;
            case 2:
                roomType = "Deluxe";
                break;
            case 3:
                roomType = "Suite";
                break;
            default:
                throw new IllegalArgumentException("Invalid room type!");
        }

        boolean found = false;
        System.out.println("\n========== SEARCH RESULTS ==========");

        for (Room room : rooms) {
            if (room.getRoomType().equalsIgnoreCase(roomType) &&
                isRoomAvailable(room, checkIn, checkOut)) {
                room.displayRoom();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No rooms available for these dates.");
        }
    }

    // Book a room
    public void bookRoom(int roomNumber, String customerName, LocalDate checkIn, LocalDate checkOut) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty!");
        }

        validateDates(checkIn, checkOut);
        Room room = findRoom(roomNumber);

        if (room == null) {
            throw new IllegalArgumentException("Room does not exist!");
        }

        if (!isRoomAvailable(room, checkIn, checkOut)) {
            throw new IllegalStateException("Room is already booked for these dates!");
        }

        Booking booking = new Booking(nextBookingId, customerName, room, checkIn, checkOut);
        bookings.add(booking);
        System.out.println("\nRoom booked successfully!");
        booking.displayBooking();
        nextBookingId++;
    }

    // Cancel a reservation
    public void cancelBooking(int bookingId) {
        Booking booking = findBooking(bookingId);

        if (booking == null) {
            throw new IllegalArgumentException("Invalid booking ID!");
        }

        bookings.remove(booking);
        System.out.println("Booking cancelled successfully!");
        System.out.println("Room " + booking.getRoom().getRoomNumber() + " is now available for those dates.");
    }

    // View all active bookings
    public void viewBookings() {
        if (bookings.isEmpty()) {
            System.out.println("No active bookings found.");
            return;
        }

        System.out.println("\n========== ALL BOOKINGS ==========");

        for (Booking booking : bookings) {
            booking.displayBooking();
        }
    }

    // Calculate bill
    public void calculateBill(int bookingId) {
        Booking booking = findBooking(bookingId);

        if (booking == null) {
            throw new IllegalArgumentException("Booking not found!");
        }

        System.out.println("\n========== BILL DETAILS ==========");
        booking.displayBooking();
        System.out.println("Final Amount: Rs." + booking.getTotalBill());
        System.out.println("==================================");
    }
}

// ============== MAIN CLASS ==============
public class HotelBookingPlatform {
    static Scanner sc = new Scanner(System.in);
    static HotelManager hotel = new HotelManager();

    // Read integer input safely
    public static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Enter a valid number.");
            }
        }
    }

    // Read date in YYYY-MM-DD format
    public static LocalDate readDate(String message) {
        while (true) {
            try {
                System.out.print(message);
                return LocalDate.parse(sc.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date! Use YYYY-MM-DD format.");
            }
        }
    }

    // Main method
    public static void main(String[] args) {
        int choice;

        System.out.println("========================================");
        System.out.println("         HOTEL BOOKING PLATFORM");
        System.out.println("========================================");

        do {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Add Room");
            System.out.println("2. View All Rooms & Booking Details");
            System.out.println("3. Search Available Rooms");
            System.out.println("4. Book a Room");
            System.out.println("5. Cancel Booking");
            System.out.println("6. View All Bookings");
            System.out.println("7. Calculate Bill");
            System.out.println("8. Exit");

            choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1: {
                        int roomNumber = readInt("Enter room number: ");

                        System.out.println("\nSelect Room Type:");
                        System.out.println("1. Standard (Rs.1500/night)");
                        System.out.println("2. Deluxe (Rs.2500/night)");
                        System.out.println("3. Suite (Rs.4000/night)");

                        int type = readInt("Enter room type: ");
                        hotel.addRoom(roomNumber, type);
                        break;
                    }

                    case 2: {
                        hotel.viewAllRooms();
                        break;
                    }

                    case 3: {
                        System.out.println("\nSelect Room Type:");
                        System.out.println("1. Standard");
                        System.out.println("2. Deluxe");
                        System.out.println("3. Suite");

                        int searchType = readInt("Enter room type: ");
                        LocalDate checkIn = readDate("Enter check-in date (YYYY-MM-DD): ");
                        LocalDate checkOut = readDate("Enter check-out date (YYYY-MM-DD): ");

                        hotel.searchRooms(searchType, checkIn, checkOut);
                        break;
                    }

                    case 4: {
                        int roomNumber = readInt("Enter room number: ");

                        System.out.print("Enter customer name: ");
                        String name = sc.nextLine();

                        LocalDate checkIn = readDate("Enter check-in date (YYYY-MM-DD): ");
                        LocalDate checkOut = readDate("Enter check-out date (YYYY-MM-DD): ");

                        hotel.bookRoom(roomNumber, name, checkIn, checkOut);
                        break;
                    }

                    case 5: {
                        int bookingId = readInt("Enter booking ID to cancel: ");
                        hotel.cancelBooking(bookingId);
                        break;
                    }

                    case 6: {
                        hotel.viewBookings();
                        break;
                    }

                    case 7: {
                        int bookingId = readInt("Enter booking ID: ");
                        hotel.calculateBill(bookingId);
                        break;
                    }

                    case 8: {
                        System.out.println("\nThank you for using Hotel Booking Platform!");
                        break;
                    }

                    default: {
                        System.out.println("Invalid choice! Select between 1 and 8.");
                    }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("\nError: " + e.getMessage());
            }
        } while (choice != 8);

        sc.close();
    }
}
