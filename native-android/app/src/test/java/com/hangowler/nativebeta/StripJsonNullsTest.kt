package com.hangowler.nativebeta

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class StripJsonNullsTest {
    @Test fun nullFieldsReadAsEmptyInsteadOfTheWordNull() {
        val result = ApiResult(200, "", JSONObject("""{"messages":[{"id":"1","text":null,"reply_to_text":null,"attachment_name":"a.pdf"}],"last":null}"""))
        val message = result.json!!.getJSONArray("messages").getJSONObject(0)
        assertEquals("", message.optString("text"))
        assertEquals("", message.optString("reply_to_text"))
        assertFalse(message.has("text"))
        assertEquals("a.pdf", message.optString("attachment_name"))
        assertEquals("", result.json!!.optString("last"))
    }
}
