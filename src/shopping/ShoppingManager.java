package shopping;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Keeps all the purchases in an ArrayList. The list is saved to a file using
 * serialization, and can also be exported as a readable text report.
 */
public class ShoppingManager {

    private ArrayList<PurchaseRecord> purchases = new ArrayList<>();
    private final String fileName;

    public ShoppingManager(String fileName) {
        this.fileName = fileName;
        loadFromFile();
    }

    // Add a purchase and save straight away
    public void addPurchase(PurchaseRecord purchase) {
        purchases.add(purchase);
        saveToFile();
    }

    // All purchases, used to fill the tables
    public ArrayList<PurchaseRecord> getAllPurchases() {
        return new ArrayList<>(purchases);
    }

    // Purchases whose name contains the search text (not case sensitive)
    public ArrayList<PurchaseRecord> searchByName(String text) {
        ArrayList<PurchaseRecord> results = new ArrayList<>();
        for (PurchaseRecord p : purchases) {
            if (p.getProductName().toLowerCase().contains(text.trim().toLowerCase())) {
                results.add(p);
            }
        }
        return results;
    }

    // Delete the first purchase with this exact name
    public boolean deletePurchase(String name) {
        for (int i = 0; i < purchases.size(); i++) {
            if (purchases.get(i).getProductName().equalsIgnoreCase(name.trim())) {
                purchases.remove(i);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    // Delete by position, used when a row is picked in a table
    public boolean deletePurchase(int index) {
        if (index < 0 || index >= purchases.size()) {
            return false;
        }
        purchases.remove(index);
        saveToFile();
        return true;
    }

    // Serialization: writes the whole ArrayList of purchase objects to the file
    public void saveToFile() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName))) {
            out.writeObject(purchases);
        } catch (IOException e) {
            System.out.println("Could not save purchases: " + e.getMessage());
        }
    }

    // Deserialization: reads the ArrayList of purchase objects back when the app starts
    @SuppressWarnings("unchecked")
    public void loadFromFile() {
        File file = new File(fileName);
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            purchases = (ArrayList<PurchaseRecord>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Could not read purchases: " + e.getMessage());
            purchases = new ArrayList<>();
        }
    }

    // Text file I/O: writes a readable report of every purchase to a .txt file
    public String exportToTextFile(String reportName) {
        try (PrintWriter out = new PrintWriter(new FileWriter(reportName, java.nio.charset.StandardCharsets.UTF_8))) {
            out.println("EcoCycle - Purchase Report");
            out.println("==========================");
            double total = 0;
            for (PurchaseRecord p : purchases) {
                out.println(p.toString());
                total += p.getPrice();
            }
            out.println("--------------------------");
            out.println("Purchases: " + purchases.size() + "   Total spent: €" + String.format("%.2f", total));
            return new File(reportName).getAbsolutePath();
        } catch (IOException e) {
            System.out.println("Could not write report: " + e.getMessage());
            return null;
        }
    }
}
