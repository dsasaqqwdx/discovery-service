//package com.dms.storage.controller;
//
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.*;
//import java.nio.file.*;
//
//@RestController
//@RequestMapping("/api/files")
//public class FileController {
//
//    private final Path storageDir = Paths.get("uploads");
//
//    public FileController() throws IOException {
//        if (!Files.exists(storageDir)) {
//            Files.createDirectories(storageDir);
//        }
//    }
//
//    // Simple upload (without metadata)
//    @PostMapping("/upload")
//    public String upload(@RequestParam("file") MultipartFile file) throws IOException {
//        Path target = storageDir.resolve(file.getOriginalFilename());
//        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
//        return "File uploaded successfully: " + file.getOriginalFilename();
//    }
//
//    // Chunk upload
//    @PostMapping("/upload-chunk")
//    public String uploadChunk(@RequestParam("file") MultipartFile chunk,
//                              @RequestParam("chunkNumber") int chunkNumber,
//                              @RequestParam("fileName") String fileName) throws IOException {
//        Path tempFile = storageDir.resolve(fileName + ".part" + chunkNumber);
//        Files.copy(chunk.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);
//        return "Chunk " + chunkNumber + " uploaded for file " + fileName;
//    }
//    
//    // Finalize upload (merge chunks)
//    @PostMapping("/finalize-upload")
//    public String finalizeUpload(@RequestParam("totalChunks") int totalChunks,
//                                 @RequestParam("fileName") String fileName) throws IOException {
//        Path finalFile = storageDir.resolve(fileName);
//        try (OutputStream os = Files.newOutputStream(finalFile, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
//            for (int i = 1; i <= totalChunks; i++) {
//                Path chunkFile = storageDir.resolve(fileName + ".part" + i);
//                Files.copy(chunkFile, os);
//                Files.delete(chunkFile);
//            }
//        }
//        return "File " + fileName + " assembled successfully!";
//    }
//}
package com.dms.storage.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private static final String UPLOAD_DIR = "uploads"; // folder inside your project root

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty!");
        }

        try {
            // Ensure the uploads directory exists
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdir();
            }

            // Get file path
            Path path = Paths.get(UPLOAD_DIR, file.getOriginalFilename());

            // Save file
            Files.write(path, file.getBytes());

            return ResponseEntity.ok("File uploaded successfully: " + path.toAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("File upload failed: " + e.getMessage());
        }
    }
}

