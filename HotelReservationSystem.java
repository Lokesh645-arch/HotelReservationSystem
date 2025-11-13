import java.io.*;
import java.util.*;

// Represents a Room in the hotel
class Room implements Serializable {
    private int roomNumber;
    private String category;
    private double price;
    private boolean isBooked;

    public Room(int roomNumber, String category, double price) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.price = price;
        this.isBooked = false;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void setBooked(boolean booked) {
        isBooked = booked;
    }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + category + ") - ₹" + price + " | " + (isBooked ? "Booked" : "Available");
    }
}

// Represents a Booking (Reservation)
class Booking implements Serializable {
    private static int counter = 1000; // starting booking ID
    private int bookingId;
    private String customerName;
    private Room room;
    private String checkInDate;
    private String checkOutDate;

    public Booking(String customerName, Room room, String checkInDate, String checkOutDate) {
        this.bookingId = counter++;
        this.customerName = customerName;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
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

    @Override
    public String toString() {
        return "Booking ID: " + bookingId +
                "\nCustomer: " + customerName +
                "\nRoom: " + room.getRoomNumber() + " (" + room.getCategory() + ")" +
                "\nCheck-in: " + checkInDate +
                "\nCheck-out: " + checkOutDate +
                "\nAmount Paid: ₹" + room.getPrice() +
                "\n----------------------------------";
    }
}

// Handles hotel operations: rooms, bookings, etc.
class Hotel implements Serializable {
    private ArrayList<Room> rooms = new ArrayList<>();
    private ArrayList<Booking> bookings = new ArrayList<>();

    public Hotel() {
        // Add some sample rooms
        rooms.add(new Room(101, "Standard", 2000));
        rooms.add(new Room(102, "Standard", 2000));
        rooms.add(new Room(201, "Deluxe", 3500));
        rooms.add(new Room(202, "Deluxe", 3500));
        rooms.add(new Room(301, "Suite", 5000));
    }

    public void viewAvailableRooms() {
        System.out.println("\n===== AVAILABLE ROOMS =====");
        boolean available = false;
        for (Room r : rooms) {
            if (!r.isBooked()) {
                System.out.println(r);
                available = true;
            }
        }
        if (!available) System.out.println("⚠️ No rooms available!");
    }

    public void bookRoom(Scanner sc) {
        viewAvailableRooms();
        System.out.print("\nEnter room number to book: ");
        int roomNo = sc.nextInt();
        sc.nextLine(); // consume newline

        Room selectedRoom = null;
        for (Room r : rooms) {
            if (r.getRoomNumber() == roomNo && !r.isBooked()) {
                selectedRoom = r;
                break;
            }
        }

        if (selectedRoom == null) {
            System.out.println("❌ Room not available or invalid room number!");
            return;
        }

        System.out.print("Enter customer name: ");
        String name = sc.nextLine();
        System.out.print("Enter check-in date (dd/mm/yyyy): ");
        String checkIn = sc.nextLine();
        System.out.print("Enter check-out date (dd/mm/yyyy): ");
        String checkOut = sc.nextLine();

        // Payment simulation
        System.out.println("Processing payment of ₹" + selectedRoom.getPrice() + "...");
        System.out.println("✅ Payment successful!");

        selectedRoom.setBooked(true);
        Booking booking = new Booking(name, selectedRoom, checkIn, checkOut);
        bookings.add(booking);
        System.out.println("🎉 Room booked successfully! Booking ID: " + booking.getBookingId());
    }

    public void cancelBooking(Scanner sc) {
        if (bookings.isEmpty()) {
            System.out.println("⚠️ No bookings found!");
            return;
        }

        System.out.print("Enter Booking ID to cancel: ");
        int id = sc.nextInt();

        Booking found = null;
        for (Booking b : bookings) {
            if (b.getBookingId() == id) {
                found = b;
                break;
            }
        }

        if (found == null) {
            System.out.println("❌ Invalid booking ID!");
            return;
        }

        found.getRoom().setBooked(false);
        bookings.remove(found);
        System.out.println("✅ Booking cancelled successfully for " + found.getCustomerName());
    }

    public void viewBookings() {
        if (bookings.isEmpty()) {
            System.out.println("⚠️ No bookings yet!");
            return;
        }

        System.out.println("\n===== ALL BOOKINGS =====");
        for (Booking b : bookings) {
            System.out.println(b);
        }
    }
}

// Main class
public class HotelReservationSystem {
    private static final String FILE_NAME = "hotel_data.dat";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Hotel hotel = loadHotel();

        while (true) {
            System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Book a Room");
            System.out.println("3. Cancel Booking");
            System.out.println("4. View All Bookings");
            System.out.println("5. Save & Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    hotel.viewAvailableRooms();
                    break;
                case 2:
                    hotel.bookRoom(sc);
                    break;
                case 3:
                    hotel.cancelBooking(sc);
                    break;
                case 4:
                    hotel.viewBookings();
                    break;
                case 5:
                    saveHotel(hotel);
                    System.out.println("💾 Data saved. Exiting... Thank you!");
                    sc.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("❌ Invalid choice! Try again.");
            }
        }
    }

    private static void saveHotel(Hotel hotel) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(hotel);
            System.out.println("💾 Hotel data saved successfully!");
        } catch (IOException e) {
            System.out.println("❌ Error saving data: " + e.getMessage());
        }
    }

    private static Hotel loadHotel() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (Hotel) in.readObject();
        } catch (FileNotFoundException e) {
            System.out.println("ℹ️ No saved data found. Starting new hotel system!");
        } catch (Exception e) {
            System.out.println("⚠️ Error loading data: " + e.getMessage());
        }
        return new Hotel();
    }
}