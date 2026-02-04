package com.promptoptimizer.controller;

import com.promptoptimizer.model.entity.PromptRecord;
import com.promptoptimizer.service.MemoryStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for optimization history
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HistoryController {

    private final MemoryStorageService storageService;

    /**
     * Get all optimization records
     *
     * GET /api/history
     */
    @GetMapping
    public ResponseEntity<List<PromptRecord>> getHistory() {
        log.info("Fetching optimization history");

        List<PromptRecord> records = storageService.getAllRecords();

        return ResponseEntity.ok(records);
    }

    /**
     * Get a specific record by ID
     *
     * GET /api/history/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<PromptRecord> getRecord(@PathVariable String id) {
        log.info("Fetching record: {}", id);

        PromptRecord record = storageService.getRecord(id);

        if (record == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(record);
    }

    /**
     * Get all versions in a chain
     *
     * GET /api/history/chain/{chainId}
     */
    @GetMapping("/chain/{chainId}")
    public ResponseEntity<List<PromptRecord>> getChain(@PathVariable String chainId) {
        log.info("Fetching chain: {}", chainId);

        List<PromptRecord> chain = storageService.getChain(chainId);

        return ResponseEntity.ok(chain);
    }

    /**
     * Delete a specific record
     *
     * DELETE /api/history/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable String id) {
        log.info("Deleting record: {}", id);

        PromptRecord record = storageService.getRecord(id);
        if (record == null) {
            return ResponseEntity.notFound().build();
        }

        storageService.deleteRecord(id);

        return ResponseEntity.noContent().build();
    }

    /**
     * Delete all records (clear history)
     *
     * DELETE /api/history
     */
    @DeleteMapping
    public ResponseEntity<Void> clearHistory() {
        log.info("Clearing all history");

        List<PromptRecord> allRecords = storageService.getAllRecords();
        for (PromptRecord record : allRecords) {
            storageService.deleteRecord(record.getId());
        }

        return ResponseEntity.noContent().build();
    }
}
