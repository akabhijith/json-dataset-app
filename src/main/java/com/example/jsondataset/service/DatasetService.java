package com.example.jsondataset.service;

import com.example.jsondataset.dto.QueryResponse;
import com.example.jsondataset.dto.RecordInsertResponse;
import com.example.jsondataset.entity.DatasetRecord;
import com.example.jsondataset.repository.DatasetRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DatasetService {

    private static final Logger logger = LoggerFactory.getLogger(DatasetService.class);

    @Autowired
    private DatasetRecordRepository repository;


    public RecordInsertResponse insertRecord(String datasetName, Map<String, Object> recordData) {
        logger.debug("Inserting record into dataset: {}", datasetName);

        validateDatasetName(datasetName);
        validateRecordData(recordData);

        DatasetRecord record = new DatasetRecord(datasetName, recordData);
        DatasetRecord savedRecord = repository.save(record);

        logger.info("Record inserted successfully with ID: {}", savedRecord.getId());

        return new RecordInsertResponse(
                "Record added successfully",
                datasetName,
                savedRecord.getId()
        );
    }


    public QueryResponse queryDataset(String datasetName, String groupBy, String sortBy, String order) {
        logger.debug("Querying dataset: {} with groupBy: {}, sortBy: {}, order: {}",
                datasetName, groupBy, sortBy, order);

        validateDatasetName(datasetName);

        List<DatasetRecord> records = repository.findByDatasetName(datasetName);

        if (records.isEmpty()) {
            logger.warn("No records found for dataset: {}", datasetName);
            return QueryResponse.withRecords(Collections.emptyList());
        }

        List<Map<String, Object>> recordData = records.stream()
                .map(DatasetRecord::getRecordData)
                .collect(Collectors.toList());

        if (groupBy != null && !groupBy.trim().isEmpty()) {
            return new QueryResponse(groupRecords(recordData, groupBy.trim()));
        } else if (sortBy != null && !sortBy.trim().isEmpty()) {
            return QueryResponse.withSortedRecords(sortRecords(recordData, sortBy.trim(), order));
        } else {
            return QueryResponse.withRecords(recordData);
        }
    }


    private Map<String, List<Map<String, Object>>> groupRecords(List<Map<String, Object>> records, String groupBy) {
        logger.debug("Grouping records by field: {}", groupBy);

        return records.stream()
                .filter(record -> record.containsKey(groupBy) && record.get(groupBy) != null)
                .collect(Collectors.groupingBy(
                        record -> String.valueOf(record.get(groupBy)),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }


    private List<Map<String, Object>> sortRecords(List<Map<String, Object>> records, String sortBy, String order) {
        logger.debug("Sorting records by field: {} in order: {}", sortBy, order);

        boolean ascending = order == null || order.equalsIgnoreCase("asc");

        return records.stream()
                .filter(record -> record.containsKey(sortBy) && record.get(sortBy) != null)
                .sorted((r1, r2) -> {
                    Object val1 = r1.get(sortBy);
                    Object val2 = r2.get(sortBy);

                    int comparison = compareValues(val1, val2);
                    return ascending ? comparison : -comparison;
                })
                .collect(Collectors.toList());
    }


    @SuppressWarnings("unchecked")
    private int compareValues(Object val1, Object val2) {
        if (val1 instanceof Number && val2 instanceof Number) {
            return Double.compare(((Number) val1).doubleValue(), ((Number) val2).doubleValue());
        } else if (val1 instanceof Comparable && val2 instanceof Comparable) {
            return ((Comparable<Object>) val1).compareTo(val2);
        } else {
            return String.valueOf(val1).compareTo(String.valueOf(val2));
        }
    }


    private void validateDatasetName(String datasetName) {
        if (datasetName == null || datasetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Dataset name cannot be null or empty");
        }
    }


    private void validateRecordData(Map<String, Object> recordData) {
        if (recordData == null || recordData.isEmpty()) {
            throw new IllegalArgumentException("Record data cannot be null or empty");
        }
    }


    public boolean datasetExists(String datasetName) {
        return repository.existsByDatasetName(datasetName);
    }


    public long getRecordCount(String datasetName) {
        return repository.countByDatasetName(datasetName);
    }
}
