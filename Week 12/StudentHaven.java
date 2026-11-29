import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;


class BoardingHouse {

    // Rules this class enforces (its invariants):
    //  - landlord name and phone number are never blank
    //  - rent is always greater than zero
    //  - there is always at least 1 bedspace
    //  - total occupants is always between 0 and the number of bedspaces
    //  - text fields never contain commas (listings are saved in a comma-separated file)

    private int listingID; // never changes after creation, so it has no setter
    private String landlordName;
    private String phoneNumber;
    private double rentPrice;
    private double distanceFromCampus; // in km
    private int maxBedspace;
    private int totalOccupants;
    private String description;

    // Main constructor: a listing can only be created with valid data.
    public BoardingHouse(int listingID, String landlordName, String phoneNumber, double rentPrice,
                         double distanceFromCampus, int maxBedspace, int totalOccupants,
                         String description) {
        this.listingID = listingID;
        setLandlordName(landlordName);
        setPhoneNumber(phoneNumber);
        setRentPrice(rentPrice);
        this.distanceFromCampus = distanceFromCampus;

        if (maxBedspace < 1) {
            throw new IllegalArgumentException("Number of bedspaces must be greater than zero");
        }
        if (totalOccupants < 0 || totalOccupants > maxBedspace) {
            throw new IllegalArgumentException("Total occupants must be between 0 and max bedspaces");
        }
        this.maxBedspace = maxBedspace;
        this.totalOccupants = totalOccupants;
        rejectCommas(description, "Description");
        this.description = description;
    }

    // A new listing can start with nobody living there and no description yet.
    // this(...) reuses the main constructor, so the checks are only written once.
    public BoardingHouse(int listingID, String landlordName, String phoneNumber, double rentPrice,
                         double distanceFromCampus, int maxBedspace) {
        this(listingID, landlordName, phoneNumber, rentPrice, distanceFromCampus,
                maxBedspace, 0, "No description yet");
    }

    // ---------- Getters ----------
    public int getListingID() {
        return listingID;
    }

    public String getLandlordName() {
        return landlordName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public double getRentPrice() {
        return rentPrice;
    }

    public double getDistanceFromCampus() {
        return distanceFromCampus;
    }

    public int getMaxBedspace() {
        return maxBedspace;
    }

    public int getTotalOccupants() {
        return totalOccupants;
    }

    public String getDescription() {
        return description;
    }

    public int getAvailableSpace() {
        return maxBedspace - totalOccupants;
    }

    // ---------- Setters ----------
    // Only the fields that have a rule get a setter. The occupants and bedspaces
    // have no setter: occupants only change through addOccupant() and removeOccupant(),
    // so the rules above cannot be broken from outside the class.
    public void setLandlordName(String landlordName) {
        if (landlordName == null || landlordName.trim().isEmpty()) {
            throw new IllegalArgumentException("Landlord name cannot be blank");
        }
        rejectCommas(landlordName, "Landlord name");
        this.landlordName = landlordName;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be blank");
        }
        rejectCommas(phoneNumber, "Phone number");
        this.phoneNumber = phoneNumber;
    }

    public void setRentPrice(double rentPrice) {
        if (rentPrice <= 0) {
            throw new IllegalArgumentException("Rent price must be greater than zero");
        }
        this.rentPrice = rentPrice;
    }

    public boolean isAvailable() {
        return getAvailableSpace() > 0;
    }

    public boolean addOccupant() {
        if (isAvailable()) {
            totalOccupants = totalOccupants + 1;
            return true;
        }
        return false;
    }

    public boolean removeOccupant() {
        if (totalOccupants > 0) {
            totalOccupants = totalOccupants - 1;
            return true;
        }
        return false;
    }

    // ---------- File handling helpers (Week 12) ----------
    // One listing becomes one line: ID,LANDLORD,PHONE,RENT,DISTANCE,BEDSPACES,OCCUPANTS,DESCRIPTION
    public String toFileLine() {
        return listingID + "," + landlordName + "," + phoneNumber + "," + rentPrice + ","
                + distanceFromCampus + "," + maxBedspace + "," + totalOccupants + "," + description;
    }

