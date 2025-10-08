package studentrecords;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Scanner;
/**
 *
 * @author Yolanda Mackenzie
 */
public class StudentRecords {
    private static final String FILE_NAME = "students.txt";
    private static final int NAME_LENGTH = 10;   // fixed 10 chars
    private static final int ID_LENGTH = 4;      // 4 digits
    private static final int RECORD_SIZE = NAME_LENGTH + ID_LENGTH + 2; // include \r\n

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n--- Student Record Menu ---");
            System.out.println("1. Add a new student record");
            System.out.println("2. Read a student record by position");
            System.out.println("3. Display all student records");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    addStudentRecord(scanner);
                    break;
                case 2:
                    readStudentByPosition(scanner);
                    break;
                case 3:
                    displayAllRecords();
                    break;
                case 4:
                    System.out.println("Exiting program...");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 4);

        scanner.close();
    }

    // Add new record to file
    private static void addStudentRecord(Scanner scanner) {
        try (RandomAccessFile file = new RandomAccessFile(FILE_NAME, "rw")) {
            file.seek(file.length()); // Move to end of file

            System.out.print("Enter student name (max 10 chars): ");
            String name = scanner.nextLine();
            name = String.format("%-" + NAME_LENGTH + "s", name.substring(0, Math.min(name.length(), NAME_LENGTH)));

            System.out.print("Enter 4-digit student ID: ");
            String id = scanner.nextLine();
            if (id.length() != 4 || !id.matches("\\d{4}")) {
                System.out.println("Invalid ID! Must be 4 digits.");
                return;
            }

            file.writeBytes(name + id + "\r\n");
            System.out.println("Student record added successfully!");
        } catch (IOException e) {
            System.out.println("Error writing record: " + e.getMessage());
        }
    }

    // Read a record at a given position
    private static void readStudentByPosition(Scanner scanner) {
        try (RandomAccessFile file = new RandomAccessFile(FILE_NAME, "r")) {
            System.out.print("Enter record number to read (starting from 1): ");
            int recordNum = scanner.nextInt();

            long position = (recordNum - 1) * RECORD_SIZE;
            if (position >= file.length()) {
                System.out.println("Record not found!");
                return;
            }

            file.seek(position);
            byte[] recordData = new byte[NAME_LENGTH + ID_LENGTH];
            file.read(recordData);

            String record = new String(recordData);
            String name = record.substring(0, NAME_LENGTH).trim();
            String id = record.substring(NAME_LENGTH).trim();

            System.out.println("Record #" + recordNum);
            System.out.println("Name: " + name);
            System.out.println("ID: " + id);
        } catch (IOException e) {
            System.out.println("Error reading record: " + e.getMessage());
        }
    }

    // Display all records
    private static void displayAllRecords() {
        try (RandomAccessFile file = new RandomAccessFile(FILE_NAME, "r")) {
            file.seek(0);
            int recordCount = 0;

            while (file.getFilePointer() < file.length()) {
                byte[] recordData = new byte[NAME_LENGTH + ID_LENGTH];
                file.read(recordData);
                file.readLine(); // move past newline

                String record = new String(recordData);
                String name = record.substring(0, NAME_LENGTH).trim();
                String id = record.substring(NAME_LENGTH).trim();

                recordCount++;
                System.out.println("Record #" + recordCount + ": " + name + " (ID: " + id + ")");
            }

            if (recordCount == 0) {
                System.out.println("No student records found.");
            }
        } catch (IOException e) {
            System.out.println("Error displaying records: " + e.getMessage());
        }
    }
}
