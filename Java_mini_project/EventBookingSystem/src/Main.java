//package com.eventora;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.*;
import java.text.NumberFormat;
import java.util.Locale;
import java.time.format.DateTimeParseException;

import static java.awt.SystemColor.text;

// =================================================
// EXCEPTIONS
// =================================================
class EventBookingException extends Exception {
    public EventBookingException(String msg) { super(msg); }
}
class InvalidCredentialsException extends EventBookingException {
    public InvalidCredentialsException() { super("Invalid email or password"); }
}
class UserAlreadyExistsException extends EventBookingException {
    public UserAlreadyExistsException() { super("User already exists"); }
}
class InvalidEventException extends EventBookingException {
    public InvalidEventException() { super("Event not found"); }
}
class InvalidTicketCountException extends EventBookingException {
    public InvalidTicketCountException() { super("Invalid ticket count"); }
}
class InsufficientSeatsException extends EventBookingException {
    public InsufficientSeatsException() { super("Not enough seats available"); }
}
class UnauthorizedCancellationException extends EventBookingException {
    public UnauthorizedCancellationException() { super("Unauthorized cancellation"); }
}

// =================================================
// ENUMS
// =================================================
enum Role { ADMIN, CUSTOMER }

enum EventType {
    MUSIC("Music Concert"),
    SPORTS("Sports Event"),
    TECH("Tech Conference"),
    MOVIE("Movie Screening"),
    FOOD("Food & Dining"),
    TRAVEL("Travel & Adventure");

    private final String display;
    EventType(String display) { this.display = display; }
    public String getDisplay() { return display; }
}

// =================================================
// USERS
// =================================================
abstract class User {
    protected String userId, name, email, password;
    protected Role role;

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
}

class Customer extends User {
    public Customer(String id, String name, String email, String pass) {
        userId = id; this.name = name;
        this.email = email; password = pass;
        role = Role.CUSTOMER;
    }
}

class Admin extends User {
    public Admin(String id, String name, String email, String pass) {
        userId = id; this.name = name;
        this.email = email; password = pass;
        role = Role.ADMIN;
    }
}

// =================================================
// EVENTS
// =================================================
abstract class Event {
    protected String eventId, name, location, date;
    protected EventType type;
    protected int maxParticipants, availableSeats;
    protected double basePrice;

    public abstract double calculatePrice(int tickets);

    public void bookSeats(int count) { availableSeats -= count; }
    public void cancelSeats(int count) {
        availableSeats = Math.min(maxParticipants, availableSeats + count);
    }

    public String getEventId() { return eventId; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public int getAvailableSeats() { return availableSeats; }
    public EventType getType() { return type; }
    public double getBasePrice() { return basePrice; }
    public int getMaxParticipants() { return maxParticipants; }
}

class MusicEvent extends Event {
    public MusicEvent(String id, String name, String loc, String date, int seats, double price) {
        eventId = id; this.name = name; location = loc; this.date = date;
        maxParticipants = seats; availableSeats = seats;
        basePrice = price; type = EventType.MUSIC;
    }
    @Override
    public double calculatePrice(int tickets) {
        return basePrice * tickets + 100; // 100 booking fee
    }
}

class SportsEvent extends Event {
    public SportsEvent(String id, String name, String loc, String date, int seats, double price) {
        eventId = id; this.name = name; location = loc; this.date = date;
        maxParticipants = seats; availableSeats = seats;
        basePrice = price; type = EventType.SPORTS;
    }
    @Override
    public double calculatePrice(int tickets) {
        return basePrice * tickets * 1.10; // 10% service charge
    }
}

class TechEvent extends Event {
    public TechEvent(String id, String name, String loc, String date, int seats, double price) {
        eventId = id; this.name = name; location = loc; this.date = date;
        maxParticipants = seats; availableSeats = seats;
        basePrice = price; type = EventType.TECH;
    }
    @Override
    public double calculatePrice(int tickets) {
        double total = basePrice * tickets;
        return tickets >= 5 ? total * 0.85 : total; // 15% group discount
    }
}

class MovieEvent extends Event {
    public MovieEvent(String id, String name, String loc, String date, int seats, double price) {
        eventId = id; this.name = name; location = loc; this.date = date;
        maxParticipants = seats; availableSeats = seats;
        basePrice = price; type = EventType.MOVIE;
    }
    @Override
    public double calculatePrice(int tickets) {
        return basePrice * tickets * 1.18; // 18% GST
    }
}

class FoodEvent extends Event {
    public FoodEvent(String id, String name, String loc, String date, int seats, double price) {
        eventId = id; this.name = name; location = loc; this.date = date;
        maxParticipants = seats; availableSeats = seats;
        basePrice = price; type = EventType.FOOD;
    }
    @Override
    public double calculatePrice(int tickets) {
        return basePrice * tickets + 50; // 50 cover charge
    }
}

class TravelEvent extends Event {
    public TravelEvent(String id, String name, String loc, String date, int seats, double price) {
        eventId = id; this.name = name; location = loc; this.date = date;
        maxParticipants = seats; availableSeats = seats;
        basePrice = price; type = EventType.TRAVEL;
    }
    @Override
    public double calculatePrice(int tickets) {
        double total = basePrice * tickets;
        return tickets >= 3 ? total * 0.90 : total; // 10% group discount
    }
}

// =================================================
// BOOKING
// =================================================
class Booking {
    private String bookingId, userId, userName, eventId, eventName;
    private int ticketCount;
    private double totalAmount;
    private String bookingDate;

    public Booking(String bId, String uId, String uName, String eId, String eName,
                   int count, double total, String date) {
        bookingId = bId; userId = uId; userName = uName;
        eventId = eId; eventName = eName;
        ticketCount = count; totalAmount = total;
        bookingDate = date;
    }

    public String getBookingId() { return bookingId; }
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getEventId() { return eventId; }
    public String getEventName() { return eventName; }
    public int getTicketCount() { return ticketCount; }
    public double getTotalAmount() { return totalAmount; }
    public String getBookingDate() { return bookingDate; }
}
// =================================================
// PAYMENT
// =================================================

enum PaymentMethod {
    UPI, CARD, NET_BANKING
}

enum PaymentStatus {
    SUCCESS, FAILED
}

class Payment {
    private String paymentId;
    private String bookingId;
    private PaymentMethod method;
    private double amount;
    private PaymentStatus status;
    private String paymentDate;

