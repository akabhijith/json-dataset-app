package com.example.jsondataset.controller;

import com.example.jsondataset.dto.QueryResponse;
import com.example.jsondataset.dto.RecordInsertResponse;
import com.example.jsondataset.service.DatasetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Map;

@RestController
@RequestMapping("/api/dataset")
@Validated
public class DatasetController {

    private static final Logger logger = LoggerFactory.getLogger(DatasetController.class);

    @Autowired
    private DatasetService datasetService;


    @PostMapping("/{datasetName}/record")
    public ResponseEntity<RecordInsertResponse> insertRecord(
            @PathVariable @NotBlank(message = "Dataset name cannot be blank") String datasetName,
            @RequestBody @NotEmpty(message = "Record data cannot be empty") Map<String, Object> recordData) {

        logger.info("Received request to insert record into dataset: {}", datasetName);

        RecordInsertResponse response = datasetService.insertRecord(datasetName, recordData);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{datasetName}/query")
    public ResponseEntity<QueryResponse> queryDataset(
            @PathVariable @NotBlank(message = "Dataset name cannot be blank") String datasetName,
            @RequestParam(required = false) String groupBy,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String order) {

        logger.info("Received query request for dataset: {} with groupBy: {}, sortBy: {}, order: {}",
                datasetName, groupBy, sortBy, order);

        QueryResponse response = datasetService.queryDataset(datasetName, groupBy, sortBy, order);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{datasetName}/info")
    public ResponseEntity<Map<String, Object>> getDatasetInfo(
            @PathVariable @NotBlank(message = "Dataset name cannot be blank") String datasetName) {

        logger.info("Received request for dataset info: {}", datasetName);

        boolean exists = datasetService.datasetExists(datasetName);
        long recordCount = datasetService.getRecordCount(datasetName);

        Map<String, Object> info = Map.of(
                "datasetName", datasetName,
                "exists", exists,
                "recordCount", recordCount
        );

        return ResponseEntity.ok(info);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> health = Map.of(
                "status", "UP",
                "service", "Dataset Service"
        );
        return ResponseEntity.ok(health);
    }
}
