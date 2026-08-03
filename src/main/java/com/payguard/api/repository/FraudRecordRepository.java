package com.payguard.api.repository;

import com.payguard.api.model.FraudRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FraudRecordRepository extends JpaRepository<FraudRecord, Long> {
}
