package com.testfabrik.webmate.javasdk.browsersession;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.Objects;

public class FactParams {
    private JsonNode value;

    public FactParams(JsonNode value) {
        this.value = value;
    }

    public JsonNode getValue() {
        return value;
    }

    public void setValue(JsonNode value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FactParams that = (FactParams) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
