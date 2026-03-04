package com.dingyi.intelligentquery.repository;

import com.dingyi.intelligentquery.entity.QueryLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QueryLogRepository extends JpaRepository<QueryLog, Integer> {
}