    public Payment(String bookingId, PaymentMethod method, double amount, PaymentStatus status) {
        this.paymentId = UUID.randomUUID().toString();
        this.bookingId =  UUID.randomUUID().toString();

        this.method = method;
        this.amount = amount;
        this.status = status;
        this.paymentDate = LocalDate.now().toString();
    }

    public PaymentStatus getStatus() { return status; }
}


// =================================================
// GSON ADAPTERS
// =================================================
class EventAdapter implements JsonSerializer<Event>, JsonDeserializer<Event> {
    @Override
    public JsonElement serialize(Event src, Type t, JsonSerializationContext ctx) {
        return ctx.serialize(src, src.getClass());
    }
    @Override
    public Event deserialize(JsonElement json, Type t, JsonDeserializationContext ctx) {
        JsonObject o = json.getAsJsonObject();
        EventType type = EventType.valueOf(o.get("type").getAsString());
        return switch (type) {
            case MUSIC -> ctx.deserialize(o, MusicEvent.class);
            case SPORTS -> ctx.deserialize(o, SportsEvent.class);
            case TECH -> ctx.deserialize(o, TechEvent.class);
            case MOVIE -> ctx.deserialize(o, MovieEvent.class);
            case FOOD -> ctx.deserialize(o, FoodEvent.class);
            case TRAVEL -> ctx.deserialize(o, TravelEvent.class);
        };
    }
}

class UserAdapter implements JsonSerializer<User>, JsonDeserializer<User> {
    @Override
    public JsonElement serialize(User src, Type t, JsonSerializationContext ctx) {
        return ctx.serialize(src, src.getClass());
    }
    @Override
    public User deserialize(JsonElement json, Type t, JsonDeserializationContext ctx) {
        JsonObject o = json.getAsJsonObject();
        return o.get("role").getAsString().equals("ADMIN")
                ? ctx.deserialize(o, Admin.class)
                : ctx.deserialize(o, Customer.class);
    }
}

// =================================================
// FILE SERVICE
// =================================================
class FileService {
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(Event.class, new EventAdapter())
            .registerTypeAdapter(User.class, new UserAdapter())
            .setPrettyPrinting()
            .create();

