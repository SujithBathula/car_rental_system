package com.carrental.main;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import com.carrental.exception.BookingConflictException;
import com.carrental.exception.ValidationException;
import com.carrental.model.Booking;
import com.carrental.model.Customer;
import com.carrental.model.Vehicle;
import com.carrental.model.VehicleType;
import com.carrental.service.BookingService;
import com.carrental.service.CustomerService;
import com.carrental.service.VehicleService;
import com.carrental.util.DBConnectionUtil;
import com.carrental.util.DateUtil;

/**
 * Menu-driven console front end for the Car Rental System.
 * Run this class's main method after configuring src/main/resources/db.properties
 * and creating the schema (see database/schema.sql).
 */
public class CarRentalApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final CustomerService customerService = new CustomerService();
    private static final VehicleService vehicleService = new VehicleService();
    private static final BookingService bookingService = new BookingService();

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("        CAR RENTAL MANAGEMENT SYSTEM");
        System.out.println("=================================================");

        if (!DBConnectionUtil.testConnection()) {
            System.out.println("Could not connect to the database.");
            System.out.println("Check src/main/resources/db.properties and make sure MySQL is running");
            System.out.println("and that database/schema.sql has been executed.");
            return;
        }
        System.out.println("Connected to the database successfully.\n");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1": registerCustomer(); break;
                    case "2": addVehicle(); break;
                    case "3": viewAllVehicles(); break;
                    case "4": searchAvailableVehicles(); break;
                    case "5": bookVehicle(); break;
                    case "6": viewBookingsByCustomer(); break;
                    case "7": viewAllBookings(); break;
                    case "8": cancelBooking(); break;
                    case "0":
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose a number from the menu.");
                }
            } catch (ValidationException | BookingConflictException e) {
                System.out.println("\n[!] " + e.getMessage());
            } catch (DateTimeParseException e) {
                System.out.println("\n[!] Invalid date format. Please use yyyy-MM-dd (e.g. 2026-07-15).");
            } catch (Exception e) {
                System.out.println("\n[!] Unexpected error: " + e.getMessage());
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("-------------------------------------------------");
        System.out.println(" 1. Register a customer");
        System.out.println(" 2. Add a vehicle to the fleet");
        System.out.println(" 3. View all vehicles");
        System.out.println(" 4. Search available vehicles by type & dates");
        System.out.println(" 5. Book a vehicle");
        System.out.println(" 6. View a customer's bookings");
        System.out.println(" 7. View all bookings");
        System.out.println(" 8. Cancel a booking");
        System.out.println(" 0. Exit");
        System.out.println("-------------------------------------------------");
        System.out.print("Choose an option: ");
    }

    // ---------------------------------------------------------------
    // Menu actions
    // ---------------------------------------------------------------

    private static void registerCustomer() throws Exception {
        System.out.println("\n-- Register a new customer --");
        String fullName = prompt("Full name: ");
        String email = prompt("Email: ");
        String phone = prompt("Phone: ");
        String license = prompt("Driving license number: ");
        String address = prompt("Address (optional): ");

        Customer customer = customerService.registerCustomer(fullName, email, phone, license, address);
        System.out.println("Customer registered successfully -> " + customer);
    }

    private static void addVehicle() throws Exception {
        System.out.println("\n-- Add a vehicle to the fleet --");
        VehicleType type = promptVehicleType();
        String brand = prompt("Brand: ");
        String model = prompt("Model: ");
        String registration = prompt("Registration number: ");
        double dailyRate = Double.parseDouble(prompt("Daily rate: "));

        Vehicle vehicle = vehicleService.addVehicle(type, brand, model, registration, dailyRate);
        System.out.println("Vehicle added successfully -> " + vehicle);
    }

    private static void viewAllVehicles() throws Exception {
        System.out.println("\n-- All vehicles in the fleet --");
        List<Vehicle> vehicles = vehicleService.getAllVehicles();
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles found.");
            return;
        }
        printVehicleTableHeader();
        for (Vehicle v : vehicles) {
            printVehicleRow(v);
        }
    }

    private static void searchAvailableVehicles() throws Exception {
        System.out.println("\n-- Search available vehicles --");
        VehicleType type = promptVehicleType();
        LocalDate start = promptDate("Pickup date (yyyy-MM-dd): ");
        LocalDate end = promptDate("Return date (yyyy-MM-dd): ");

        List<Vehicle> available = vehicleService.findAvailableVehicles(type, start, end);
        if (available.isEmpty()) {
            System.out.println("No " + type + " vehicles are available for that date range.");
            return;
        }
        long days = DateUtil.rentalDays(start, end);
        System.out.println("Available " + type + " vehicles for " + days + " day(s):");
        printVehicleTableHeader();
        for (Vehicle v : available) {
            printVehicleRow(v);
        }
    }

    private static void bookVehicle() throws Exception {
        System.out.println("\n-- Book a vehicle --");
        int customerId = Integer.parseInt(prompt("Customer ID: "));
        int vehicleId = Integer.parseInt(prompt("Vehicle ID: "));
        LocalDate start = promptDate("Pickup date (yyyy-MM-dd): ");
        LocalDate end = promptDate("Return date (yyyy-MM-dd): ");

        Booking booking = bookingService.bookVehicle(customerId, vehicleId, start, end);
        System.out.println("Booking confirmed -> " + booking);
    }

    private static void viewBookingsByCustomer() throws Exception {
        System.out.println("\n-- Bookings for a customer --");
        int customerId = Integer.parseInt(prompt("Customer ID: "));
        List<Booking> bookings = bookingService.getBookingsByCustomer(customerId);
        if (bookings.isEmpty()) {
            System.out.println("No bookings found for customer #" + customerId + ".");
            return;
        }
        printBookingTableHeader();
        for (Booking b : bookings) {
            printBookingRow(b);
        }
    }

    private static void viewAllBookings() throws Exception {
        System.out.println("\n-- All bookings --");
        List<Booking> bookings = bookingService.getAllBookings();
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        printBookingTableHeader();
        for (Booking b : bookings) {
            printBookingRow(b);
        }
    }

    private static void cancelBooking() throws Exception {
        System.out.println("\n-- Cancel a booking --");
        int bookingId = Integer.parseInt(prompt("Booking ID: "));
        bookingService.cancelBooking(bookingId);
        System.out.println("Booking #" + bookingId + " has been cancelled.");
    }

    // ---------------------------------------------------------------
    // Input helpers
    // ---------------------------------------------------------------

    private static String prompt(String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }

    private static LocalDate promptDate(String label) {
        System.out.print(label);
        return DateUtil.parse(scanner.nextLine().trim());
    }

    private static VehicleType promptVehicleType() {
        System.out.println("Vehicle types: " + java.util.Arrays.toString(VehicleType.values()));
        System.out.print("Vehicle type: ");
        String input = scanner.nextLine().trim().toUpperCase();
        return VehicleType.valueOf(input);
    }

    // ---------------------------------------------------------------
    // Table printing helpers
    // ---------------------------------------------------------------

    private static void printVehicleTableHeader() {
        System.out.printf("%-4s %-10s %-12s %-10s %-14s %10s %-12s%n",
                "ID", "Type", "Brand", "Model", "Registration", "Rate/Day", "Status");
    }

    private static void printVehicleRow(Vehicle v) {
        System.out.printf("%-4d %-10s %-12s %-10s %-14s %10.2f %-12s%n",
                v.getVehicleId(), v.getVehicleType(), v.getBrand(), v.getModel(),
                v.getRegistrationNumber(), v.getDailyRate(), v.getStatus());
    }

    private static void printBookingTableHeader() {
        System.out.printf("%-6s %-10s %-9s %-12s %-12s %10s %-10s%n",
                "ID", "Customer", "Vehicle", "Start", "End", "Total", "Status");
    }

    private static void printBookingRow(Booking b) {
        System.out.printf("%-6d %-10d %-9d %-12s %-12s %10.2f %-10s%n",
                b.getBookingId(), b.getCustomerId(), b.getVehicleId(),
                b.getStartDate(), b.getEndDate(), b.getTotalAmount(), b.getStatus());
    }
}
