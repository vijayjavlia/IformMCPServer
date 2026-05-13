package com.mcp.repository;

import com.mcp.entity.VectorEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VectorRepository extends JpaRepository<VectorEntry, String> {

    List<VectorEntry> findByCollectionName(String collectionName);

    void deleteByCollectionName(String collectionName);

    long countByCollectionName(String collectionName);
}
