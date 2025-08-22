package com.example.jsondataset.repository;

import com.example.jsondataset.entity.DatasetRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DatasetRecordRepository extends JpaRepository<DatasetRecord, Long> {

    List<DatasetRecord> findByDatasetName(String datasetName);


    boolean existsByDatasetName(String datasetName);


    @Query("SELECT COUNT(d) FROM DatasetRecord d WHERE d.datasetName = :datasetName")
    long countByDatasetName(@Param("datasetName") String datasetName);
}
