import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.swing.*;

class Vehicle {
    String number;
    String type;
    LocalDateTime entryTime;
    int slotNumber;

    public Vehicle(String number, String type, LocalDateTime entryTime, int slotNumber) {
        this.number = number;
        this.type = type;
        this.entryTime = entryTime;
        this.slotNumber = slotNumber;
    }
}

class Slot {
    int number;
    boolean isOccupied;
    String vehicleType;

    public Slot(int number, String vehicleType) {
        this.number = number;
        this.vehicleType = vehicleType;
        this.isOccupied = false;
    }
}

class ParkingLotManager {
    ArrayList<Slot> slots = new ArrayList<>();
    HashMap<String, Vehicle> parkedVehicles = new HashMap<>();
    int totalRevenue = 0;

    public ParkingLotManager() {
        // Initialize 5 slots for 2-wheelers and 5 for 4-wheelers
        for (int i = 1; i <= 5; i++) slots.add(new Slot(i, "2-wheeler"));
        for (int i = 6; i <= 10; i++) slots.add(new Slot(i, "4-wheeler"));
    }

    public Slot getAvailableSlot(String type) {
        for (Slot s : slots) {
            if (!s.isOccupied && s.vehicleType.equals(type)) return s;
        }
        return null;
    }

    public String addVehicle(String number, String type) {
        Slot slot = getAvailableSlot(type);
        if (slot == null) return "No available slots for " + type;

        LocalDateTime entryTime = LocalDateTime.now();
        Vehicle v = new Vehicle(number, type, entryTime, slot.number);
        slot.isOccupied = true;
        parkedVehicles.put(number, v);

        return "Vehicle parked at slot " + slot.number + " at " + entryTime.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public String removeVehicle(String number) {
        Vehicle v = parkedVehicles.get(number);
        if (v == null) return "Vehicle not found";

        LocalDateTime exitTime = LocalDateTime.now();
        Duration duration = Duration.between(v.entryTime, exitTime);
        long hours = Math.max(1, duration.toHours());

        int fee = v.type.equals("2-wheeler") ? (int) (hours * 10) : (int) (hours * 20);
        totalRevenue += fee;

        for (Slot s : slots) {
            if (s.number == v.slotNumber) s.isOccupied = false;
        }

        parkedVehicles.remove(number);
        return "Fee: ₹" + fee + " | Time Parked: " + hours + " hr(s)";
    }

    public String getSlotStatus() {
        StringBuilder sb = new StringBuilder();
        for (Slot s : slots) {
            sb.append("Slot ").append(s.number).append(" [").append(s.vehicleType).append("] - ");
            sb.append(s.isOccupied ? "Occupied" : "Available").append("\n");
        }
        return sb.toString();
    }
}

public class ParkingSystemGUI {
    static ParkingLotManager manager = new ParkingLotManager();

    public static void main(String[] args) {
        JFrame frame = new JFrame("Parking Management System");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(4, 1));

        JButton entryBtn = new JButton("Vehicle Entry");
        JButton exitBtn = new JButton("Vehicle Exit");
        JButton statusBtn = new JButton("View Slot Status");
        JButton revenueBtn = new JButton("Total Revenue");

        frame.add(entryBtn);
        frame.add(exitBtn);
        frame.add(statusBtn);
        frame.add(revenueBtn);

        entryBtn.addActionListener(e -> {
            JTextField numberField = new JTextField();
            String[] types = {"2-wheeler", "4-wheeler"};
            JComboBox<String> typeBox = new JComboBox<>(types);
            Object[] message = {"Vehicle Number:", numberField, "Vehicle Type:", typeBox};

            int option = JOptionPane.showConfirmDialog(null, message, "Enter Vehicle", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                String result = manager.addVehicle(numberField.getText(), (String) typeBox.getSelectedItem());
                JOptionPane.showMessageDialog(null, result);
            }
        });

        exitBtn.addActionListener(e -> {
            String number = JOptionPane.showInputDialog("Enter Vehicle Number to Exit:");
            if (number != null) {
                String result = manager.removeVehicle(number);
                JOptionPane.showMessageDialog(null, result);
            }
        });

        statusBtn.addActionListener(e -> {
            String status = manager.getSlotStatus();
            JOptionPane.showMessageDialog(null, status);
        });

        revenueBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(null, "Total Revenue Collected: ₹" + manager.totalRevenue);
        });

        frame.setVisible(true);
    }
}











































