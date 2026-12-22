
import java.util.*;
import java.io.*;
public class Main {
    static class Review {
        String airline, date, review, travellerType, seatType, recommended;
        int rating;
    }
    static ArrayList<Review> reviews = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    // Load reviews from CSV 
static void loadReviews() {
    try {
        BufferedReader br = new BufferedReader(
            new FileReader("data/Airline_test.csv.csv"));
        String line;
        while ((line = br.readLine()) != null) {

            String[] d = line.split(",", 7);
            if (d.length != 7)
                continue;
            // Skip column headings
            if (d[0].equalsIgnoreCase("airline") ||
                d[2].equalsIgnoreCase("rating"))
                continue;
            try {
                Review r = new Review();
                r.airline = d[0].trim();
                r.date = d[1].trim();
                r.rating = Integer.parseInt(d[2].trim());
                r.review = d[3].trim();
                r.travellerType = d[4].trim();
                r.seatType = d[5].trim();
                r.recommended = d[6].trim();
                reviews.add(r);
            } catch (NumberFormatException e) {
                System.out.println("Skipping invalid rating: " + d[2]);
            }
        }
        br.close();
    } catch (Exception e) {
        System.out.println("Error loading CSV: " + e.getMessage());
    }
}
    // 1. Service Insights
    static void serviceInsights() {
        int total = reviews.size(), sum = 0, positive = 0, negative = 0;
        for (Review r : reviews) {
            sum += r.rating;
            if (r.rating >= 4) positive++;
            if (r.rating <= 2) negative++;
        }
        if (total == 0) return;
        System.out.println("\n--- SERVICE INSIGHTS ---");
        System.out.println("Total Reviews: " + total);
        System.out.printf("Average Rating: %.2f/5%n", (double) sum / total);
        System.out.println("Positive Reviews: " + positive);
        System.out.println("Negative Reviews: " + negative);
    }
    // Identify complaint category
    static String category(String review) {
        String s = review.toLowerCase();
        if (s.contains("delay") || s.contains("late"))
            return "Delay";
        if (s.contains("staff") || s.contains("crew"))
            return "Staff";
        if (s.contains("food") || s.contains("meal"))
            return "Food";
        if (s.contains("baggage") || s.contains("luggage"))
            return "Baggage";
        if (s.contains("seat") || s.contains("legroom"))
            return "Seating";
        if (s.contains("clean") || s.contains("dirty"))
            return "Cleanliness";

        return "Other";
    }
    // 2. Related Complaints
    static void relatedComplaints() {
        HashMap<String, ArrayList<Review>> groups = new HashMap<>();

        for (Review r : reviews) {
            if (r.rating <= 2) {
                String type = category(r.review);

                groups.putIfAbsent(type, new ArrayList<>());
                groups.get(type).add(r);
            }
        }
        System.out.println("\n--- RELATED COMPLAINTS ---");

        if (groups.isEmpty()) {
            System.out.println("No complaints found.");
            return;
        }
        for (String type : groups.keySet()) {
            System.out.println("\n" + type + " (" + groups.get(type).size() + ")");

            for (Review r : groups.get(type)) {
                System.out.println("- " + r.review);
            }
        }
    }
    // 3. Airline Responses
    static void airlineResponses() {
        System.out.println("\n--- AIRLINE RESPONSES ---");
        for (Review r : reviews) {
            if (r.rating <= 2) {
                String type = category(r.review);
                System.out.println("\nComplaint: " + r.review);
                System.out.println("Airline: " + r.airline);
                switch (type) {
                    case "Delay":
                        System.out.println("Suggested Response: We apologize for the delay and inconvenience caused.");
                        break;
                    case "Staff":
                        System.out.println("Suggested Response: We regret your experience and will review our staff service.");
                        break;
                    case "Food":
                        System.out.println("Suggested Response: We apologize and will work to improve our food quality.");
                        break;
                    case "Baggage":
                        System.out.println("Suggested Response: We apologize for the baggage-related inconvenience.");
                        break;
                    default:
                        System.out.println("Suggested Response: We apologize for your experience and will look into this issue.");
                }
            }
        }
    }
    // 4. Service Quality
    static void serviceQuality() {
        HashMap<String, Integer> totals = new HashMap<>();
        HashMap<String, Integer> counts = new HashMap<>();
        for (Review r : reviews) {
            totals.put(r.airline, totals.getOrDefault(r.airline, 0) + r.rating);
            counts.put(r.airline, counts.getOrDefault(r.airline, 0) + 1);
        }
        System.out.println("\n--- SERVICE QUALITY ---");
        for (String airline : totals.keySet()) {
            double avg = (double) totals.get(airline) / counts.get(airline);

            System.out.printf("%s : %.2f/5 (%d reviews)%n",
                airline, avg, counts.get(airline));
        }
    }
    // Main menu
    static void menu() {
        while (true) {
            System.out.println("\n========== AIRLINE REVIEW SYSTEM ==========");
            System.out.println("1. Service Insights");
            System.out.println("2. Related Complaints");
            System.out.println("3. Airline Responses");
            System.out.println("4. Service Quality");
            System.out.println("0. Exit");
            System.out.print("\nEnter your choice: ");
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Enter a valid number.");
                continue;
            }
            switch (choice) {
                case 1: serviceInsights(); break;
                case 2: relatedComplaints(); break;
                case 3: airlineResponses(); break;
                case 4: serviceQuality(); break;
                case 0:
                    System.out.println("Thank you for using AeroLens!");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
    public static void main(String[] args) {
        loadReviews();
        if (!reviews.isEmpty())
            menu();
    }
}