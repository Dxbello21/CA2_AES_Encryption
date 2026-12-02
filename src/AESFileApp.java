
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Scanner;

public class AESFileApp {

    private static final Scanner scanner = new Scanner(System.in);

    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    public static void main(String[] args) {

        boolean running = true;

        System.out.println("================================");
        System.out.println("     AES ENCRYPTION SYSTEM");
        System.out.println("================================");

        while (running) {

            System.out.println("\n1. Encrypt a File");
            System.out.println("2. Decrypt a File");
            System.out.println("3. Quit");

            System.out.print("\nChoose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    encryptFile();
                    break;

                case "2":
                    decryptFile();
                    break;

                case "3":
                    running = false;
                    System.out.println("\nThank you for using AES Encryption!");
                    break;

                default:
                    System.out.println("Invalid option. Please choose 1, 2 or 3.");
            }
        }

        scanner.close();
    }

    // Generate a random AES key
    private static SecretKey generateKey() throws Exception {

        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(256);

        return keyGenerator.generateKey();
    }

    // Encrypt a file
    private static void encryptFile() {

        try {

            System.out.print("\nEnter filename to encrypt: ");
            String filename = scanner.nextLine().trim();

            Path inputPath = Path.of(filename);

            if (!Files.isRegularFile(inputPath) ||
                    !Files.isReadable(inputPath)) {

                System.out.println("Error: File does not exist or cannot be read.");
                return;
            }

            byte[] fileData = Files.readAllBytes(inputPath);

            SecretKey secretKey = generateKey();

            byte[] iv = new byte[IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

            GCMParameterSpec parameterSpec =
                    new GCMParameterSpec(TAG_LENGTH, iv);

            cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);

            byte[] encryptedData = cipher.doFinal(fileData);

            // Store IV followed by encrypted data
            ByteArrayOutputStream output = new ByteArrayOutputStream();

            output.write(iv);
            output.write(encryptedData);

            String encryptedFilename = filename + ".aes";

            Files.write(Path.of(encryptedFilename), output.toByteArray());

            String encodedKey = Base64.getEncoder()
                    .encodeToString(secretKey.getEncoded());

            System.out.println("\nFile encrypted successfully!");
            System.out.println("Encrypted file: " + encryptedFilename);
            System.out.println("Your AES key (save this carefully):");
            System.out.println(encodedKey);

        } catch (Exception e) {

            System.out.println("Encryption failed: " + e.getMessage());
        }
    }

    // Decrypt a file
    private static void decryptFile() {

        try {

            System.out.print("\nEnter filename to decrypt: ");
            String filename = scanner.nextLine().trim();

            Path inputPath = Path.of(filename);

            if (!Files.isRegularFile(inputPath) ||
                    !Files.isReadable(inputPath)) {

                System.out.println("Error: File does not exist or cannot be read.");
                return;
            }

            System.out.print("Enter your AES key: ");
            String encodedKey = scanner.nextLine().trim();

            byte[] keyBytes;

            try {

                keyBytes = Base64.getDecoder().decode(encodedKey);

            } catch (IllegalArgumentException e) {

                System.out.println("Invalid key format.");
                return;
            }

            if (keyBytes.length != 32) {

                System.out.println("Invalid AES key. A 256-bit key is required.");
                return;
            }

            byte[] encryptedFile = Files.readAllBytes(inputPath);

            if (encryptedFile.length < IV_LENGTH + 16) {

                System.out.println("Invalid or corrupted encrypted file.");
                return;
            }

            // Extract the IV
            byte[] iv = new byte[IV_LENGTH];

            System.arraycopy(encryptedFile, 0, iv, 0, IV_LENGTH);

            // Extract encrypted content
            byte[] encryptedData = new byte[
                    encryptedFile.length - IV_LENGTH
                    ];

            System.arraycopy(
                    encryptedFile,
                    IV_LENGTH,
                    encryptedData,
                    0,
                    encryptedData.length
            );

            SecretKey secretKey =
                    new SecretKeySpec(keyBytes, "AES");

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

            GCMParameterSpec parameterSpec =
                    new GCMParameterSpec(TAG_LENGTH, iv);

            cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);

            byte[] decryptedData = cipher.doFinal(encryptedData);

            String decryptedFilename = filename + ".decrypted";

            Files.write(
                    Path.of(decryptedFilename),
                    decryptedData
            );

            System.out.println("\nFile decrypted successfully!");
            System.out.println("Decrypted file: " + decryptedFilename);

        } catch (Exception e) {

            System.out.println(
                    "Decryption failed. Check your filename and AES key."
            );
        }
    }
}