    public <T> List<T> load(String path, Type type) {
        try (Reader r = new FileReader(path)) {
            List<T> list = gson.fromJson(r, type);
            return list == null ? new ArrayList<>() : list;
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public <T> void save(String path, List<T> data) {
        try (Writer w = new FileWriter(path)) {
            gson.toJson(data, w);
        } catch (IOException ignored) {}
    }
}

// =================================================
// APP CONTEXT
// =================================================
class AppContext {
    List<User> users;
    List<Event> events;
    List<Booking> bookings;
    List<Payment> payments;

    User currentUser;
    FileService fs = new FileService();
    Properties config = new Properties();

    public AppContext() {
        new File("data").mkdirs();
        users = fs.load("data/users.json", new TypeToken<List<User>>(){}.getType());
        events = fs.load("data/events.json", new TypeToken<List<Event>>(){}.getType());
        bookings = fs.load("data/bookings.json", new TypeToken<List<Booking>>(){}.getType());
        payments = fs.load("data/payments.json",
                new TypeToken<List<Payment>>(){}.getType());

        loadConfig();
    }

    private void loadConfig() {
        try (InputStream input = new FileInputStream("data/config.properties")) {
            config.load(input);
        } catch (IOException ex) {
            // Default config
            config.setProperty("currency.symbol", "₹");
            config.setProperty("currency.code", "IN");  // Fixed to country code "IN"
            saveConfig();
        }
        if (users.stream().noneMatch(u -> u.getRole() == Role.ADMIN)) {
            User defaultAdmin = new Admin(
                    UUID.randomUUID().toString(),
                    "System Admin",
                    "admin@eventora.com",
                    String.valueOf(Objects.hash("admin123"))
            );
            users.add(defaultAdmin);
            saveAll();
        }

    }


    private void saveConfig() {
        try (OutputStream output = new FileOutputStream("data/config.properties")) {
            config.store(output, null);
        } catch (IOException ignored) {}
    }

    public String getCurrencySymbol() {
        return config.getProperty("currency.symbol", "₹");
    }

    public String formatCurrency(double amount) {
        Locale locale = new Locale("en", config.getProperty("currency.code", "IN"));
        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(locale);
        return currencyFormatter.format(amount);
    }

    public void saveAll() {
        fs.save("data/users.json", users);
        fs.save("data/events.json", events);
        fs.save("data/bookings.json", bookings);
        fs.save("data/payments.json", payments);

    }
}

// =================================================
// CONSOLE UI UTILITY
// =================================================
class ConsoleUI {
    public static void printBanner(String title, int width) {
        Main.centerPrint("\n" + "=".repeat(width));
        Main.centerPrint(" ".repeat((width - title.length()) / 2) + title);
        Main.centerPrint("=".repeat(width));
    }

    public static void printTableHeader(String header, int width) {
        Main.centerPrint("\n" + "=".repeat(width));
        Main.centerPrint(" ".repeat((width - header.length()) / 2) + header);
        Main.centerPrint("=".repeat(width));
    }

    public static void printBoxStart(int width) {
        Main.centerPrint("\n┌" + "─".repeat(width - 2) + "┐");
    }

    public static void printBoxLine(String label, String value, int width) {
        String content = label + " " + value;
        Main.centerPrintf(" %-" + (width - 3) + "s \n", content);  // Fixed: removed space after %-
    }

    public static void printBoxDivider(int width) {
        Main.centerPrint("├" + "─".repeat(width - 2) + "┤");
    }

    public static void printBoxEnd(int width) {
        Main.centerPrint("└" + "─".repeat(width - 2) + "┘");
    }

    public static void printPaginationPrompt() {
        System.out.print("Enter 'n' for next page, 'p' for previous, or any key to exit: ");
    }
    public static List<String> buildBox(String title, List<String> lines, int width) {
        List<String> box = new ArrayList<>();

        box.add("┌" + "─".repeat(width - 2) + "┐");

        String centeredTitle = " " + title;
        box.add(String.format("│ %-" + (width - 3) + "s│", centeredTitle));

        box.add("├" + "─".repeat(width - 2) + "┤");

        for (String line : lines) {
            box.add(String.format("│ %-" + (width - 3) + "s│", line));
        }

        box.add("└" + "─".repeat(width - 2) + "┘");

        return box;
    }

}

// =================================================
// PAYMENT SERVICE
// =================================================

class PaymentService {

    private static Scanner sc = new Scanner(System.in);

    public static Payment processPayment(String bookingId, double amount) {
        Main.centerPrint("=====================================");
        centerpay("💳 Choose Payment Method:");
        Main.centerPrint("=====================================");
        centerpay(Main.ANSI_YELLOW+"1. UPI"+Main.ANSI_RESET);
        centerpay(Main.ANSI_YELLOW+" 2. Card"+Main.ANSI_RESET);
        centerpay(Main.ANSI_YELLOW+"     3. Net Banking"+Main.ANSI_RESET);
        Main.centerChoice(Main.ANSI_BLUE + "Choice: " + Main.ANSI_RESET);


//        String choice = sc.next();

        PaymentMethod method = switch (sc.nextLine().trim()) {
            case "1" -> PaymentMethod.UPI;
            case "2" -> PaymentMethod.CARD;
            case "3" -> PaymentMethod.NET_BANKING;
            default -> PaymentMethod.UPI;
        };

        centerpay("Processing payment of ₹" + amount + " via " + method + "...");

        // Simulate payment success/failure
        boolean success = new Random().nextInt(100) < 85; // 85% success rate

        PaymentStatus status = success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
        Main.centerPrint("=====================================");
        if (success)

            centerpay("✅ Payment Successful!");
        else
            System.out.println("❌ Payment Failed!");

        return new Payment(bookingId, method, amount, status);
    }

    private static void centerpay(String s) {
        int len = s.length();
        int pad = (Main.width - len) / 2;
        System.out.println(" ".repeat(Math.max(0, pad)) + s);
    }

}

// =================================================
// MAIN APPLICATION
// =================================================
public class Main {
    static Scanner sc = new Scanner(System.in);
    static AppContext ctx = new AppContext();
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_CYAN = "\u001B[36m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    static int width = 150;

    static void centerPrint(String text) {
        int len = text.length();
        int pad = (width - len) / 2;
        System.out.println(" ".repeat(Math.max(0, pad)) + text);
    }

    static void centerChoice(String text) {
        int len = text.length();
        int pad = (width - len) / 2;
        System.out.print(" ".repeat(Math.max(0, pad)) + text);
    }

    static void centerPrintf(String format, Object... args) {
        String text = String.format(format, args);
        int pad = (width - text.length()) / 2;
        System.out.println(" ".repeat(Math.max(0, pad)) + text);
    }
    static void exit(){
        centerPrint(ANSI_RED+"Invalid Choice"+ANSI_RESET);
    }
    public static void main(String[] args) {
        printBanner();
        //printBigWelcome();
        scrollWelcomeMessage();
        while (true) {
            centerPrint("==================================================================");
            centerPrint(ANSI_BLUE + "      🎉  Eventora – Where Events Come Alive 🎉" + ANSI_RESET);
            centerPrint("=".repeat(60));
            centerPrint(ANSI_YELLOW + "    1. Sign Up " + ANSI_RESET);
            centerPrint(ANSI_GREEN + " 2. Login" + ANSI_RESET);
            centerPrint(ANSI_RED + "3. Exit" + ANSI_RESET);
            centerPrint("=".repeat(60));
            centerChoice(ANSI_BLUE + "Choice: " + ANSI_RESET);

            try {
                switch (sc.nextLine().trim()) {
                    case "1" -> signUp();
                    case "2" -> login();
                    case "3" -> {
                        centerPrint(ANSI_GREEN + "✅ Thank you for using  Eventora! Goodbye!" + ANSI_RESET);
                        System.exit(0);
                    }
                    default -> centerPrint(ANSI_RED + "❌ Invalid choice!" + ANSI_RESET);
                }
            } catch (EventBookingException e) {
                centerPrint("❌ " + e.getMessage());
            }
        }
    }

    // ================= INPUT HELPER =================
    private static String input(String msg) {
        centerChoice(msg);
        return sc.nextLine().trim();
    }

    // ================= BANNER =================
    private static void printBanner() {
        centerPrint("" + "=".repeat(80));
        centerPrint(ANSI_YELLOW + "         ███████╗ ██╗   ██╗ ███████╗ ███╗   ██╗ ████████╗  ██████╗  ██████╗   █████╗" + ANSI_RESET);
        centerPrint(ANSI_YELLOW + "          ██╔════╝ ██║   ██║ ██╔════╝ ████╗  ██║ ╚══██╔══╝ ██╔═══██╗ ██╔══██╗ ██╔══██╗" + ANSI_RESET);
        centerPrint(ANSI_GREEN + "          █████╗   ██║   ██║ █████╗   ██╔██╗ ██║    ██║    ██║   ██║ ██████╔╝ ███████║" + ANSI_RESET);
        centerPrint(ANSI_GREEN + "          ██╔══╝   ╚██╗ ██╔╝ ██╔══╝   ██║╚██╗██║    ██║    ██║   ██║ ██╔══██╗ ██╔══██║" + ANSI_RESET);
        centerPrint(ANSI_RED + "          ███████╗  ╚████╔╝  ███████╗ ██║ ╚████║    ██║    ╚██████╔╝ ██║  ██║ ██║  ██║" + ANSI_RESET);
        centerPrint(ANSI_RED + "          ╚══════╝   ╚═══╝   ╚══════╝ ╚═╝  ╚═══╝    ╚═╝     ╚═════╝  ╚═╝  ╚═╝ ╚═╝  ╚═╝" + ANSI_RESET);
        centerPrint("=".repeat(80));
//        centerChoice(ANSI_BLUE+"            🎉  Eventora – Where Events Come Alive 🎉"+ANSI_RESET);

    }
//    private static void printBigWelcome() {
//
//        System.out.println(
//                "██╗    ██╗███████╗██╗      ██████╗ ██████╗ ███╗   ███╗███████╗\n" +
//                        "██║    ██║██╔════╝██║     ██╔═══██╗██╔══██╗████╗ ████║██╔════╝\n" +
//                        "██║ █╗ ██║█████╗  ██║     ██║   ██║██████╔╝██╔████╔██║█████╗  \n" +
//                        "██║███╗██║██╔══╝  ██║     ██║   ██║██╔══██╗██║╚██╔╝██║██╔══╝  \n" +
//                        "╚███╔███╔╝███████╗███████╗╚██████╔╝██║  ██║██║ ╚═╝ ██║███████╗\n" +
//                        " ╚══╝╚══╝ ╚══════╝╚══════╝ ╚═════╝ ╚═╝  ╚═╝╚═╝     ╚═╝╚══════╝\n" +
//                        "\n" +
//                        "                ✨  WELCOME TO EVENTORA — Where Events Come Alive  ✨\n"
//        );
//    }

    private static void scrollWelcomeMessage() {

        String message = "✨ WELCOME TO EVENTORA — Where Events Come Alive ✨";
        int consoleWidth = 80;

        int centerPos = (consoleWidth - message.length()) / 2;

        try {
            for (int pos = consoleWidth; pos >= centerPos; pos--) {

                System.out.print("\r");
                centerChoice(ANSI_CYAN + " ".repeat(pos) + message + ANSI_RESET);

                Thread.sleep(60);
            }

            System.out.println(); // move to next line after animation
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }



    // ================= SIGN UP =================
    private static void signUp() throws UserAlreadyExistsException {

        centerPrint("==================================================");
        centerPrint(ANSI_GREEN + "              📝 PARTICIPANT SIGN UP             " + ANSI_RESET);
        centerPrint("==================================================");

        // Role is fixed
        Role role = Role.CUSTOMER;

        String name = input(ANSI_BLUE + "Full Name           : " + ANSI_RESET);

        String email;
        while (true) {
            email = input(ANSI_BLUE + "Email               : " + ANSI_RESET).toLowerCase();
            if (email.matches("^[a-zA-Z0-9._%+-]+@gmail\\.com$")) break;
            centerPrint(ANSI_RED + "❌ Enter a valid Gmail address (example@gmail.com)" + ANSI_RESET);

        }

        String pass;
        while (true) {
            pass = input(ANSI_GREEN + "Password (min 6)    : " + ANSI_RESET);
            if (pass.length() >= 6) break;
            centerPrint(ANSI_RED + "❌ Password too short!" + ANSI_RESET);
        }

        String finalEmail = email;
        if (ctx.users.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(finalEmail)))
            throw new UserAlreadyExistsException();

        // Account Summary
        centerPrint("==================================================");
        centerPrint(String.format("%-50s", "                 ACCOUNT SUMMARY"));
        centerPrint("==================================================");

        centerPrint(String.format("%-50s",
                ANSI_BLUE + "Role               : Participant" + ANSI_RESET));

        centerPrint(String.format("%-50s",
                ANSI_BLUE + "Name               : " + name + ANSI_RESET));

        centerPrint(String.format("%-50s",
                ANSI_CYAN + "Email              : " + email + ANSI_RESET));

        String confirm = input(ANSI_GREEN + "Confirm sign-up? (y/n): " + ANSI_RESET);
        if (!confirm.equalsIgnoreCase("y")) {
            centerPrint(ANSI_RED + "❌ Sign-up cancelled." + ANSI_RESET);
            return;
        }

        String hashedPassword = String.valueOf(Objects.hash(pass));

        User user = new Customer(
                UUID.randomUUID().toString(),
                name,
                email,
                hashedPassword
        );

        ctx.users.add(user);
        ctx.saveAll();

        centerPrint("==================================================");
        centerPrint(ANSI_GREEN + "✅ Participant account created successfully!" + ANSI_RESET);
        centerPrint("==================================================");
    }


    // ================= LOGIN =================
    private static void login() throws InvalidCredentialsException {

        centerPrint("=====================================");
        centerPrint(ANSI_PURPLE + "           🔐 LOGIN" + ANSI_RESET);
        centerPrint("=====================================");

        centerPrint(ANSI_YELLOW + "Login as:" + ANSI_RESET);
        centerPrint(ANSI_PURPLE + "1. Participant" + ANSI_RESET);
        centerPrint(ANSI_PURPLE + "2. Event Organizer (Admin)" + ANSI_RESET);
        centerPrint("=====================================");

        // ✅ Proper validation for role choice
        String roleChoice;
        while (true) {
            roleChoice = input(ANSI_CYAN + "Choice (1 or 2): " + ANSI_RESET);

            if (roleChoice.equals("1") || roleChoice.equals("2")) break;

            centerPrint(ANSI_RED + "❌ Invalid choice! Please enter 1 or 2." + ANSI_RESET);
        }

        Role selectedRole = roleChoice.equals("2") ? Role.ADMIN : Role.CUSTOMER;

        String email = input(ANSI_CYAN + "Email    : " + ANSI_RESET).toLowerCase();
        String pass  = input(ANSI_CYAN + "Password : " + ANSI_RESET);

        String hashedPass = String.valueOf(Objects.hash(pass));

        ctx.currentUser = ctx.users.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email)
                        && u.getPassword().equals(hashedPass)
                        && u.getRole() == selectedRole)
                .findFirst()
                .orElseThrow(InvalidCredentialsException::new);

        centerPrint("=====================================");
        centerPrint(ANSI_GREEN + "✅ Welcome back, " + ctx.currentUser.getName() + "!" + ANSI_RESET);
        centerPrint("=====================================");

        if (selectedRole == Role.ADMIN) {
            adminMenu();
        } else {
            customerMenu();
        }
    }


