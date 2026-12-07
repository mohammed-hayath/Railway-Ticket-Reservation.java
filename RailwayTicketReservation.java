import java.util.Scanner;

abstract class Person {
    String name;
    int age;
    Person(String name, int age) { this.name = name; this.age = age; }
    abstract void displayDetails();
}

class Passenger extends Person {
    String phone;
    Passenger(String name, int age, String phone) {
        super(name, age); this.phone = phone;
    }
    void displayDetails() {
        System.out.println("Passenger: " + name + "\nAge: " + age + "\nPhone: " + phone);
    }
}

enum SeatType { GENERAL, SLEEPER, AC }

interface Reservable {
    void bookTicket(Passenger p, Train t, SeatType type) throws ReservationException;
    void cancelTicket(int id) throws ReservationException;
}

class ReservationException extends Exception {
    ReservationException(String message) { super(message); }
}

class Train {
    int number;
    String name, source, destination;
    boolean[] seats;
    double fare;

    Train(int number, String name, String source, String destination, int count, double fare) {
        this.number = number; this.name = name; this.source = source;
        this.destination = destination; this.seats = new boolean[count]; this.fare = fare;
    }
    synchronized int allocateSeat() {
        for (int i = 0; i < seats.length; i++)
            if (!seats[i]) { seats[i] = true; return i + 1; }
        return -1;
    }
    synchronized void releaseSeat(int seat) {
        if (seat > 0 && seat <= seats.length) seats[seat - 1] = false;
    }
    int availableSeats() {
        int count = 0;
        for (boolean seat : seats) if (!seat) count++;
        return count;
    }
    void displayTrain() {
        System.out.println(number + " " + name + " " + source + " to " + destination
                + " Fare: Rs." + fare + " Available: " + availableSeats());
    }
}

class Ticket {
    Integer id;
    Passenger passenger;
    Train train;
    SeatType type;
    int seat;
    double amount;
    boolean active = true;

    Ticket(Integer id, Passenger p, Train t, SeatType type, int seat, double amount) {
        this.id = id; this.passenger = p; this.train = t;
        this.type = type; this.seat = seat; this.amount = amount;
    }
    void displayTicket() {
        System.out.println("\n--- TICKET DETAILS ---");
        System.out.println("Ticket ID: " + id);
        passenger.displayDetails();
        System.out.println("Train: " + train.name + " (" + train.number + ")");
        System.out.println("Route: " + train.source + " to " + train.destination);
        System.out.println("Seat Type: " + type + "\nSeat Number: " + seat);
        System.out.println("Fare: Rs." + amount);
        System.out.println("Status: " + (active ? "CONFIRMED" : "CANCELLED"));
    }
}

class RailwayReservation implements Reservable {
    Train[] trains = {
        new Train(12627, "Karnataka Express", "Bengaluru", "New Delhi", 5, 850),
        new Train(16515, "Karwar Express", "Bengaluru", "Karwar", 5, 600),
        new Train(16227, "Mysuru Express", "Mysuru", "Bengaluru", 5, 250)
    };
    Ticket[] tickets = new Ticket[100];
    int ticketCount = 0, nextTicketId = 1001;

    void displayTrains() {
        System.out.println("\nTRAIN DETAILS");
        for (Train t : trains) t.displayTrain();
    }
    Train findTrain(int number) {
        for (Train t : trains) if (t.number == number) return t;
        return null;
    }
    public synchronized void bookTicket(Passenger p, Train t, SeatType type)
            throws ReservationException {
        if (ticketCount == tickets.length) throw new ReservationException("Reservation limit reached.");
        int seat = t.allocateSeat();
        if (seat == -1) throw new ReservationException("No seats available on this train.");
        double amount = t.fare + (type == SeatType.SLEEPER ? 150 : type == SeatType.AC ? 400 : 0);
        Integer id = nextTicketId++; // Autoboxing
        Ticket ticket = new Ticket(id, p, t, type, seat, amount);
        tickets[ticketCount++] = ticket;
        System.out.println("\nTicket booked successfully!");
        ticket.displayTicket();
    }
    public synchronized void cancelTicket(int id) throws ReservationException {
        for (int i = 0; i < ticketCount; i++)
            if (tickets[i].id == id && tickets[i].active) {
                tickets[i].active = false;
                tickets[i].train.releaseSeat(tickets[i].seat);
                System.out.println("Ticket " + id + " cancelled successfully.");
                return;
            }
        throw new ReservationException("Active ticket ID not found.");
    }
    void searchTicket(int id) {
        for (int i = 0; i < ticketCount; i++)
            if (tickets[i].id == id) { tickets[i].displayTicket(); return; }
        System.out.println("Ticket not found.");
    }
    void displayAllTickets() {
        boolean found = false;
        for (int i = 0; i < ticketCount; i++)
            if (tickets[i].active) { tickets[i].displayTicket(); found = true; }
        if (!found) System.out.println("No active reservations.");
    }
}

class RailwayNotice extends Thread {
    public void run() {
        System.out.println("\n[Railway Notice] Carry a valid photo ID during travel.");
    }
}

public class RailwayTicketReservation {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        RailwayReservation system = new RailwayReservation();
        new RailwayNotice().start();
        int choice = -1;

        do {
            System.out.println("\n===== RAILWAY TICKET RESERVATION =====");
            System.out.println("1. View Trains\n2. Book Ticket\n3. Cancel Ticket");
            System.out.println("4. Search Ticket\n5. View All Active Tickets\n0. Exit");
            System.out.print("Enter your choice: ");
            try {
                choice = sc.nextInt();
                switch (choice) {
                    case 1: system.displayTrains(); break;
                    case 2:
                        sc.nextLine();
                        System.out.print("Enter passenger name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter age: ");
                        int age = sc.nextInt(); sc.nextLine();
                        System.out.print("Enter phone number: ");
                        String phone = sc.nextLine();
                        system.displayTrains();
                        System.out.print("Enter train number: ");
                        Train train = system.findTrain(sc.nextInt());
                        if (train == null) { System.out.println("Invalid train number."); break; }
                        System.out.println("Seat Type: 1.GENERAL  2.SLEEPER  3.AC");
                        System.out.print("Choose seat type: ");
                        int s = sc.nextInt();
                        if (s < 1 || s > 3) { System.out.println("Invalid seat type."); break; }
                        system.bookTicket(new Passenger(name, age, phone), train, SeatType.values()[s - 1]);
                        break;
                    case 3:
                        System.out.print("Enter ticket ID to cancel: ");
                        system.cancelTicket(sc.nextInt()); break;
                    case 4:
                        System.out.print("Enter ticket ID to search: ");
                        system.searchTicket(sc.nextInt()); break;
                    case 5: system.displayAllTickets(); break;
                    case 0: System.out.println("Thank you for using Railway Reservation System."); break;
                    default: System.out.println("Invalid choice. Try again.");
                }
            } catch (ReservationException e) {
                System.out.println("Reservation Error: " + e.getMessage()); choice = -1;
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter numbers where required.");
                sc.nextLine(); choice = -1;
            }
        } while (choice != 0);
        sc.close();
    }
}