    // Rebuilds a listing from one line of the file. Throws IllegalArgumentException
    // (NumberFormatException is a kind of IllegalArgumentException) if the record is invalid;
    // the constructor re-checks every rule, so a bad record can never become a listing.
    public static BoardingHouse fromFileLine(String line) {
        String[] p = line.split(",", -1);
        if (p.length != 8) {
            throw new IllegalArgumentException("each record needs 8 fields but this one has " + p.length);
        }
        return new BoardingHouse(Integer.parseInt(p[0]), p[1], p[2], parseNumber(p[3]),
                parseNumber(p[4]), Integer.parseInt(p[5]), Integer.parseInt(p[6]), p[7]);
    }

    // Integer.parseInt has a double twin, but Double.parseDouble also accepts "NaN" and "Infinity".
    // This version rejects those too, so only real numbers get through.
    public static double parseNumber(String text) {
        double value = Double.parseDouble(text.trim());
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new NumberFormatException("Not a number: " + text);
        }
        return value;
    }

    private static void rejectCommas(String value, String fieldName) {
        if (value != null && value.contains(",")) {
            throw new IllegalArgumentException(fieldName + " cannot contain a comma");
        }
    }

    // Displays this listing's details.
    public void display() {
        System.out.println("---------------------------------------------------------------------------------------");
        System.out.println("Listing ID: " + listingID);
        System.out.println("Landlord name: " + landlordName);
        System.out.println("Phone number: " + phoneNumber);
        System.out.println("Rent: " + String.format("%.2f", rentPrice));
        System.out.println("Distance: " + distanceFromCampus + " km");
        System.out.println("Max bedspaces: " + maxBedspace);
        System.out.println("Total Occupants: " + totalOccupants);
        System.out.println("Available space: " + getAvailableSpace());

        if (isAvailable()) {
            System.out.println("Status: Available");
        } else {
            System.out.println("Status: Full");
        }
        System.out.println("description: \n " + description);
    }
}

class User {

    private String name;

    public User(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public boolean checkPassword(String attempt) {
        return false;
    }

    public void displayMenu() {
        System.out.println("\n--- Off-Campus Student Housing Directory ---");
        System.out.println("1. Display all listings");
        System.out.println("2. Rent and distance statistics");
        System.out.println("3. Search by landlord name");
        System.out.println("4. Login as admin");
        System.out.println("5. Load listings from file");
        System.out.println("6. Exit");
    }
}

class Admin extends User {

    private String password;

    public Admin(String name, String password) {
        super(name);
        this.password = password;
    }

    @Override
    public boolean checkPassword(String attempt) {
        return password.equals(attempt);
    }

    @Override
    public void displayMenu() {
        System.out.println("\n--- Admin Menu ---");
        System.out.println("1. Add a new listing");
        System.out.println("2. Remove a listing");
        System.out.println("3. Edit a listing");
        System.out.println("4. Add occupant");
        System.out.println("5. Remove occupant");
        System.out.println("6. Save listings to file");
        System.out.println("7. Logout");
    }
}

public class StudentHaven {

    // Both the terminal and the GUI version use this file.
    public static final String FILE_NAME = "listings.txt";

    private static final String COMMA_MESSAGE =
            "Commas are not allowed (listings are saved in a comma-separated file). Please enter again: ";

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        User student = new User("Student");
        User admin = new Admin("Admin", "admin123");

        
        int maxListings = 50;
        BoardingHouse[] houses = new BoardingHouse[maxListings];
        int listingCount = 0; 
        int nextListingID = 1; 

        int choice;

