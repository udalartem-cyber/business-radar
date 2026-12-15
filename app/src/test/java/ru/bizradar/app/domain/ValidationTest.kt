package ru.bizradar.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidationTest {
    @Test fun companyRequiresNameOrValidInn() {
        assertEquals("Укажите название или ИНН", validateCompany("", "", ""))
        assertNull(validateCompany("ООО Пример", "", ""))
        assertNull(validateCompany("", "1234567890", ""))
    }

    @Test fun validatesInnAndKppLengths() {
        assertEquals("ИНН должен содержать 10 или 12 цифр", validateCompany("Организация", "123", ""))
        assertEquals("КПП должен содержать 9 цифр", validateCompany("Организация", "", "123"))
    }

    @Test fun acceptsPublicHttpUrlsAndTelegramHandles() {
        assertNull(validateSourceUrl("https://example.org/feed.xml"))
        assertNull(validateSourceUrl("@public_channel"))
    }

    @Test fun rejectsLocalAndCredentialBearingUrls() {
        assertEquals("Локальные и IP-адреса не поддерживаются", validateSourceUrl("http://127.0.0.1/feed"))
        assertEquals("Адрес не должен содержать учётные данные", validateSourceUrl("https://user:pass@example.org/feed"))
    }
}
