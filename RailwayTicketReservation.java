import java.util.Scanner;

// Railway Ticket Reservation Mini Project
// Concepts used: classes, objects, constructors, methods, arrays, inheritance,
// abstract classes, interfaces, method overriding, packages/imports, exceptions,
// threads, synchronization, enumerations and autoboxing.

abstract class Person {
    String name;
    int age;

    Person(String name, int age) {
        this.name = name;
        this.age = age;
    }

    abstract void displayDetails();
}

class Passenger extends Person {
    String phone;

    Passenger(String name, int age, String phone) {
        super(name, age);
        this.phone = phone;
    }

    void displayDetails() {
        System.out.println("Passenger: " + name);
        System.out.println("Age: " + age);
        System.out.println("Phone: " + phone);
    }
}

enum SeatType {
    GENERAL, SLEEPER, AC
}

interface Reservable {
    void bookTicket(Passenger passenger, Train train, SeatType type)
            throws ReservationException;
    void cancelTicket(int ticketId) throws ReservationException;
}

class ReservationException extends Exception {
    ReservationException(String message) {
        super(message);
    }
}

class Train {
    int trainNumber;
    String trainName;
    String source;
    String destination;
    boolean[] seats;
    double fare;

    Train(int trainNumber, String trainName, String source,
          String destination, int totalSeats, double fare) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
        this.seats = new boolean[totalSeats];
        this.fare = fare;
    }

    synchronized int allocateSeat() {
        for (int i = 0; i < seats.length; i++) {
            if (!seats[i]) {
                seats[i] = true;
                return i + 1;
            }
        }
        return -1;
    }

    synchronized void releaseSeat(int seatNumber) {
        if (seatNumber >= 1 && seatNumber <= seats.length) {
            seats[seatNumber - 1] = false;
        }
    }

    int availableSeats() {
        int count = 0;
        for (int i = 0; i < seats.length; i++) {
            if (!seats[i]) {
                count++;
            }
        }
        return count;
    }

    void displayTrain() {
        System.out.println(trainNumber + "  " + trainName + "  "
                + source + " to " + destination + "  Fare: Rs." + fare
                + "  Available seats: " + availableSeats());
    }
}

class Ticket {
    Integer ticketId; // Integer demonstrates wrapper class and autoboxing
    Passenger passenger;
    Train train;
    SeatType seatType;
    int seatNumber;
    double amount;
    boolean active;

    Ticket(Integer ticketId, Passenger passenger, Train train,
           SeatType seatType, int seatNumber, double amount) {
        this.ticketId = ticketId;
        this.passenger = passenger;
        this.train = train;
        this.seatType = seatType;
        this.seatNumber = seatNumber;
        this.amount = amount;
        this.active = true;
    }

    void displayTicket() {
        System.out.println("\n----- TICKET DETAILS -----");
        System.out.println("Ticket ID: " + ticketId);
        passenger.displayDetails();
        System.out.println("Train: " + train.trainName + " (" + train.trainNumber + ")");
        System.out.println("Route: " + train.source + " to " + train.destination);
        System.out.println("Seat Type: " + seatType);
        System.out.println("Seat Number: " + seatNumber);
        System.out.println("Fare: Rs." + amount);
        System.out.println("Status: " + (active ? "CONFIRMED" : "CANCELLED"));
        System.out.println("--------------------------");
    }
}

class RailwayReservation implements Reservable {
    Train[] trains;
    Ticket[] tickets;
    int ticketCount;
    int nextTicketId;

    RailwayReservation() {
        trains = new Train[3];
        trains[0] = new Train(12627, "Karnataka Express", "Bengaluru",
                "New Delhi", 5, 850.0);
        trains[1] = new Train(16515, "Karwar Express", "Bengaluru",
                "Karwar", 5, 600.0);
        trains[2] = new Train(16227, "Mysuru Express", "Mysuru",
                "Bengaluru", 5, 250.0);

        tickets = new Ticket[100];
        ticketCount = 0;
        nextTicketId = 1001;
    }

    void displayTrains() {
        System.out.println("\nTRAIN DETAILS");
        for (int i = 0; i < trains.length; i++) {
            trains[i].displayTrain();
        }
    }