        do {
            student.displayMenu();
            choice = readMenuChoice(input);

            switch (choice) {
                case 1:
                    if (listingCount == 0) {
                        System.out.println("No listing has been added yet.");
                    } else {
                        
                        for (int i = 0; i < listingCount; i++) {
                            houses[i].display();
                        }
                        System.out.println("---------------------------------------------------------------------------------------");
                    }
                    break;

                case 2:
                    if (listingCount == 0) {
                        System.out.println("No listing has been added yet.");
                    } else {
                        double totalRent = 0;
                        double totalDistance = 0;
                        double minRent = houses[0].getRentPrice();
                        double maxRent = houses[0].getRentPrice();
                        double closest = houses[0].getDistanceFromCampus();

                        
                        for (int i = 0; i < listingCount; i++) {
                            double rent = houses[i].getRentPrice();
                            double distance = houses[i].getDistanceFromCampus();

                            totalRent = totalRent + rent;
                            totalDistance = totalDistance + distance;

                            if (rent < minRent) {
                                minRent = rent;
                            }
                            if (rent > maxRent) {
                                maxRent = rent;
                            }
                            if (distance < closest) {
                                closest = distance;
                            }
                        }

                        System.out.println("---------------------------------------------------------------------------------------");
                        System.out.println("Number of listings: " + listingCount);
                        System.out.println("Total rent: " + String.format("%.2f", totalRent));
                        System.out.println("Average rent: " + String.format("%.2f", totalRent / listingCount));
                        System.out.println("Cheapest rent: " + String.format("%.2f", minRent));
                        System.out.println("Most expensive rent: " + String.format("%.2f", maxRent));
                        System.out.println("Average distance: " + (totalDistance / listingCount) + " km");
                        System.out.println("Closest listing: " + closest + " km");
                        System.out.println("---------------------------------------------------------------------------------------");
                    }
                    break;

                case 3:
                    if (listingCount == 0) {
                        System.out.println("No listing has been added yet.");
                    } else {
                        System.out.println("Enter the landlord's name: ");
                        String name = input.nextLine();

                        int index = linearSearch(houses, listingCount, name);

                        if (index == -1) {
                            System.out.println("No listing found for that landlord.");
                        } else {
                            BoardingHouse found = houses[index];
                            System.out.println("Found: Listing ID " + found.getListingID() + ", Phone: " + found.getPhoneNumber()
                                    + ", Rent: " + String.format("%.2f", found.getRentPrice())
                                    + ", Available space: " + found.getAvailableSpace());
                        }
                    }
                    break;

                case 4:
                    System.out.println("Enter the admin password: ");
                    String password = input.nextLine();

                    if (admin.checkPassword(password)) {
                        System.out.println("Logged in as " + admin.getName() + ".");
                        int[] result = adminMenu(input, admin, houses, listingCount, maxListings, nextListingID);
                        listingCount = result[0];
                        nextListingID = result[1];
                        System.out.println("Logged out of admin mode.");
                    } else {
                        System.out.println("Incorrect password.");
                    }
                    break;

                case 5:
                    int loadedCount = loadListings(houses);
                    if (loadedCount != -1) {
                        listingCount = loadedCount;
                        nextListingID = findNextListingID(houses, listingCount);
                    }
                    break;

                case 6:
                    System.out.println("Goodbye.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 6);

        input.close();
    }


    public static int[] adminMenu(Scanner input, User admin, BoardingHouse[] houses, int listingCount,
                                  int maxListings, int nextListingID) {

        int choice;

        do {
            admin.displayMenu();
            choice = readMenuChoice(input);

            switch (choice) {
                case 1: 
                    if (listingCount == maxListings) {
                        System.out.println("The directory is full.");
                    } else {
                        BoardingHouse bh = readListing(input, nextListingID);
                        nextListingID = nextListingID + 1;

                        houses[listingCount] = bh;
                        listingCount = listingCount + 1;
                        System.out.println("Listing added. Listing ID: " + bh.getListingID());
                    }
                    break;

                case 2: 
                    if (listingCount == 0) {
                        System.out.println("No listing has been added yet.");
                    } else {
                        int i = readValidListingID(input, houses, listingCount, "Enter the listing ID to remove: ");

                        houses[i].display();

                        System.out.println("Are you sure you want to remove this listing? (y/n): ");
                        String confirm = input.nextLine();

                        if (confirm.equalsIgnoreCase("y")) {
                           
                            for (int j = i; j < listingCount - 1; j++) {
                                houses[j] = houses[j + 1];
                            }

                            houses[listingCount - 1] = null; 
                            listingCount = listingCount - 1;
                            System.out.println("Listing removed.");
                        } else {
                            System.out.println("Removal cancelled.");
                        }
                    }
                    break;

                case 3: 
                    if (listingCount == 0) {
                        System.out.println("No listing has been added yet.");
                    } else {
                        int i = readValidListingID(input, houses, listingCount, "Enter the listing ID to edit: ");

                        houses[i] = readListing(input, houses[i].getListingID());

                        System.out.println("Listing updated.");
                    }
                    break;

                case 4:
                    if (listingCount == 0) {
                        System.out.println("No listing has been added yet.");
                    } else {
                        int i = readValidListingID(input, houses, listingCount, "Enter the listing ID: ");

                        if (houses[i].addOccupant()) {
                            System.out.println("Occupant added.");
                        } else {
                            System.out.println("No available space.");
                        }
                    }
                    break;

                case 5: 
                    if (listingCount == 0) {
                        System.out.println("No listing has been added yet.");
                    } else {
                        int i = readValidListingID(input, houses, listingCount, "Enter the listing ID: ");

                        if (houses[i].removeOccupant()) {
                            System.out.println("Occupant removed.");
                        } else {
                            System.out.println("There are no occupants to remove.");
                        }
                    }
                    break;

                case 6:
                    saveListings(houses, listingCount);
                    break;

                case 7:
                    System.out.println("Returning to the student menu.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 7);

        return new int[] { listingCount, nextListingID };
    }

   
    // Asks for every detail, then builds the listing through the constructor.
    // The loops here re-ask until the input is acceptable; the constructor
    // still checks the same rules, so a BoardingHouse can never hold invalid data.
    public static BoardingHouse readListing(Scanner input, int listingID) {

        String landlordName = readNonBlankLine(input,
                "what's the Landlords name: ",
                "Landlord name cannot be blank. Please enter again: ");

        String phoneNumber = readNonBlankLine(input,
                "what's the Landlords phone number: ",
                "Phone number cannot be blank. Please enter again: ");

        double rent = readDouble(input, "what's the monthly rent of the boarding house: ");
        while (rent <= 0) {
            rent = readDouble(input, "Rent price must be greater than zero. Please enter again: ");
        }

        double distance = readDouble(input, "How far is the Property from CBU campus (in km): ");

        int bedspaces = readIntInRange(input,
                "How many bedspaces in the bh: ",
                "Number of bedspaces must be greater than zero. Please enter again: ",
                1, Integer.MAX_VALUE);

        int occupants = readIntInRange(input,
                "How many people are currently living in the boarding house: ",
                "Total occupants must be between 0 and max bedspaces (" + bedspaces + "). Please enter again: ",
                0, bedspaces);

        String description = readNoCommaLine(input,
                "give a brief description of the boarding house amenities:  \n");

        return new BoardingHouse(listingID, landlordName, phoneNumber, rent,
                distance, bedspaces, occupants, description);
    }

    // Reads a whole line and converts it. parseInt throws NumberFormatException on bad text,
    // so we catch it and ask again instead of letting the program stop.
    public static int readInt(Scanner input, String prompt) {
        System.out.println(prompt);
        while (true) {
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("That's not a whole number. Please enter again: ");
            }
        }
    }

    public static double readDouble(Scanner input, String prompt) {
        System.out.println(prompt);
        while (true) {
            try {
                return BoardingHouse.parseNumber(input.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("That's not a number. Please enter again: ");
            }
        }
    }

 
    public static int readIntInRange(Scanner input, String prompt, String errorMessage, int min, int max) {
        int value = readInt(input, prompt);
        while (value < min || value > max) {
            value = readInt(input, errorMessage);
        }
        return value;
    }


    public static String readNonBlankLine(Scanner input, String prompt, String errorMessage) {
        System.out.println(prompt);
        String value = input.nextLine();
        while (value.trim().isEmpty() || value.contains(",")) {
            if (value.contains(",")) {
                System.out.println(COMMA_MESSAGE);
            } else {
                System.out.println(errorMessage);
            }
            value = input.nextLine();
        }
        return value;
    }

    public static String readNoCommaLine(Scanner input, String prompt) {
        System.out.println(prompt);
        String value = input.nextLine();
        while (value.contains(",")) {
            System.out.println(COMMA_MESSAGE);
            value = input.nextLine();
        }
        return value;
    }


    public static int readMenuChoice(Scanner input) {
        while (true) {
            System.out.print("Enter your choice: ");
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("That's not a whole number.");
            }
        }
    }

  
    public static int findIndexByListingID(BoardingHouse[] houses, int count, int id) {
        for (int i = 0; i < count; i++) {
            if (houses[i].getListingID() == id) {
                return i;
            }
        }
        return -1;
    }

   
    public static int readValidListingID(Scanner input, BoardingHouse[] houses, int listingCount, String prompt) {
        int id = readInt(input, prompt);
        int index = findIndexByListingID(houses, listingCount, id);
        while (index == -1) {
            id = readInt(input, "No listing with that ID. Please enter again: ");
            index = findIndexByListingID(houses, listingCount, id);
        }
        return index;
    }

    public static int linearSearch(BoardingHouse[] houses, int count, String target) {
        for (int i = 0; i < count; i++) {
            if (houses[i].getLandlordName().equalsIgnoreCase(target)) {
                return i;
            }
        }
        return -1;
    }


    // ---------- File handling (Week 12) ----------

    // Overwrites the file with the current listings, one per line.
    public static void saveListings(BoardingHouse[] houses, int count) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (int i = 0; i < count; i++) {
                out.println(houses[i].toFileLine());
            }
            if (out.checkError()) {
                throw new IOException("Write failed");
            }
            System.out.println("Saved " + count + " listing(s) to " + FILE_NAME + ".");
        } catch (IOException e) {
            System.out.println("Unable to save records.");
        }
    }

    // Reads into a temporary list first and replaces the current listings only if
    // every record is valid. Returns the new listing count, or -1 if nothing was loaded.
    public static int loadListings(BoardingHouse[] houses) {
        ArrayList<BoardingHouse> loaded = new ArrayList<>();

        try (Scanner in = new Scanner(new File(FILE_NAME))) {
            while (in.hasNextLine()) {
                loaded.add(BoardingHouse.fromFileLine(in.nextLine()));
            }
            if (loaded.size() > houses.length) {
                throw new IllegalArgumentException("the file has more than " + houses.length + " listings");
            }
        } catch (FileNotFoundException e) {
            System.out.println("Missing file: " + FILE_NAME + " was not found. Nothing was loaded.");
            return -1;
        } catch (NumberFormatException e) {
            System.out.println("Invalid record: a number was expected. Nothing was loaded.");
            return -1;
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid record: " + e.getMessage() + ". Nothing was loaded.");
            return -1;
        }

        for (int i = 0; i < houses.length; i++) {
            houses[i] = null;
        }
        for (int i = 0; i < loaded.size(); i++) {
            houses[i] = loaded.get(i);
        }
        System.out.println("Loaded " + loaded.size() + " listing(s) from " + FILE_NAME + ".");
        return loaded.size();
    }

    // After loading, new listings must continue after the highest ID in the file.
    public static int findNextListingID(BoardingHouse[] houses, int count) {
        int highest = 0;
        for (int i = 0; i < count; i++) {
            if (houses[i].getListingID() > highest) {
                highest = houses[i].getListingID();
            }
        }
        return highest + 1;
    }
}
