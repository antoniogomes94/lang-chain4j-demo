package br.com.isiflix.ai.langchaindemo.infrastructure.util;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocUtilTest {

    @Test
    void globMatchesTxtExtension() {
        assertTrue(DocUtil.glob("*.txt").matches(Paths.get("arquivo.txt")));
    }

    @Test
    void toPathResolvesResourcePath() {
        Path path = DocUtil.toPath("rag/Curriculo.txt");

        assertNotNull(path);
        assertTrue(path.toString().endsWith("Curriculo.txt"));
    }
}

