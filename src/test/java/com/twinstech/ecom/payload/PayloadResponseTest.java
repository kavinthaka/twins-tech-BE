package com.twinstech.ecom.payload;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PayloadResponseTest {
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void serializesSuccessWithLegacyFieldNames() {
        var response = PayloadResponse.success("Found", Map.of("id", 1));
        assertEquals(mapper.readTree("""
                {"status_code":200,"message_status":"SUCCESS","message":"Found","data":{"id":1}}
                """), mapper.valueToTree(response));
    }

    @Test
    void serializesErrorsWithNullData() {
        var response = PayloadResponse.error(HttpStatus.NOT_FOUND, "Missing");
        assertEquals(mapper.readTree("""
                {"status_code":404,"message_status":"ERROR","message":"Missing","data":null}
                """), mapper.valueToTree(response));
    }
}