    private static void adminMenu() {

        while (true) {

            centerPrint("==================================================");
            centerPrint(ANSI_PURPLE + "              🛠️ ADMIN DASHBOARD               " + ANSI_RESET);
            centerPrint("==================================================");

            centerPrintf("%-50s", ANSI_BLUE + "                   1. ➕  Create Event" + ANSI_RESET);
            centerPrintf("%-50s", ANSI_BLUE + "                   2. 🗑️  Remove Event" + ANSI_RESET);
            centerPrintf("%-50s", ANSI_BLUE + "                     3. 📋  View All Bookings" + ANSI_RESET);
            centerPrintf("%-50s", ANSI_BLUE + "                       4. 📊  Analytics Dashboard" + ANSI_RESET);
            centerPrintf("%-50s", ANSI_BLUE + "                   5. 📅  View All Events" + ANSI_RESET);
            centerPrintf("%-50s", ANSI_BLUE + "                   6. 🚪  Logout" + ANSI_RESET);

            centerPrint("==================================================");

            String choice = input(ANSI_YELLOW + "Choice: " + ANSI_RESET);

            switch (choice) {
                case "1" -> createEvent();
                case "2" -> removeEvent();
                case "3" -> viewAllBookings();
                case "4" -> showAnalytics();
                case "5" -> viewAllEvents();
                case "6" -> {
                    centerPrint(ANSI_RED + "Logged out from Admin." + ANSI_RESET);
                    return;
                }
                default -> centerPrint(ANSI_RED + "Invalid choice!" + ANSI_RESET);
            }
        }
    }


