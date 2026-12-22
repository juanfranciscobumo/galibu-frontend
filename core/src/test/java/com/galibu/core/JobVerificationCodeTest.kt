package com.galibu.core

import com.galibu.core.data.model.JobRequest
import com.galibu.core.data.model.visibleVerificationCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JobVerificationCodeTest {

    private fun job(
        status: String,
        professionalId: String? = "pro-1",
        code: String? = "482913"
    ) = JobRequest(
        id = "job-1",
        status = status,
        professionalId = professionalId,
        verificationCode = code
    )

    @Test
    fun showsCodeOnlyWhenContractIsAcceptedWithAssignedProfessional() {
        assertEquals("482913", job("ACCEPTED").visibleVerificationCode())
        assertEquals("482913", job("ASSIGNED").visibleVerificationCode())
        assertEquals("482913", job("accepted").visibleVerificationCode())
    }

    @Test
    fun hidesCodeBeforeAcceptanceOrWithoutProfessional() {
        assertNull(job("OPEN").visibleVerificationCode())
        assertNull(job("NEGOTIATING").visibleVerificationCode())
        assertNull(job("ACCEPTED", professionalId = null).visibleVerificationCode())
        assertNull(job("ASSIGNED", professionalId = " ").visibleVerificationCode())
    }

    @Test
    fun hidesCodeAfterStartOrWhenMissing() {
        assertNull(job("IN_PROGRESS").visibleVerificationCode())
        assertNull(job("COMPLETED").visibleVerificationCode())
        assertNull(job("CANCELLED").visibleVerificationCode())
        assertNull(job("ACCEPTED", code = null).visibleVerificationCode())
        assertNull(job("ACCEPTED", code = "   ").visibleVerificationCode())
    }
}
