import java.io.*;
import java.util.Scanner;

/* ================= INTERFACE ================= */
interface Reservable {
    void reserveTicket() throws Exception;
}

/* ================= ABSTRACT CLASS ================= */
abstract class Transport {

    private static int idCounter = 1000;   // auto ID counter

    private String transportId;
    private String source;
    private String destination;

    public Transport(String source, String destination) {
        this.transportId = generateId();
        this.source = source;
        this.destination = destination;
    }

    private String generateId() {
        return getType().substring(0, 1).toUpperCase() + (++idCounter);
    }

    public String getTransportId() {
        return transportId;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }

    public abstract double calculatePrice(); // polymorphism
    public abstract String getType();
}

/* ================= BUS CLASS ================= */
class Bus extends Transport {

    public Bus(String source, String destination) {
        super(source, destination);
    }

    @Override
    public double calculatePrice() {
        return 500; // System-assigned fixed bus fare
    }

    @Override
    public String getType() {
        return "Bus";
    }
}

/* ================= TRAIN CLASS ================= */
class Train extends Transport {

    public Train(String source, String destination) {
        super(source, destination);
    }

    @Override
    public double calculatePrice() {
        return 800; // System-assigned fixed train fare
    }

    @Override
    public String getType() {
        return "Train";
    }
}

/* ================= PASSENGER CLASS ================= */
class Passenger {

    private String name;
    private int age;

    public Passenger(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}

/* ================= RESERVATION CLASS ================= */
class TicketReservation implements Reservable, Runnable {

    private Passenger passenger;
    private Transport transport;

    public TicketReservation(Passenger passenger, Transport transport) {
        this.passenger = passenger;
        this.transport = transport;
    }

    @Override
    public void reserveTicket() throws Exception {
        if (passenger.getAge() <= 0) {
            throw new Exception("Invalid age!");
        }
        saveToFile();
    }

    private synchronized void saveToFile() throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter("reservations.txt", true));

        bw.write("Passenger Name: " + passenger.getName());
        bw.newLine();
        bw.write("Age: " + passenger.getAge());
        bw.newLine();
        bw.write("Transport Type: " + transport.getType());
        bw.newLine();
        bw.write("Transport ID: " + transport.getTransportId());
        bw.newLine();
        bw.write("Route: " + transport.getSource() + " -> " + transport.getDestination());
        bw.newLine();
        bw.write("Ticket Price: " + transport.calculatePrice());
        bw.newLine();
        bw.write("--------------------------------");
        bw.newLine();

        bw.close();
    }

    @Override
    public void run() {
        try {
            reserveTicket();
            System.out.println("\n✅ Ticket Reserved Successfully!");
            System.out.println("💰 Price: " + transport.calculatePrice());
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}

/* ================= MAIN CLASS ================= */
public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {
            System.out.print("Enter passenger name: ");
            String name = sc.nextLine();

            System.out.print("Enter passenger age: ");
            int age = sc.nextInt();
            sc.nextLine();

            Passenger passenger = new Passenger(name, age);

            System.out.print("Choose Transport (1. Bus  2. Train): ");
            int choice = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter source: ");
            String source = sc.nextLine();

            System.out.print("Enter destination: ");
            String destination = sc.nextLine();

            Transport transport;

            if (choice == 1) {
                transport = new Bus(source, destination);
            } else if (choice == 2) {
                transport = new Train(source, destination);
            } else {
                throw new Exception("Invalid transport choice!");
            }

            TicketReservation reservation =
                    new TicketReservation(passenger, transport);

            Thread bookingThread = new Thread(reservation);
            bookingThread.start();

        } catch (Exception e) {
            System.out.println("System Error: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}
