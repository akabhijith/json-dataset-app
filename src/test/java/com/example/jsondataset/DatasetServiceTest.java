package com.example.jsondataset;

import com.example.jsondataset.dto.QueryResponse;
import com.example.jsondataset.dto.RecordInsertResponse;
import com.example.jsondataset.entity.DatasetRecord;
import com.example.jsondataset.repository.DatasetRecordRepository;
import com.example.jsondataset.service.DatasetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DatasetServiceTest {

    @Mock
    private DatasetRecordRepository repository;

    @InjectMocks
    private DatasetService datasetService;

    private Map<String, Object> sampleRecord;
    private DatasetRecord sampleDatasetRecord;

    @BeforeEach
    void setUp() {
        sampleRecord = new HashMap<>();
        sampleRecord.put("id", 1);
        sampleRecord.put("name", "John Doe");
        sampleRecord.put("age", 30);
        sampleRecord.put("department", "Engineering");

        sampleDatasetRecord = new DatasetRecord("employee_dataset", sampleRecord);
        sampleDatasetRecord.setId(1L);
    }

    @Test
    void testInsertRecord_Success() {
        when(repository.save(any(DatasetRecord.class))).thenReturn(sampleDatasetRecord);

        RecordInsertResponse response = datasetService.insertRecord("employee_dataset", sampleRecord);

        assertNotNull(response);
        assertEquals("Record added successfully", response.getMessage());
        assertEquals("employee_dataset", response.getDataset());
        assertEquals(1L, response.getRecordId());
        verify(repository, times(1)).save(any(DatasetRecord.class));
    }

    @Test
    void testInsertRecord_InvalidDatasetName() {
        assertThrows(IllegalArgumentException.class, () -> {
            datasetService.insertRecord("", sampleRecord);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            datasetService.insertRecord(null, sampleRecord);
        });
    }

    @Test
    void testInsertRecord_InvalidRecordData() {
        assertThrows(IllegalArgumentException.class, () -> {
            datasetService.insertRecord("employee_dataset", null);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            datasetService.insertRecord("employee_dataset", new HashMap<>());
        });
    }

    @Test
    void testQueryDataset_GroupBy() {
        List<DatasetRecord> records = Arrays.asList(sampleDatasetRecord);
        when(repository.findByDatasetName("employee_dataset")).thenReturn(records);

        QueryResponse response = datasetService.queryDataset("employee_dataset", "department", null, null);

        assertNotNull(response);
        assertNotNull(response.getGroupedRecords());
        assertTrue(response.getGroupedRecords().containsKey("Engineering"));
        verify(repository, times(1)).findByDatasetName("employee_dataset");
    }

    @Test
    void testQueryDataset_SortBy() {
        List<DatasetRecord> records = Arrays.asList(sampleDatasetRecord);
        when(repository.findByDatasetName("employee_dataset")).thenReturn(records);

        QueryResponse response = datasetService.queryDataset("employee_dataset", null, "age", "asc");

        assertNotNull(response);
        assertNotNull(response.getSortedRecords());
        assertEquals(1, response.getSortedRecords().size());
        verify(repository, times(1)).findByDatasetName("employee_dataset");
    }

    @Test
    void testQueryDataset_NoRecords() {
        when(repository.findByDatasetName("empty_dataset")).thenReturn(Collections.emptyList());

        QueryResponse response = datasetService.queryDataset("empty_dataset", null, null, null);

        assertNotNull(response);
        assertNotNull(response.getRecords());
        assertTrue(response.getRecords().isEmpty());
        verify(repository, times(1)).findByDatasetName("empty_dataset");
    }

    @Test
    void testDatasetExists() {
        when(repository.existsByDatasetName("employee_dataset")).thenReturn(true);

        boolean exists = datasetService.datasetExists("employee_dataset");

        assertTrue(exists);
        verify(repository, times(1)).existsByDatasetName("employee_dataset");
    }

    @Test
    void testGetRecordCount() {
        when(repository.countByDatasetName("employee_dataset")).thenReturn(5L);

        long count = datasetService.getRecordCount("employee_dataset");

        assertEquals(5L, count);
        verify(repository, times(1)).countByDatasetName("employee_dataset");
    }
}