    Train findTrain(int trainNumber) {
        for (int i = 0; i < trains.length; i++) {
            if (trains[i].trainNumber == trainNumber) {
                return trains[i];
            }
        }
        return null;
    }

    public synchronized void bookTicket(Passenger passenger, Train train,
                                        SeatType type)
            throws ReservationException {
        if (ticketCount >= tickets.length) {
            throw new ReservationException("Reservation limit reached.");
        }

        int seat = train.allocateSeat();
        if (seat == -1) {
            throw new ReservationException("No seats available on this train.");
        }

        double amount = train.fare;
        if (type == SeatType.SLEEPER) {
            amount = amount + 150;
        } else if (type == SeatType.AC) {
            amount = amount + 400;
        }

        Integer id = nextTicketId++; // primitive int is autoboxed to Integer
        Ticket ticket = new Ticket(id, passenger, train, type, seat, amount);
        tickets[ticketCount] = ticket;
        ticketCount++;

        System.out.println("\nTicket booked successfully!");
        ticket.displayTicket();
    }

    public synchronized void cancelTicket(int ticketId)
            throws ReservationException {
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i].ticketId.intValue() == ticketId && tickets[i].active) {
                tickets[i].active = false;
                tickets[i].train.releaseSeat(tickets[i].seatNumber);
                System.out.println("Ticket " + ticketId + " cancelled successfully.");
                return;
            }
        }
        throw new ReservationException("Active ticket ID not found.");
    }

    void searchTicket(int ticketId) {
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i].ticketId.intValue() == ticketId) {
                tickets[i].displayTicket();
                return;
            }
        }
        System.out.println("Ticket not found.");
    }

    void displayAllTickets() {
        boolean found = false;
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i].active) {
                tickets[i].displayTicket();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No active reservations.");
        }
    }
}

// A separate thread displays a short railway system notice.
class RailwayNotice extends Thread {
    public void run() {
        System.out.println("\n[Railway Notice] Please carry a valid photo ID during travel.");
    }
}

public class RailwayTicketReservation {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        RailwayReservation system = new RailwayReservation();

        RailwayNotice notice = new RailwayNotice();
        notice.start();

        int choice;
        do {
            System.out.println("\n===== RAILWAY TICKET RESERVATION =====");
            System.out.println("1. View Trains");
            System.out.println("2. Book Ticket");
            System.out.println("3. Cancel Ticket");
            System.out.println("4. Search Ticket");
            System.out.println("5. View All Active Tickets");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            try {
                choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        system.displayTrains();
                        break;

                    case 2:
                        sc.nextLine(); // consume newline
                        System.out.print("Enter passenger name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter age: ");
                        int age = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter phone number: ");
                        String phone = sc.nextLine();

                        system.displayTrains();
                        System.out.print("Enter train number: ");
                        int trainNumber = sc.nextInt();
                        Train train = system.findTrain(trainNumber);

                        if (train == null) {
                            System.out.println("Invalid train number.");
                            break;
                        }

                        System.out.println("Seat Type: 1.GENERAL  2.SLEEPER  3.AC");
                        System.out.print("Choose seat type: ");
                        int seatChoice = sc.nextInt();
                        SeatType type;

                        if (seatChoice == 1) {
                            type = SeatType.GENERAL;
                        } else if (seatChoice == 2) {
                            type = SeatType.SLEEPER;
                        } else if (seatChoice == 3) {
                            type = SeatType.AC;
                        } else {
                            System.out.println("Invalid seat type.");
                            break;
                        }

                        Passenger passenger = new Passenger(name, age, phone);
                        system.bookTicket(passenger, train, type);
                        break;

                    case 3:
                        System.out.print("Enter ticket ID to cancel: ");
                        int cancelId = sc.nextInt();
                        system.cancelTicket(cancelId);
                        break;

                    case 4:
                        System.out.print("Enter ticket ID to search: ");
                        int searchId = sc.nextInt();
                        system.searchTicket(searchId);
                        break;

                    case 5:
                        system.displayAllTickets();
                        break;

                    case 0:
                        System.out.println("Thank you for using Railway Reservation System.");
                        break;

                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (ReservationException e) {
                System.out.println("Reservation Error: " + e.getMessage());
                choice = -1;
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter numbers where required.");
                sc.nextLine();
                choice = -1;
            }
        } while (choice != 0);

        sc.close();
    }
}
