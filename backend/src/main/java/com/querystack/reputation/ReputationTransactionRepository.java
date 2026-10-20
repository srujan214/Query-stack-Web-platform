package com.querystack.reputation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReputationTransactionRepository extends JpaRepository<ReputationTransaction, Long> {
    Page<ReputationTransaction> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    List<ReputationTransaction> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);
}
