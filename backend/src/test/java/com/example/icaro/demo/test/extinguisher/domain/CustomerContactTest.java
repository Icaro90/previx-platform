package com.example.icaro.demo.test.extinguisher.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CustomerContactTest {
    @Test
    void normalizesAndValidatesNumericCnpj() {
        assertEquals("04252011000110", CustomerContact.cnpj("04.252.011/0001-10"));
        assertThrows(InvalidOperationException.class, () -> CustomerContact.cnpj("04.252.011/0001-11"));
    }

    @Test
    void validatesOfficialAlphanumericCnpjVector() {
        assertEquals("12ABC34501DE35", CustomerContact.cnpj("12.ABC.345/01DE-35"));
        assertThrows(InvalidOperationException.class, () -> CustomerContact.cnpj("12.ABC.345/01DE-36"));
    }

    @Test
    void canonicalizesBrazilianPhoneAndEmailAndKeepsEmptyOptionalFields() {
        assertEquals("11987654321", CustomerContact.phone("(11) 98765-4321"));
        assertEquals("contato@empresa.com.br", CustomerContact.email("  CONTATO@EMPRESA.COM.BR  "));
        assertNull(CustomerContact.phone(" "));
        assertNull(CustomerContact.email(null));
        assertNull(CustomerContact.cnpj(""));
    }

    @Test
    void rejectsInvalidPhoneAndEmail() {
        assertThrows(InvalidOperationException.class, () -> CustomerContact.phone("+1 (212) 555-0101"));
        assertThrows(InvalidOperationException.class, () -> CustomerContact.phone("11 1234-567"));
        assertThrows(InvalidOperationException.class, () -> CustomerContact.email("invalid-email"));
    }
}
