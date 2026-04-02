package br.com.isiflix.ai.langchaindemo.application.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MyMessageTest {

    @Test
    void recordStoresMessageValue() {
        MyMessage message = new MyMessage("conteudo");

        assertEquals("conteudo", message.message());
    }
}