    // ================= CUSTOMER MENU =================
    private static void customerMenu() {

        while (true) {

            centerPrint("==================================================");
            centerPrint(ANSI_BLUE + "              👤 PARTICIPANT DASHBOARD           " + ANSI_RESET);
            centerPrint("==================================================");

            centerPrint(String.format("%-50s", ANSI_GREEN + "                   1. 🔍 Browse Events" + ANSI_RESET));
            centerPrint(String.format("%-50s", ANSI_GREEN + "                   2. 🎫 Join Event" + ANSI_RESET));
            centerPrint(String.format("%-50s", ANSI_GREEN + "                   3. 📋 My Bookings" + ANSI_RESET));
            centerPrint(String.format("%-50s", ANSI_GREEN + "                   4. ❌ Cancel Booking" + ANSI_RESET));
            centerPrint(String.format("%-50s", ANSI_GREEN + "                   5. 🚪 Logout" + ANSI_RESET));

            centerPrint("==================================================");

            String choice = input(ANSI_BLUE + "Choice: " + ANSI_RESET);

            try {
                switch (choice) {
                    case "1" -> browseEvents();
                    case "2" -> joinEvent();
                    case "3" -> viewMyBookings();
                    case "4" -> cancelBooking();
                    case "5" -> {
                        String confirm = input(ANSI_YELLOW + "Confirm logout? (y/n): " + ANSI_RESET);
                        if (confirm.equalsIgnoreCase("y")) {
                            centerPrint("=====================================");
                            centerPrint(ANSI_GREEN + "✅ Logged out successfully!" + ANSI_RESET);
                            centerPrint("=====================================");
                            return;
                        }
                    }
                    default -> centerPrint(ANSI_RED + "❌ Invalid choice!" + ANSI_RESET);
                }
            } catch (EventBookingException e) {
                centerPrint(ANSI_RED + "❌ " + e.getMessage() + ANSI_RESET);
            }
        }
    }


    // ================= BROWSE EVENTS =================
    // ================= BROWSE EVENTS =================
    private static void browseEvents() {

        if (ctx.events.isEmpty()) {
            centerPrint(ANSI_YELLOW + "⚠️ No events available at the moment." + ANSI_RESET);
            return;
        }

        centerPrint("==============================================================");
        centerPrint(ANSI_GREEN + "🎉 AVAILABLE EVENTS (GRID VIEW)" + ANSI_RESET);
        centerPrint("==============================================================");

        List<Event> eventList = ctx.events;

        int page = 0;
        int pageSize = 4; // 4 events per page (2 rows × 2 columns)

        while (true) {

            int start = page * pageSize;
            int end = Math.min(start + pageSize, eventList.size());
            if (start >= end) break;

            for (int i = start; i < end; i += 2) {

                Event e1 = eventList.get(i);
                Event e2 = (i + 1 < end) ? eventList.get(i + 1) : null;

                String col1, col2;
                centerPrint("================================================================================================================");
                // Row 1 – Event Name
                col1 = "🎫 EVENT NAME : " + e1.getName().toUpperCase();
                col2 = (e2 != null) ? "🎫 EVENT NAME : " + e2.getName().toUpperCase() : "";
                centerPrintf("%-60s %-60s\n", col1, col2);

                // Row 2 – Event ID
                col1 = "🆔 EVENT ID   : " + e1.getEventId();
                col2 = (e2 != null) ? "🆔 EVENT ID   : " + e2.getEventId() : "";
                centerPrintf("%-60s %-60s\n", col1, col2);

                // Row 3 – Type
                col1 = "📂 TYPE       : " + e1.getType().getDisplay();
                col2 = (e2 != null) ? "📂 TYPE       : " + e2.getType().getDisplay() : "";
                centerPrintf("%-60s %-60s\n", col1, col2);

                // Row 4 – Location
                col1 = "📍 LOCATION   : " + e1.getLocation();
                col2 = (e2 != null) ? "📍 LOCATION   : " + e2.getLocation() : "";
                centerPrintf("%-60s %-60s\n", col1, col2);

                // Row 5 – Date
                col1 = "📅 DATE       : " + e1.getDate();
                col2 = (e2 != null) ? "📅 DATE       : " + e2.getDate() : "";
                centerPrintf("%-60s %-60s\n", col1, col2);

                // Row 6 – Price
                col1 = "💰 PRICE      : " + ctx.formatCurrency(e1.getBasePrice());
                col2 = (e2 != null) ? "💰 PRICE      : " + ctx.formatCurrency(e2.getBasePrice()) : "";
                centerPrintf("%-60s %-60s\n", col1, col2);

                // Row 7 – Seats
                col1 = "👥 SEATS      : " + e1.getAvailableSeats() + "/" + e1.getMaxParticipants();
                col2 = (e2 != null) ? "👥 SEATS      : " + e2.getAvailableSeats() + "/" + e2.getMaxParticipants() : "";
                centerPrintf("%-60s %-60s\n\n", col1, col2);
                centerPrint("===========================================================================================================");
            }

            centerPrintf("\nPage %d/%d\n",
                    page + 1,
                    (eventList.size() + pageSize - 1) / pageSize);

            ConsoleUI.printPaginationPrompt();
            String input = sc.nextLine().trim().toLowerCase();

            if (input.equals("n") && end < eventList.size()) page++;
            else if (input.equals("p") && page > 0) page--;
            else break;
        }
    }

