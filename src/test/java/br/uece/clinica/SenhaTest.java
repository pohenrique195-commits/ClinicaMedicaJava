package br.uece.clinica;

import br.uece.clinica.model.Senha;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SenhaTest {
    @Test
    void hashTemOFormatoEsperadoEConfereComASenhaCerta() {
        String hash = Senha.gerarHash("minha-senha");
        assertTrue(hash.startsWith("pbkdf2$"));
        assertEquals(4, hash.split("\\$").length);
        assertTrue(Senha.confere("minha-senha", hash));
        assertFalse(Senha.confere("minha-senhA", hash));
    }

    @Test
    void hashesMalformadosOuNulosNuncaAutenticam() {
        assertFalse(Senha.confere("x", null));
        assertFalse(Senha.confere(null, Senha.gerarHash("x")));
        assertFalse(Senha.confere("x", "texto-puro"));
        assertFalse(Senha.confere("x", "pbkdf2$abc$!!$!!"));
        assertFalse(Senha.confere("x", "md5$1$AA==$AA=="));
    }
}
