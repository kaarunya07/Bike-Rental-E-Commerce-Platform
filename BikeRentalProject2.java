import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

// ===============================
//      INTERFACE (Rentable)
// ===============================
interface Rentable {
    double calculateCost(int hours);
}

// ===============================
//      BASE CLASS (Bike)
// ===============================
class Bike implements Rentable {
    int bikeId;
    String model;
    double pricePerHour;
    boolean isAvailable;

    Bike(int bikeId, String model, double pricePerHour) {
        this.bikeId = bikeId;
        this.model = model;
        this.pricePerHour = pricePerHour;
        this.isAvailable = true;
    }

    @Override
    public double calculateCost(int hours) {
        return hours * pricePerHour;
    }

    public String getType() {
        return "Standard";
    }
}

// ===============================
//   CHILD CLASS #1 (ElectricBike)
// ===============================
class ElectricBike extends Bike {
    ElectricBike(int id, String model, double price) {
        super(id, model, price);
    }

    @Override
    public double calculateCost(int hours) {
        return hours * pricePerHour * 1.20;   // 20% battery fee
    }

    @Override
    public String getType() {
        return "Electric";
    }
}

// ===============================
//   CHILD CLASS #2 (MountainBike)
// ===============================
class MountainBike extends Bike {
    MountainBike(int id, String model, double price) {
        super(id, model, price);
    }

    @Override
    public double calculateCost(int hours) {
        return hours * pricePerHour * 1.10;   // 10% terrain fee
    }

    @Override
    public String getType() {
        return "Mountain";
    }
}

// ===============================
//            BOOKING CLASS
// ===============================
class Booking {
    int bookingId;
    String userName;
    Bike bike;
    int hours;
    double totalCost;

    Booking(int bookingId, String userName, Bike bike, int hours) {
        this.bookingId = bookingId;
        this.userName = userName;
        this.bike = bike;
        this.hours = hours;
        this.totalCost = bike.calculateCost(hours);
    }
}

// ===============================
//          MAIN UI SYSTEM
// ===============================
public class BikeRentalProject2 extends JFrame {

    ArrayList<Bike> bikes = new ArrayList<>();
    ArrayList<Booking> bookings = new ArrayList<>();

    int bikeCounter = 1, bookingCounter = 1;

    DefaultTableModel bikeTableModel;
    DefaultTableModel bookingTableModel;

    public BikeRentalProject2() {

        startLoggerThread(); // Multithreading requirement

        setTitle("Bike Rental System - Java Swing");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("BIKE RENTAL SYSTEM", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        add(title, BorderLayout.NORTH);

        // BUTTON PANEL
        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new GridLayout(1, 5, 10, 10));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addBikeBtn = styledButton("Add Bike");
        JButton viewBikeBtn = styledButton("View Bikes");
        JButton bookBikeBtn = styledButton("Book Bike");
        JButton viewBookingBtn = styledButton("View Bookings");
        JButton cancelBookingBtn = styledButton("Cancel Booking");

        btnPanel.add(addBikeBtn);
        btnPanel.add(viewBikeBtn);
        btnPanel.add(bookBikeBtn);
        btnPanel.add(viewBookingBtn);
        btnPanel.add(cancelBookingBtn);

        add(btnPanel, BorderLayout.SOUTH);

        // TABLE MODELS
        bikeTableModel = new DefaultTableModel(new String[]{"ID", "Model", "Price/hr", "Available", "Type"}, 0);
        bookingTableModel = new DefaultTableModel(new String[]{"ID", "User", "Bike", "Hours", "Total"}, 0);

        JTable table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // ============= ADD BIKE =============
        addBikeBtn.addActionListener(e -> {
            try {
                String model = JOptionPane.showInputDialog(this, "Enter Bike Model:");
                if (model == null || model.isEmpty()) return;

                String priceStr = JOptionPane.showInputDialog(this, "Enter Price per Hour:");
                double price = Double.parseDouble(priceStr);

                String type = JOptionPane.showInputDialog(this, "Enter Type (standard/electric/mountain):");

                Bike b;
                switch (type.toLowerCase()) {
                    case "electric": b = new ElectricBike(bikeCounter++, model, price); break;
                    case "mountain": b = new MountainBike(bikeCounter++, model, price); break;
                    default:         b = new Bike(bikeCounter++, model, price);
                }

                bikes.add(b);
                JOptionPane.showMessageDialog(this, "Bike Added!");
            }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Input!");
            }
        });

        // ============= VIEW BIKES =============
        viewBikeBtn.addActionListener(e -> {
            bikeTableModel.setRowCount(0);

            for (Bike b : bikes) {
                bikeTableModel.addRow(new Object[]{
                        b.bikeId, b.model, b.pricePerHour,
                        (b.isAvailable ? "YES" : "NO"),
                        b.getType()
                });
            }

            table.setModel(bikeTableModel);
        });

        // ============= BOOK BIKE =============
        bookBikeBtn.addActionListener(e -> {
            try {
                if (bikes.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No Bikes Added!");
                    return;
                }

                int id = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Bike ID:"));

                for (Bike b : bikes) {
                    if (b.bikeId == id && b.isAvailable) {
                        String user = JOptionPane.showInputDialog(this, "Enter User Name:");
                        int hrs = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Hours:"));

                        Booking bk = new Booking(bookingCounter++, user, b, hrs);
                        bookings.add(bk);
                        b.isAvailable = false;

                        JOptionPane.showMessageDialog(this,
                                "Booking Done!\nTotal = ₹" + bk.totalCost);
                        return;
                    }
                }

                JOptionPane.showMessageDialog(this, "Bike Not Found or Not Available!");
            }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Input!");
            }
        });

        // ============= VIEW BOOKINGS =============
        viewBookingBtn.addActionListener(e -> {
            bookingTableModel.setRowCount(0);

            for (Booking bk : bookings) {
                bookingTableModel.addRow(new Object[]{
                        bk.bookingId,
                        bk.userName,
                        bk.bike.model,
                        bk.hours,
                        bk.totalCost
                });
            }

            table.setModel(bookingTableModel);
        });

        // ============= CANCEL BOOKING =============
        cancelBookingBtn.addActionListener(e -> {
            try {
                if (bookings.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No Bookings Found!");
                    return;
                }

                int id = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Booking ID:"));

                for (Booking bk : bookings) {
                    if (bk.bookingId == id) {
                        bk.bike.isAvailable = true;
                        bookings.remove(bk);

                        JOptionPane.showMessageDialog(this, "Booking Cancelled!");
                        return;
                    }
                }

                JOptionPane.showMessageDialog(this, "Booking ID Not Found!");
            }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Input!");
            }
        });

        setVisible(true);
    }

    // ============================
    //      STYLED BUTTON
    // ============================
    JButton styledButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(70,130,180));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(10,15,10,15));
        return btn;
    }

    // ============================
    //  MULTITHREADING LOGGER
    // ============================
    void startLoggerThread() {
        Thread logger = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(5000);
                    System.out.println("[LOG] System Running Smoothly...");
                } catch (InterruptedException ignored) {}
            }
        });

        logger.setDaemon(true);
        logger.start();
    }

    public static void main(String[] args) {
        new BikeRentalProject2();
    }
}
