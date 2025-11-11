import java.io.*;
import java.util.*;

class Customer {
    private int customerID;
    private String firstName;
    private String lastName;
    private double totalBill;

    public Customer(int customerID, String firstName, String lastName) {
        this.customerID = customerID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.totalBill = 0.0;
    }

    public void addToBill(double amount) {
        totalBill += amount;
    }

    public String getInfo() {
        return customerID + " " + firstName + " " + lastName + " " + String.format("%.2f", totalBill);
    }
}

class Product {
    private int productID;
    private String productName;
    private int totalItemsSold;

    public Product(int productID, String productName) {
        this.productID = productID;
        this.productName = productName;
        this.totalItemsSold = 0;
    }

    public void addItemsSold(int count) {
        totalItemsSold += count;
    }

    public String getInfo() {
        return productID + " " + productName + " " + totalItemsSold;
    }
}

public class Group19ShakirAbdullahiFerej {
    public static void main(String[] args) {
        Map<Integer, Customer> customers = new HashMap<>();
        Map<Integer, Product> products = new HashMap<>();

        Scanner sc = new Scanner(System.in);
        System.out.print("Enter number of sales records to add: ");
        int n = 0;

        try {
            n = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println("Invalid input. Exiting.");
            sc.close();
            return;
        }

        // Append new records to Sales.txt (create if not existing)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("Sales.txt", true))) {
            for (int i = 0; i < n; i++) {
                System.out.println("Enter record " + (i + 1)
                        + " (CustomerID FirstName LastName ProductID ProductName SingleItemPrice ItemsPurchased):");
                String line = sc.nextLine();
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error writing to Sales.txt");
        }

        sc.close();

        // Read and process all records
        readSalesFile("Sales.txt", customers, products);

        // Write results to output files
        writeCustomersToFile("CustomerBills.txt", customers);
        writeProductsToFile("ProductSales.txt", products);
    }

    private static void readSalesFile(String fileName, Map<Integer, Customer> customers,
            Map<Integer, Product> products) {
        BufferedReader reader = null;
        try {
            File file = new File(fileName);
            if (!file.exists()) {
                return; // nothing to read if file doesn't exist yet
            }

            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                processLine(line, customers, products);
            }
        } catch (IOException e) {
            // ignore
        } finally {
            try {
                if (reader != null)
                    reader.close();
            } catch (IOException e) {
                // ignore
            }
        }
    }

    private static void processLine(String line, Map<Integer, Customer> customers, Map<Integer, Product> products) {
        try {
            String[] parts = line.trim().split("\\s+");
            if (parts.length != 7)
                return;

            int customerID = Integer.parseInt(parts[0]);
            String firstName = parts[1];
            String lastName = parts[2];
            int productID = Integer.parseInt(parts[3]);
            String productName = parts[4];
            double singleItemPrice = Double.parseDouble(parts[5]);
            int itemsPurchased = Integer.parseInt(parts[6]);

            Product product = products.get(productID);
            if (product == null) {
                product = new Product(productID, productName);
                products.put(productID, product);
            }
            product.addItemsSold(itemsPurchased);

            Customer customer = customers.get(customerID);
            if (customer == null) {
                customer = new Customer(customerID, firstName, lastName);
                customers.put(customerID, customer);
            }

            double totalAmount = singleItemPrice * itemsPurchased;
            customer.addToBill(totalAmount);

        } catch (Exception e) {
            // ignore invalid lines
        }
    }

    private static void writeCustomersToFile(String fileName, Map<Integer, Customer> customers) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Customer c : customers.values()) {
                writer.write(c.getInfo());
                writer.newLine();
            }
        } catch (IOException e) {
            // ignore
        }
    }

    private static void writeProductsToFile(String fileName, Map<Integer, Product> products) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Product p : products.values()) {
                writer.write(p.getInfo());
                writer.newLine();
            }
        } catch (IOException e) {
            // ignore
        }
    }
}