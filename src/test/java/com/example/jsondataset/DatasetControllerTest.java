package com.example.jsondataset;

import com.example.jsondataset.controller.DatasetController;
import com.example.jsondataset.dto.QueryResponse;
import com.example.jsondataset.dto.RecordInsertResponse;
import com.example.jsondataset.service.DatasetService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DatasetController.class)
public class DatasetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DatasetService datasetService;

    @Autowired
    private ObjectMapper objectMapper;

    private Map<String, Object> sampleRecord;
    private RecordInsertResponse sampleInsertResponse;
    private QueryResponse sampleQueryResponse;

    @BeforeEach
    void setUp() {
        sampleRecord = new HashMap<>();
        sampleRecord.put("id", 1);
        sampleRecord.put("name", "John Doe");
        sampleRecord.put("age", 30);
        sampleRecord.put("department", "Engineering");

        sampleInsertResponse = new RecordInsertResponse(
                "Record added successfully",
                "employee_dataset",
                1L
        );

        sampleQueryResponse = QueryResponse.withRecords(Arrays.asList(sampleRecord));
    }

    @Test
    void testInsertRecord_Success() throws Exception {
        when(datasetService.insertRecord(eq("employee_dataset"), any(Map.class)))
                .thenReturn(sampleInsertResponse);

        mockMvc.perform(post("/api/dataset/employee_dataset/record")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRecord)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Record added successfully"))
                .andExpect(jsonPath("$.dataset").value("employee_dataset"))
                .andExpect(jsonPath("$.recordId").value(1));
    }

    @Test
    void testInsertRecord_InvalidJson() throws Exception {
        mockMvc.perform(post("/api/dataset/employee_dataset/record")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testQueryDataset_Success() throws Exception {
        // Given
        when(datasetService.queryDataset(eq("employee_dataset"), isNull(), isNull(), eq("asc")))
                .thenReturn(sampleQueryResponse);

        // When & Then
        mockMvc.perform(get("/api/dataset/employee_dataset/query"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records").isArray())
                .andExpect(jsonPath("$.records[0].name").value("John Doe"));
    }

    @Test
    void testQueryDataset_WithGroupBy() throws Exception {
        // Given
        Map<String, List<Map<String, Object>>> groupedData = new HashMap<>();
        groupedData.put("Engineering", Arrays.asList(sampleRecord));
        QueryResponse groupedResponse = new QueryResponse(groupedData);

        when(datasetService.queryDataset(eq("employee_dataset"), eq("department"), isNull(), eq("asc")))
                .thenReturn(groupedResponse);

        // When & Then
        mockMvc.perform(get("/api/dataset/employee_dataset/query?groupBy=department"))
                .andExpected(status().isOk())
                .andExpect(jsonPath("$.groupedRecords.Engineering").isArray())
                .andExpect(jsonPath("$.groupedRecords.Engineering[0].name").value("John Doe"));
    }

    @Test
    void testQueryDataset_WithSortBy() throws Exception {
        QueryResponse sortedResponse = QueryResponse.withSortedRecords(Arrays.asList(sampleRecord));

        when(datasetService.queryDataset(eq("employee_dataset"), isNull(), eq("age"), eq("asc")))
                .thenReturn(sortedResponse);

        mockMvc.perform(get("/api/dataset/employee_dataset/query?sortBy=age&order=asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sortedRecords").isArray())
                .andExpect(jsonPath("$.sortedRecords[0].age").value(30));
    }

    @Test
    void testGetDatasetInfo() throws Exception {
        when(datasetService.datasetExists("employee_dataset")).thenReturn(true);
        when(datasetService.getRecordCount("employee_dataset")).thenReturn(5L);

        mockMvc.perform(get("/api/dataset/employee_dataset/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datasetName").value("employee_dataset"))
                .andExpect(jsonPath("$.exists").value(true))
                .andExpect(jsonPath("$.recordCount").value(5));
    }

    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/api/dataset/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Dataset Service"));
    }
}