    // ================= VIEW ALL EVENTS (ADMIN) =================
    private static void viewAllEvents() {

        if (ctx.events.isEmpty()) {
            centerPrint(ANSI_YELLOW + "⚠️ No events created yet." + ANSI_RESET);
            return;
        }

        centerPrint("==============================================================");
        centerPrint(ANSI_GREEN + "📅 ALL EVENTS (ADMIN VIEW)" + ANSI_RESET);
        centerPrint("==============================================================");

        for (Event e : ctx.events) {

            centerPrint("┌──────────────────────────────────────────────────────────────┐");

            ConsoleUI.printBoxLine(ANSI_CYAN + "Event ID:" + ANSI_RESET, e.getEventId(), 10);
            ConsoleUI.printBoxLine(ANSI_CYAN + "Name:" + ANSI_RESET, e.getName(), 10);
            ConsoleUI.printBoxLine(ANSI_CYAN + "Type:" + ANSI_RESET, e.getType().getDisplay(), 10);
            ConsoleUI.printBoxLine(ANSI_CYAN + "Location:" + ANSI_RESET, e.getLocation(), 10);
            ConsoleUI.printBoxLine(ANSI_CYAN + "Date:" + ANSI_RESET, e.getDate(), 10);
            ConsoleUI.printBoxLine(ANSI_CYAN + "Price:" + ANSI_RESET, ctx.formatCurrency(e.getBasePrice()), 10);
            ConsoleUI.printBoxLine(ANSI_CYAN + "Seats:" + ANSI_RESET,
                    e.getAvailableSeats() + "/" + e.getMaxParticipants(), 10);

            centerPrint("└──────────────────────────────────────────────────────────────┘");
        }

        centerPrint("==============================================================");
        centerPrint(ANSI_PURPLE + "Total Events: " + ANSI_RESET + ctx.events.size());
        centerPrint("==============================================================");
    }



