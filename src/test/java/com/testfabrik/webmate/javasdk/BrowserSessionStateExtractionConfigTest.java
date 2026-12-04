package com.testfabrik.webmate.javasdk;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.testfabrik.webmate.javasdk.commonutils.Dimension;
import com.testfabrik.webmate.javasdk.browsersession.BrowserSessionScreenshotExtractionConfig;
import com.testfabrik.webmate.javasdk.browsersession.BrowserSessionStateId;
import com.testfabrik.webmate.javasdk.browsersession.BrowserSessionWarmUpConfig;
import com.testfabrik.webmate.javasdk.browsersession.BrowserSessionStateExtractionConfig;
import com.testfabrik.webmate.javasdk.browsersession.FactParams;
import com.testfabrik.webmate.javasdk.browsersession.FactRequest;
import com.testfabrik.webmate.javasdk.browsersession.FactType;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

@RunWith(JUnit4.class)
public class BrowserSessionStateExtractionConfigTest {

    String serializationStringNonNull = "{\"stateId\":\"7dfaca76-9a99-4770-ad29-3731de31f241\",\"extractionDelay\":1,\"extractionCooldown\":2,\"optViewportDimension\":{\"width\":600,\"height\":800},\"maxAdditionWaitingTimeForStateExtraction\":5,\"extractDomStateData\":true,\"screenShotConfig\":{\"fullPage\":false,\"hideFixedElements\":false,\"useTranslateYScrollStrategy\":false},\"warmUpConfig\":{\"pageWarmUpScrollBy\":42,\"pageWarmUpScrollDelay\":2,\"pageWarmUpMaxScrolls\":5458}}";
    String serializationStringWithoutWarmUp = "{\"stateId\":\"7dfaca76-9a99-4770-ad29-3731de31f241\",\"extractionDelay\":1,\"extractionCooldown\":2,\"optViewportDimension\":{\"width\":600,\"height\":800},\"maxAdditionWaitingTimeForStateExtraction\":5,\"extractDomStateData\":true,\"screenShotConfig\":{\"fullPage\":false,\"hideFixedElements\":false,\"useTranslateYScrollStrategy\":false}}";
    String emptyObject = "{}";

    @Test
    public void serializationNonNullFieldsTest() {
        BrowserSessionStateExtractionConfig config = new BrowserSessionStateExtractionConfig(new BrowserSessionStateId(UUID.fromString("7dfaca76-9a99-4770-ad29-3731de31f241")), 1,2,
                new Dimension(600,800),5,true, new BrowserSessionScreenshotExtractionConfig(false, false),
                new BrowserSessionWarmUpConfig(42,2,5458));
        ObjectMapper mapper = new ObjectMapper();
        String serialized = mapper.valueToTree(config).toString();
        assertEquals(serializationStringNonNull, serialized);
    }

    @Test
    public void serializationNullFieldsTest() {
        BrowserSessionStateExtractionConfig config = new BrowserSessionStateExtractionConfig(new BrowserSessionStateId(UUID.fromString("7dfaca76-9a99-4770-ad29-3731de31f241")), 1,2,
                new Dimension(600,800),5,true, new BrowserSessionScreenshotExtractionConfig(false, false),
                null);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        String serialized = mapper.valueToTree(config).toString();
        assertEquals(serializationStringWithoutWarmUp, serialized);
    }

    @Test
    public void serializationAllNullFieldsTest() {
        BrowserSessionStateExtractionConfig config = new BrowserSessionStateExtractionConfig();
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        String serialized = mapper.valueToTree(config).toString();
        assertEquals(emptyObject, serialized);
    }

    @Test
    public void serializesArtifactAndFindingRequests() throws Exception {
        ObjectMapper mapper = new ObjectMapper().setSerializationInclusion(JsonInclude.Include.NON_NULL);
        BrowserSessionStateExtractionConfig config = new BrowserSessionStateExtractionConfig();
        config.setRequestedFacts(Arrays.asList(
                new FactRequest(new FactType("page"), new FactParams(mapper.createObjectNode().put("limit", 1))),
                new FactRequest(FactType.fromFindingType("finding"))));

        JsonNode expected = mapper.readTree("{\"requestedFacts\":["
                + "{\"factType\":{\"artifactType\":\"page\"},\"params\":{\"value\":{\"limit\":1}}},"
                + "{\"factType\":{\"findingType\":\"finding\"}}]}");
        assertEquals(expected, mapper.valueToTree(config));
    }

    @Test
    public void comparesFactRequestsByTypeAndParameters() {
        ObjectMapper mapper = new ObjectMapper();
        BrowserSessionStateExtractionConfig config = new BrowserSessionStateExtractionConfig();
        config.setRequestedFacts(Collections.singletonList(new FactRequest(new FactType("page"),
                new FactParams(mapper.createObjectNode().put("limit", 1)))));
        BrowserSessionStateExtractionConfig other = new BrowserSessionStateExtractionConfig();
        other.setRequestedFacts(Collections.singletonList(new FactRequest(FactType.fromArtifactType("page"),
                new FactParams(mapper.createObjectNode().put("limit", 1)))));

        assertEquals(config, other);
        assertEquals(config.hashCode(), other.hashCode());

        other.getRequestedFacts().get(0).setParams(new FactParams(mapper.createObjectNode().put("limit", 2)));
        assertNotEquals(config, other);

        other.setRequestedFacts(Collections.singletonList(new FactRequest(FactType.fromFindingType("page"),
                new FactParams(mapper.createObjectNode().put("limit", 1)))));
        assertNotEquals(config, other);

        other.setRequestedFacts(null);
        assertNotEquals(config, other);
        BrowserSessionStateExtractionConfig defaults = new BrowserSessionStateExtractionConfig();
        assertEquals(defaults, other);
        assertEquals(defaults.hashCode(), other.hashCode());
    }

}
