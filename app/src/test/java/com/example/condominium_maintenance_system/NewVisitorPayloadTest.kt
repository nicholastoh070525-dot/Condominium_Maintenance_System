package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.NewVisitorPayload
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class NewVisitorPayloadTest {
    @Test
    fun newVisitorPayloadDoesNotSendCarType() {
        val payload = NewVisitorPayload(
            residentId = "resident-1",
            visitorName = "Alex Tan",
            vehicleColor = "Silver",
            numberPlate = "WXY 1234",
            visitAt = "2026-12-03T13:30:00+08:00",
            residentName = "Jordan Lee",
            unitCode = "B-12-14"
        )

        val json = Json.parseToJsonElement(Json.encodeToString(payload)).jsonObject

        assertEquals("Alex Tan", json["visitor_name"]?.jsonPrimitive?.content)
        assertFalse("vehicle_type" in json)
    }
}
