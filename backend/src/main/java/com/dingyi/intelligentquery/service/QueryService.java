package com.dingyi.intelligentquery.service;

import com.dingyi.intelligentquery.dto.QueryResponse;
import com.dingyi.intelligentquery.entity.QueryLog;
import com.dingyi.intelligentquery.repository.QueryLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class QueryService {
    private static final Logger log = LoggerFactory.getLogger(QueryService.class);

    private final JdbcTemplate jdbcTemplate;
    private final QueryLogRepository queryLogRepository;

    public QueryService(JdbcTemplate jdbcTemplate, QueryLogRepository queryLogRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.queryLogRepository = queryLogRepository;
    }

    public QueryResponse processQuery(String queryText) {
        log.info("Processing query: {}", queryText);
        QueryResponse response = new QueryResponse();
        
        try {
            if (queryText.contains("科室") || queryText.contains("部门")) {
                handleDepartmentQuery(response);
            } else if (queryText.contains("医生") || queryText.contains("专家")) {
                handleDoctorQuery(response);
            } else if (queryText.contains("手术")) {
                handleSurgeryQuery(response);
            } else if (queryText.contains("患者") || queryText.contains("病人")) {
                handlePatientQuery(response);
            } else if (queryText.contains("挂号") || queryText.contains("预约")) {
                handleAppointmentQuery(response);
            } else {
                response.setAnswer("抱歉，我目前只能回答关于科室、医生、患者、手术及挂号相关的数据。您可以试着问：“查询所有科室”或“有哪些医生？”");
            }

            // Log the query
            QueryLog queryLog = new QueryLog();
            queryLog.setQueryText(queryText);
            queryLog.setAnswerText(response.getAnswer());
            queryLog.setCreatedAt(LocalDateTime.now());
            queryLogRepository.save(queryLog);

        } catch (Exception e) {
            log.error("Error processing query: ", e);
            response.setAnswer("在处理您的查询时发生了内部错误。");
        }
        
        return response;
    }

    private void handleDepartmentQuery(QueryResponse response) {
        String sql = "SELECT id, name, leader, location FROM departments";
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
        response.setAnswer("为您查询到以下科室信息：");
        response.setResults(results);
        response.setColumns(Arrays.asList(
            new QueryResponse.ColumnDef("id", "ID"),
            new QueryResponse.ColumnDef("name", "科室名称"),
            new QueryResponse.ColumnDef("leader", "负责人"),
            new QueryResponse.ColumnDef("location", "位置")
        ));
    }

    private void handleDoctorQuery(QueryResponse response) {
        String sql = "SELECT d.id, d.name, dep.name as dept_name, d.title, d.specialty " +
                     "FROM doctors d JOIN departments dep ON d.dept_id = dep.id";
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
        response.setAnswer("为您查询到以下医生信息：");
        response.setResults(results);
        response.setColumns(Arrays.asList(
            new QueryResponse.ColumnDef("id", "ID"),
            new QueryResponse.ColumnDef("name", "姓名"),
            new QueryResponse.ColumnDef("dept_name", "所属科室"),
            new QueryResponse.ColumnDef("title", "职称"),
            new QueryResponse.ColumnDef("specialty", "擅长领域")
        ));
    }

    private void handleSurgeryQuery(QueryResponse response) {
        String sql = "SELECT s.id, p.name as patient_name, d.name as doctor_name, s.surgery_name, s.surgery_date, s.status " +
                     "FROM surgeries s " +
                     "JOIN patients p ON s.patient_id = p.id " +
                     "JOIN doctors d ON s.doctor_id = d.id";
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
        response.setAnswer("为您查询到以下手术记录：");
        response.setResults(results);
        response.setColumns(Arrays.asList(
            new QueryResponse.ColumnDef("id", "ID"),
            new QueryResponse.ColumnDef("patient_name", "患者"),
            new QueryResponse.ColumnDef("doctor_name", "主刀医生"),
            new QueryResponse.ColumnDef("surgery_name", "手术名称"),
            new QueryResponse.ColumnDef("surgery_date", "手术日期"),
            new QueryResponse.ColumnDef("status", "状态")
        ));
    }

    private void handlePatientQuery(QueryResponse response) {
        String sql = "SELECT id, name, gender, age, phone FROM patients";
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
        response.setAnswer("为您查询到以下患者概况：");
        response.setResults(results);
        response.setColumns(Arrays.asList(
            new QueryResponse.ColumnDef("id", "ID"),
            new QueryResponse.ColumnDef("name", "姓名"),
            new QueryResponse.ColumnDef("gender", "性别"),
            new QueryResponse.ColumnDef("age", "年龄"),
            new QueryResponse.ColumnDef("phone", "联系电话")
        ));
    }

    private void handleAppointmentQuery(QueryResponse response) {
        String sql = "SELECT a.id, p.name as patient_name, d.name as doctor_name, a.appointment_date, a.fee " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id";
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
        response.setAnswer("为您查询到以下挂号预约记录：");
        response.setResults(results);
        response.setColumns(Arrays.asList(
            new QueryResponse.ColumnDef("id", "ID"),
            new QueryResponse.ColumnDef("patient_name", "患者"),
            new QueryResponse.ColumnDef("doctor_name", "医生"),
            new QueryResponse.ColumnDef("appointment_date", "日期"),
            new QueryResponse.ColumnDef("fee", "费用")
        ));
    }
}
