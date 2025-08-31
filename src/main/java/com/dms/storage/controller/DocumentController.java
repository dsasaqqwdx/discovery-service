package com.dms.storage.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private List<Map<String, Object>> docs = new ArrayList<>();
    private int counter = 1;

    // ✅ GET all
    @GetMapping
    public List<Map<String, Object>> getAll() {
        return docs;
    }
    
    

    // ✅ POST new document
    @PostMapping
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file,
                                      @RequestParam Map<String, String> metadata) {
        Map<String, Object> doc = new HashMap<>(metadata);
        doc.put("id", counter++);
        doc.put("fileName", file.getOriginalFilename());
        docs.add(doc);
        return doc;
    }

    // ✅ DELETE by id
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") int id) {
        Optional<Map<String, Object>> docOpt = docs.stream()
                .filter(doc -> doc.get("id") instanceof Integer && ((Integer) doc.get("id")) == id)
                .findFirst();

        if (docOpt.isPresent()) {
            docs.remove(docOpt.get());
            return ResponseEntity.ok("Document with id " + id + " deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Document with id " + id + " not found");
        }
    }
}