    // ================= JOIN EVENT =================
    private static void joinEvent() throws EventBookingException {

        browseEvents();
        if (ctx.events.isEmpty()) return;

        String id = input(ANSI_YELLOW+"🎫 Enter Event ID: "+ANSI_RESET);

        Event event = ctx.events.stream()
                .filter(e -> e.getEventId().equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(InvalidEventException::new);

        int tickets;
        while (true) {
            try {
                tickets = Integer.parseInt(input("Number of tickets: "));
                if (tickets <= 0 || tickets > 10)
                    throw new InvalidTicketCountException();
                break;
            } catch (Exception ex) {
                centerPrint("❌ Invalid ticket count!");
            }
        }

        if (event.getAvailableSeats() < tickets)
            throw new InsufficientSeatsException();

        double totalAmount = event.calculatePrice(tickets);

        centerPrint("Total Amount: " + ctx.formatCurrency(totalAmount));
        String confirm = input("Proceed to payment? (y/n): ");
        if (!confirm.equalsIgnoreCase("y")) return;

        String tempBookingId = "BKG-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();


        Payment payment = PaymentService.processPayment(tempBookingId, totalAmount);
        ctx.payments.add(payment);

        if (payment.getStatus() == PaymentStatus.FAILED) {
            centerPrint("❌ Payment failed. Booking cancelled.");
            ctx.saveAll();
            return;
        }

        event.bookSeats(tickets);

        Booking booking = new Booking(
                tempBookingId,
                ctx.currentUser.getUserId(),
                ctx.currentUser.getName(),
                event.getEventId(),
                event.getName(),
                tickets,
                totalAmount,
                LocalDate.now().toString()
        );

        ctx.bookings.add(booking);
        ctx.saveAll();

        centerPrint("🎉 Booking Confirmed!");
        centerPrint("=====================================");
    }

    // ================= VIEW MY BOOKINGS =================
    private static void viewMyBookings() {

        List<Booking> myBookings = ctx.bookings.stream()
                .filter(b -> b.getUserId().equals(ctx.currentUser.getUserId()))
                .toList();

        if (myBookings.isEmpty()) {
            centerPrint(ANSI_PURPLE + "📭 You haven't booked any events yet." + ANSI_RESET);
            return;
        }

        centerPrint("==============================================================");
        centerPrint(ANSI_PURPLE + "📋 MY BOOKINGS (GRID VIEW)" + ANSI_RESET);
        centerPrint("==============================================================");

        int page = 0;
        int pageSize = 4; // 2 rows × 2 columns

        while (true) {

            int start = page * pageSize;
            int end = Math.min(start + pageSize, myBookings.size());
            if (start >= end) break;

            for (int i = start; i < end; i += 2) {

                Booking b1 = myBookings.get(i);
                Booking b2 = (i + 1 < end) ? myBookings.get(i + 1) : null;

                // Row 1 – Event Name
                centerPrintf("%-55s %-55s\n",
                        "🎫 " + b1.getEventName().toUpperCase(),
                        b2 != null ?ANSI_GREEN+ "🎫 Event Name : " +ANSI_RESET+ b2.getEventName().toUpperCase() : "");

                // Row 2 – Booking ID
// Row 2 – Booking ID
                centerPrintf("%-55s %-55s\n",
                        "Booking ID: " + b1.getBookingId(),
                        b2 != null ? "Booking ID: " + b2.getBookingId() : "");


                // Row 3 – Tickets
                centerPrintf("%-55s %-55s\n",
                        "Tickets: " + b1.getTicketCount(),
                        b2 != null ? ANSI_GREEN+"No.of.Tickets: "+ANSI_RESET + b2.getTicketCount() : "");

                // Row 4 – Amount
                centerPrintf("%-55s %-55s\n",
                        "Amount: " + ctx.formatCurrency(b1.getTotalAmount()),
                        b2 != null ? ANSI_GREEN+"Total Amount: "+ANSI_RESET + ctx.formatCurrency(b2.getTotalAmount()) : "");

                // Row 5 – Date
                centerPrintf("%-55s %-55s\n\n",
                        "Date: " + b1.getBookingDate(),
                        b2 != null ? ANSI_GREEN+"Event Date: "+ANSI_RESET + b2.getBookingDate() : "");
            }

            centerPrintf("\nPage %d/%d\n",
                    page + 1,
                    (myBookings.size() + pageSize - 1) / pageSize);

            ConsoleUI.printPaginationPrompt();
            String input = sc.nextLine().trim().toLowerCase();

            if (input.equals("n") && end < myBookings.size()) page++;
            else if (input.equals("p") && page > 0) page--;
            else break;
        }
    }


    // ================= CANCEL BOOKING =================
    private static void cancelBooking() throws EventBookingException {

        // ✅ Show only current user's bookings
        viewMyBookings();

        String bid = input(ANSI_YELLOW + "🎫 Enter Booking ID: " + ANSI_RESET);

        Booking booking = ctx.bookings.stream()
                .filter(b -> b.getBookingId().equalsIgnoreCase(bid))
                .findFirst()
                .orElseThrow(() -> new EventBookingException("Booking not found"));

        // ✅ Extra security check
        if (!booking.getUserId().equals(ctx.currentUser.getUserId()))
            throw new UnauthorizedCancellationException();

        Event event = ctx.events.stream()
                .filter(e -> e.getEventId().equals(booking.getEventId()))
                .findFirst()
                .orElse(null);

        centerPrint(ANSI_YELLOW + "⚠️ You are about to cancel:" + ANSI_RESET);
        centerPrint(ANSI_GREEN + "Event: " + ANSI_RESET + booking.getEventName());
        centerPrint(ANSI_CYAN + "Tickets: " + ANSI_RESET + booking.getTicketCount());
        centerPrint(ANSI_PURPLE + "Refund: " + ANSI_RESET + ctx.formatCurrency(booking.getTotalAmount()));

        String confirm = input(ANSI_YELLOW + "Confirm cancellation? (y/n): " + ANSI_RESET);

        if (!confirm.equalsIgnoreCase("y")) {
            centerPrint(ANSI_RED + "❌ Cancellation aborted." + ANSI_RESET);
            return;
        }

        if (event != null) event.cancelSeats(booking.getTicketCount());

        ctx.bookings.remove(booking);
        ctx.saveAll();

        centerPrint("=====================================");
        centerPrint(ANSI_GREEN + "✅ Booking cancelled successfully!" + ANSI_RESET);
        centerPrint("=====================================");
        centerPrint(ANSI_GREEN + "✅ Refund of " + ANSI_RESET
                + ctx.formatCurrency(booking.getTotalAmount()) + " initiated.");
    }

    /// ================= CREATE EVENT =================
    private static void createEvent() {

        centerPrint("==================================================");
        centerPrint(ANSI_GREEN + "              ➕ CREATE NEW EVENT               " + ANSI_RESET);
        centerPrint("==================================================");

        centerPrint(ANSI_YELLOW + "Select Event Type:" + ANSI_RESET);

        int i = 1;
        for (EventType type : EventType.values()) {
            centerPrint(String.format("   %d) %-30s", i++, type.getDisplay()));
        }

        int choice;
        try {
            choice = Integer.parseInt(input("Choice: "));
        } catch (NumberFormatException e) {
            choice = 1;
        }

        EventType eventType = EventType.values()[Math.max(0,
                Math.min(choice - 1, EventType.values().length - 1))];

        String name = input(ANSI_YELLOW + "Event Name        : " + ANSI_RESET);
        String location = input(ANSI_YELLOW + "Location          : " + ANSI_RESET);

        String dateStr;
        LocalDate eventDate = null;

        while (true) {
            dateStr = input(ANSI_YELLOW + "Date (YYYY-MM-DD) : " + ANSI_RESET);
            try {
                eventDate = LocalDate.parse(dateStr);
                if (eventDate.isBefore(LocalDate.now())) {
                    centerPrint(ANSI_RED + "❌ Event date must be in the future." + ANSI_RESET);
                    continue;
                }
                break;
            } catch (DateTimeParseException e) {
                centerPrint(ANSI_RED + "❌ Invalid date format! Use YYYY-MM-DD." + ANSI_RESET);
            }
        }

        int seats = 0;
        while (seats <= 0) {
            try {
                seats = Integer.parseInt(input("Max Participants  : "));
            } catch (NumberFormatException ignored) {
                centerPrint(ANSI_RED + "❌ Invalid number!" + ANSI_RESET);
            }
        }

        double price = 0;
        while (price <= 0) {
            try {
                price = Double.parseDouble(input("Base Price        : "));
            } catch (NumberFormatException ignored) {
                centerPrint(ANSI_RED + "❌ Invalid number!" + ANSI_RESET);
            }
        }

        // Check for duplicate event name on same date
        String finalName = name;
        String finalDate = dateStr;

        boolean exists = ctx.events.stream().anyMatch(e ->
                e.getName().equalsIgnoreCase(finalName) && e.getDate().equals(finalDate)
        );

        if (exists) {
            centerPrint(ANSI_RED + "❌ Event already exists on this date." + ANSI_RESET);
            return;
        }

        // Confirmation prompt
        centerPrint("==================================================");
        centerPrint(ANSI_YELLOW + "                 EVENT SUMMARY                   " + ANSI_RESET);
        centerPrint("==================================================");

        centerPrint(String.format("%-50s",
                ANSI_PURPLE + "Type:            " + ANSI_RESET + eventType.getDisplay()));

        centerPrint(String.format("%-50s",
                ANSI_PURPLE + "Name:            " + ANSI_RESET + name));

        centerPrint(String.format("%-50s",
                ANSI_PURPLE + "Location:        " + ANSI_RESET + location));

        centerPrint(String.format("%-50s",
                ANSI_PURPLE + "Date:            " + ANSI_RESET + dateStr));

        centerPrint(String.format("%-50s",
                ANSI_PURPLE + "Max Participants:" + ANSI_RESET + " " + seats));

        centerPrint(String.format("%-50s",
                ANSI_PURPLE + "Base Price:      " + ANSI_RESET + ctx.formatCurrency(price)));

        String confirm = input("Confirm creation? (y/n): ");
        if (!confirm.equalsIgnoreCase("y")) {
            centerPrint("==================================================");
            centerPrint(ANSI_RED + "❌ Event creation cancelled." + ANSI_RESET);
            centerPrint("==================================================");
            return;
        }

        String id = "EVT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Event event = switch (eventType) {
            case MUSIC -> new MusicEvent(id, name, location, dateStr, seats, price);
            case SPORTS -> new SportsEvent(id, name, location, dateStr, seats, price);
            case TECH -> new TechEvent(id, name, location, dateStr, seats, price);
            case MOVIE -> new MovieEvent(id, name, location, dateStr, seats, price);
            case FOOD -> new FoodEvent(id, name, location, dateStr, seats, price);
            case TRAVEL -> new TravelEvent(id, name, location, dateStr, seats, price);
        };

        ctx.events.add(event);
        ctx.saveAll();

        centerPrint("==================================================");
        centerPrint(ANSI_GREEN + "✅ Event created successfully!" + ANSI_RESET);
        centerPrint("==================================================");
        centerPrint(ANSI_YELLOW + "Event ID          : " + ANSI_RESET + id);
    }


