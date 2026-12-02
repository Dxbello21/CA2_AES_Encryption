# CA2 AES Encryption

A Java application for encrypting and decrypting files with authenticated AES-GCM encryption. The implementation uses AES-256 and a fresh, random 12-byte initialization vector (IV) for each encryption. The generated key is printed in Base64 so it can be supplied again for decryption.

## Requirements

- IntelliJ IDEA
- A Java Development Kit (JDK) supported by the project
- The project source, including `AESFileApp.java`

The assignment brief was not available alongside this README, so consult the brief for any additional submission or environment requirements.

## Encryption and decryption workflow

1. Run `AESFileApp` and follow the prompts displayed in the console.
2. For encryption, provide the input file path. The application generates an AES-256 key and a random 12-byte IV, then encrypts the file using GCM.
3. Save the Base64-encoded key printed by the application. The encrypted output is a binary file containing the IV first, followed by the ciphertext and GCM authentication tag.
4. For decryption, provide the encrypted file and the matching Base64 key. The application reads the IV from the beginning of the encrypted file and uses it to authenticate and decrypt the remaining data.

GCM authentication means that decryption fails if the encrypted data or key is incorrect or has been altered.

## Run in IntelliJ IDEA

1. Open the `CA2_AES_Encryption` project in IntelliJ IDEA.
2. Make sure a JDK is configured for the project.
3. Locate `AESFileApp.java` and open it.
4. Run its `main` method using the green run icon, then follow the console prompts.

If IntelliJ does not recognize the source file, open the project folder that contains the Java source and mark its source folder as a Sources Root if needed.

## How to test

Try the application with a small text file first:

1. Encrypt the file and keep the displayed Base64 key.
2. Decrypt the produced encrypted file using that key.
3. Compare the decrypted file with the original; their contents should match.
4. Try a wrong key or modify a copy of the encrypted file. GCM authentication should reject the decryption.

These are manual checks; no automated test suite is documented here.

## Key handling

The Base64 key is the secret needed to decrypt the file. Store it separately from the encrypted file and share it only through a trusted, secure channel. Anyone with both the encrypted file and its key can decrypt the contents. Do not commit real keys or sensitive encrypted data to a public repository. If a key is lost, the encrypted file cannot be recovered by this application.

## Output files

The encrypted file's binary layout is `12-byte IV || ciphertext || GCM tag`. The application’s exact output filenames could not be verified because the project source was not present in the available workspace. Check the names reported or assigned in `AESFileApp.java` before relying on output paths; avoid overwriting the original input file.
