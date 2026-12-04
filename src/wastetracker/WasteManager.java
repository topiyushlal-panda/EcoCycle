package wastetracker;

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
 * Keeps all the waste records in an ArrayList. The list is saved to a file using
 * serialization, and can also be exported as a readable text report.
 */
public class WasteManager {

    private ArrayList<WasteRecord> records = new ArrayList<>();
    private final String fileName;

    public WasteManager(String fileName) {
        this.fileName = fileName;
        loadFromFile();
    }

    // Add a record and save straight away
    public void addRecord(WasteRecord record) {
        records.add(record);
        saveToFile();
    }

    // All records, used to fill the tables
    public ArrayList<WasteRecord> getAllRecords() {
        return new ArrayList<>(records);
    }

    // Records whose name contains the search text (not case sensitive)
    public ArrayList<WasteRecord> searchByName(String text) {
        ArrayList<WasteRecord> results = new ArrayList<>();
        for (WasteRecord r : records) {
            if (r.getItemName().toLowerCase().contains(text.trim().toLowerCase())) {
                results.add(r);
            }
        }
        return results;
    }

    // Delete by position, used when a row is picked in a table
    public boolean deleteRecord(int index) {
        if (index < 0 || index >= records.size()) {
            return false;
        }
        records.remove(index);
        saveToFile();
        return true;
    }

    // Serialization: writes the whole ArrayList of waste objects to the file
    public void saveToFile() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName))) {
            out.writeObject(records);
        } catch (IOException e) {
            System.out.println("Could not save waste records: " + e.getMessage());
        }
    }

    // Deserialization: reads the ArrayList of waste objects back when the app starts
    @SuppressWarnings("unchecked")
    public void loadFromFile() {
        File file = new File(fileName);
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            records = (ArrayList<WasteRecord>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Could not read waste records: " + e.getMessage());
            records = new ArrayList<>();
        }
    }

    // Text file I/O: writes a readable report of every record to a .txt file
    public String exportToTextFile(String reportName) {
        try (PrintWriter out = new PrintWriter(new FileWriter(reportName, java.nio.charset.StandardCharsets.UTF_8))) {
            out.println("EcoCycle - Waste Report");
            out.println("=======================");
            int total = 0;
            for (WasteRecord r : records) {
                out.println(r.toString() + " | " + r.getDisposalAdvice());
                total += r.getQuantity();
            }
            out.println("-----------------------");
            out.println("Records: " + records.size() + "   Items: " + total);
            return new File(reportName).getAbsolutePath();
        } catch (IOException e) {
            System.out.println("Could not write report: " + e.getMessage());
            return null;
        }
    }
}
