package project;

import java.util.*;

public class SimpleWaterScheduler {

    static class Household {
        int id, priority;   // 1 = High, 2 = Medium, 3 = Low
        String name;

        Household(int id, String name, int priority) {
            this.id = id;
            this.name = name;
            this.priority = priority;
        }
    }

    static class Request {
        int id, householdId, quantity, priority;
        String status = "PENDING";

        Request(int id, int householdId, int quantity, int priority) {
            this.id = id;
            this.householdId = householdId;
            this.quantity = quantity;
            this.priority = priority;
        }
    }

    static Map<Integer, Household> households = new HashMap<>();
    static List<Request> requests = new ArrayList<>();
    static int availableWater = 0;   // water left in the slot
    static int dailyLimit = 0;       // zone daily limit
    static int allocatedToday = 0;   // water already approved
    static Scanner sc = new Scanner(System.in);

    static int readInt(String message) {
        System.out.print(message);
        return Integer.parseInt(sc.nextLine().trim());
    }

    static void addHousehold() {
        int id = readInt("Household ID: ");
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        int priority = readInt("Priority (1=High, 2=Medium, 3=Low): ");
        if (priority < 1 || priority > 3) {
            System.out.println("Priority must be 1, 2 or 3.");
            return;
        }
        households.put(id, new Household(id, name, priority));
        System.out.println("Household saved.");
    }

    static void setWater() {
        availableWater = readInt("Available water in slot (litres): ");
        dailyLimit = readInt("Zone daily limit (litres): ");
        allocatedToday = 0;
        System.out.println("Water details saved.");
    }

    static void addRequest() {
        int hid = readInt("Household ID: ");
        if (!households.containsKey(hid)) {
            System.out.println("Household not found.");
            return;
        }
        int qty = readInt("Requested water (litres): ");
        int priority = households.get(hid).priority;
        requests.add(new Request(requests.size() + 1, hid, qty, priority));
        System.out.println("Request saved. ID = " + requests.size());
    }

    static void processRequests() {
        // Comparator: sort by priority, then by request order
        List<Request> pending = new ArrayList<>();
        for (Request r : requests) {
            if (r.status.equals("PENDING")) pending.add(r);
        }
        pending.sort(Comparator.comparingInt((Request r) -> r.priority)
                               .thenComparingInt(r -> r.id));

        // Queue: process from the front (FIFO)
        Queue<Request> queue = new LinkedList<>(pending);

        while (!queue.isEmpty()) {
            Request r = queue.poll();
            if (r.quantity <= 0) {
                r.status = "REJECTED";
                System.out.println("Request " + r.id + " REJECTED (invalid quantity)");
            } else if (r.quantity > availableWater) {
                r.status = "REJECTED";
                System.out.println("Request " + r.id + " REJECTED (not enough water)");
            } else if (allocatedToday + r.quantity > dailyLimit) {
                r.status = "REJECTED";
                System.out.println("Request " + r.id + " REJECTED (daily limit exceeded)");
            } else {
                availableWater -= r.quantity;
                allocatedToday += r.quantity;
                r.status = "APPROVED";
                System.out.println("Request " + r.id + " APPROVED");
            }
        }
    }

    static void report() {
        System.out.println("\n--- Requests ---");
        for (Request r : requests) {
            System.out.println("Request " + r.id + " | " + households.get(r.householdId).name
                    + " | " + r.quantity + " L | " + r.status);
        }
        System.out.println("Water left: " + availableWater + " L");
        System.out.println("Allocated today: " + allocatedToday + " L");
    }

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n1.Add household  2.Set water  3.Submit request");
            System.out.println("4.Process requests  5.Report  0.Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": addHousehold(); break;
                    case "2": setWater(); break;
                    case "3": addRequest(); break;
                    case "4": processRequests(); break;
                    case "5": report(); break;
                    case "0": System.out.println("Goodbye!"); return;
                    default: System.out.println("Invalid option.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}