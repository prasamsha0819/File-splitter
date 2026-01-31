import java.io.*;
import java.util.Scanner;

public class splitter {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // Prompt for source file
        System.out.print("Enter the source file name: ");
        String sourceFileName = scanner.nextLine().trim();
        
        // Prompt for number of pieces
        System.out.print("Enter the number of pieces to split into: ");
        int numberOfPieces;
        try {
            numberOfPieces = Integer.parseInt(scanner.nextLine());
            if (numberOfPieces <= 0) {
                System.err.println("Error: Number of pieces must be positive");
                System.exit(1);
            }
        } catch (NumberFormatException e) {
            System.err.println("Error: Please enter a valid positive integer");
            System.exit(1);
            return;
        }

        File sourceFile = new File(sourceFileName);
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            System.err.println("Error: Source file does not exist or is not a regular file");
            System.exit(1);
        }

        long fileSize = sourceFile.length();
        long pieceSize = fileSize / numberOfPieces;
        long remainingBytes = fileSize % numberOfPieces;

        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(sourceFile))) {
            byte[] buffer = new byte[8192]; // 8KB buffer
            long bytesRemaining;
            int bytesRead;

            for (int i = 1; i <= numberOfPieces; i++) {
                String outputFileName = sourceFileName + "." + i;
                long currentPieceSize = pieceSize + (i <= remainingBytes ? 1 : 0);
                
                try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(outputFileName))) {
                    bytesRemaining = currentPieceSize;
                    
                    while (bytesRemaining > 0 && (bytesRead = bis.read(buffer, 0, 
                            (int) Math.min(buffer.length, bytesRemaining))) != -1) {
                        bos.write(buffer, 0, bytesRead);
                        bytesRemaining -= bytesRead;
                    }
                }
                System.out.println("Created: " + outputFileName + " (" + currentPieceSize + " bytes)");
            }
        } catch (IOException e) {
            System.err.println("Error processing file: " + e.getMessage());
            System.exit(1);
        }
        
        System.out.println("File split completed successfully into " + numberOfPieces + " pieces.");
        scanner.close();
    }
}