    // ================= REMOVE EVENT =================
    private static void removeEvent() {
        browseEvents();

        String id = input(ANSI_RED + "🗑️ Enter Event ID to remove: " + ANSI_RESET);

        Event event = ctx.events.stream()
                .filter(e -> e.getEventId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);

        if (event == null) {
            centerPrint(ANSI_RED + "❌ Event not found!" + ANSI_RESET);
            return;
        }

        if (ctx.bookings.stream().anyMatch(b -> b.getEventId().equals(id))) {
            centerPrint(ANSI_RED + "❌ Cannot remove event with existing bookings!" + ANSI_RESET);
            return;
        }

        String confirm = input(ANSI_GREEN + "Confirm deletion of " + ANSI_RESET + event.getName() + "'? (y/n): ");
        if (confirm.equalsIgnoreCase("y")) {
            ctx.events.remove(event);
            ctx.saveAll();
            centerPrint("=====================================");
            centerPrint(ANSI_GREEN + "✅ Event removed successfully!" + ANSI_RESET);
            centerPrint("=====================================");
        }
    }

    // ================= VIEW ALL BOOKINGS (ADMIN) =================
    private static void viewAllBookings() {

        if (ctx.bookings.isEmpty()) {
            centerPrint(ANSI_CYAN + "📭 No bookings found." + ANSI_RESET);
            return;
        }

        centerPrint("==================================================");
        centerPrint(ANSI_GREEN + "              💰 ALL BOOKINGS                   " + ANSI_RESET);
        centerPrint("==================================================");

        List<Booking> bookingList = ctx.bookings;
        int page = 0;
        int pageSize = 5;

        while (true) {

            int start = page * pageSize;
            int end = Math.min(start + pageSize, bookingList.size());
            if (start >= end) break;

            for (int i = start; i < end; i++) {

                Booking b = bookingList.get(i);

                centerPrint("┌───────────────────────────────────────────────┐");

                ConsoleUI.printBoxLine(ANSI_CYAN + "Booking ID:" + ANSI_RESET, b.getBookingId(), 10);
                ConsoleUI.printBoxLine(ANSI_CYAN + "Customer:" + ANSI_RESET, b.getUserName(), 10);
                ConsoleUI.printBoxLine(ANSI_CYAN + "Event:" + ANSI_RESET, b.getEventName(), 10);
                ConsoleUI.printBoxLine(ANSI_CYAN + "Tickets:" + ANSI_RESET, String.valueOf(b.getTicketCount()), 10);
                ConsoleUI.printBoxLine(ANSI_CYAN + "Amount:" + ANSI_RESET, ctx.formatCurrency(b.getTotalAmount()), 10);
                ConsoleUI.printBoxLine(ANSI_CYAN + "Date:" + ANSI_RESET, b.getBookingDate(), 10);

                centerPrint("└───────────────────────────────────────────────┘");

            }

            // Revenue section
            double totalRevenue = ctx.bookings.stream()
                    .mapToDouble(Booking::getTotalAmount)
                    .sum();

            centerPrint("═══════════════════════════════════════════════════");
            centerPrint(ANSI_PURPLE + "   Total Revenue : " + ANSI_RESET
                    + ctx.formatCurrency(totalRevenue));
            centerPrint("═══════════════════════════════════════════════════");

            centerPrintf("Page %d / %d\n",
                    page + 1,
                    (bookingList.size() + pageSize - 1) / pageSize);

            ConsoleUI.printPaginationPrompt();
            String input = sc.nextLine().trim().toLowerCase();

            if (input.equals("n") && end < bookingList.size()) {
                page++;
            } else if (input.equals("p") && page > 0) {
                page--;
            } else {
                break;
            }
        }
    }

    // ================= ANALYTICS (ADMIN) =================
    private static void showAnalytics() {

        centerPrint("=====================================");
        centerPrint(ANSI_GREEN + "📊 ANALYTICS DASHBOARD" + ANSI_RESET);
        centerPrint("=====================================");

        // Total Events
        centerPrint(ANSI_BLUE + " 📋 Total Events Created: " + ANSI_RESET + ctx.events.size());

        // Total Bookings
        centerPrint(ANSI_BLUE + "   🎫 Total Bookings      :  " + ANSI_RESET + ctx.bookings.size());

        // Total Revenue
        double totalRevenue = ctx.bookings.stream()
                .mapToDouble(Booking::getTotalAmount)
                .sum();

        centerPrint(ANSI_BLUE + "   💰 Total Revenue        : " + ANSI_RESET
                + ctx.formatCurrency(totalRevenue));

        // ================= PAYMENT ANALYTICS (NEW) =================
        centerPrint("=====================================");
        centerPrint(ANSI_PURPLE + "💳 PAYMENT ANALYTICS" + ANSI_RESET);
        centerPrint("=====================================");

        int totalPayments = ctx.payments.size();

        long successPayments = ctx.payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.SUCCESS)
                .count();

        long failedPayments = ctx.payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.FAILED)
                .count();

        centerPrint(ANSI_BLUE + "   Total Payments        : " + ANSI_RESET + totalPayments);
        centerPrint(ANSI_GREEN + "   Successful Payments   : " + ANSI_RESET + successPayments);
        centerPrint(ANSI_RED + "   Failed Payments       : " + ANSI_RESET + failedPayments);

        if (totalPayments > 0) {
            double successRate = (successPayments * 100.0) / totalPayments;
            centerPrintf(ANSI_YELLOW + "   Payment Success Rate  : %.1f%%" + ANSI_RESET, successRate);
        }

        // ================= MOST POPULAR EVENT =================
        if (!ctx.bookings.isEmpty()) {

            Map<String, Integer> eventBookingCount = new HashMap<>();

            for (Booking b : ctx.bookings) {
                eventBookingCount.put(
                        b.getEventId(),
                        eventBookingCount.getOrDefault(b.getEventId(), 0) + b.getTicketCount()
                );
            }
        }
    }
}


