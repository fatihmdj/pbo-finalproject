package com.watchlist.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.watchlist.model.WatchItem;
import com.watchlist.repository.WatchItemRepository;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class BackupService {
    private final ObjectMapper objectMapper;

    public BackupService() {
        this.objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    public BackupService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void exportToJson(File targetFile, List<WatchItem> items) throws IOException {
        if (targetFile == null) {
            throw new IllegalArgumentException("Target file cannot be null");
        }
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        objectMapper.writeValue(targetFile, items != null ? items : List.of());
    }

    public List<WatchItem> importFromJson(File sourceFile) throws IOException {
        if (sourceFile == null || !sourceFile.exists()) {
            throw new IllegalArgumentException("Source file does not exist");
        }
        return objectMapper.readValue(sourceFile, new TypeReference<List<WatchItem>>() {});
    }

    public void backupToDatabase(File sourceFile, WatchItemRepository repo) throws IOException {
        List<WatchItem> items = importFromJson(sourceFile);
        for (WatchItem item : items) {
            // Nullify ID so it creates new autoincrement entries or preserves content cleanly
            item.setId(null);
            repo.save(item);
        }
    }
}
