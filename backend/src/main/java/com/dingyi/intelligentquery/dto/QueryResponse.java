package com.dingyi.intelligentquery.dto;

import java.util.List;
import java.util.Map;

public class QueryResponse {
    private String answer;
    private List<Map<String, Object>> results;
    private List<ColumnDef> columns;

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<Map<String, Object>> getResults() {
        return results;
    }

    public void setResults(List<Map<String, Object>> results) {
        this.results = results;
    }

    public List<ColumnDef> getColumns() {
        return columns;
    }

    public void setColumns(List<ColumnDef> columns) {
        this.columns = columns;
    }

    public static class ColumnDef {
        private String prop;
        private String label;

        public ColumnDef() {}

        public ColumnDef(String prop, String label) {
            this.prop = prop;
            this.label = label;
        }

        public String getProp() {
            return prop;
        }

        public void setProp(String prop) {
            this.prop = prop;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }
    }
}
