package com.dingyi.intelligentquery.controller;

import com.dingyi.intelligentquery.dto.QueryRequest;
import com.dingyi.intelligentquery.dto.QueryResponse;
import com.dingyi.intelligentquery.service.QueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class QueryController {

    private final QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }

    @PostMapping("/query")
    public ResponseEntity<QueryResponse> query(@RequestBody QueryRequest request) {
        if (request.getQuery() == null || request.getQuery().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(queryService.processQuery(request.getQuery()));
    }
}
