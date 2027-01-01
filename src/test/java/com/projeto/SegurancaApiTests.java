package com.projeto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.projeto.model.Usuario;
import com.projeto.repository.UsuarioRepository;
import com.projeto.service.AuthService;

@SpringBootTest
@AutoConfigureMockMvc
class SegurancaApiTests {

    private static final String EMAIL = "teste@example.com";
    private static final String SENHA = "senha-de-teste";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthService authService;

    private Usuario usuario;

    @BeforeEach
    void criaUsuario() {
        usuarioRepository.deleteAll();
        usuario = new Usuario();
        usuario.setNome("Teste");
        usuario.setEmail(EMAIL);
        usuario.setSenha(passwordEncoder.encode(SENHA));
        usuario = usuarioRepository.save(usuario);
    }

    @ParameterizedTest
    @ValueSource(strings = { "/api/produto", "/api/fornecedores", "/api/producao", "/api/estoque", "/api/estimativa",
            "/api/vendas", "/api/compras", "/api/despesa", "/api/faturamento/mes/2024-10", "/api/auth/me" })
    void recusaQuemNaoFezLogin(String rota) throws Exception {
        mvc.perform(get(rota)).andExpect(status().isUnauthorized());
    }

    @Test
    void recusaTokenInventado() throws Exception {
        mvc.perform(get("/api/produto").header("Authorization", "Bearer token-inventado"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aceitaQuemFezLogin() throws Exception {
        mvc.perform(get("/api/produto").header("Authorization", "Bearer " + authService.gerarToken(usuario)))
                .andExpect(status().isOk());
    }

    @Test
    void loginContinuaAberto() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + EMAIL + "\",\"senha\":\"" + SENHA + "\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void navegadorConsegueConsultarAApi() throws Exception {
        mvc.perform(options("/api/produto").header("Origin", "http://localhost:4200")
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "authorization"))
                .andExpect(status().isOk());
    }

    @Test
    void naoRedefineSenhaSemToken() throws Exception {
        mvc.perform(post("/api/auth/redefinir-senha").contentType(MediaType.APPLICATION_JSON)
                .content("{\"novaSenha\":\"senha-do-invasor\"}"))
                .andExpect(status().isBadRequest());
        assertTrue(passwordEncoder.matches(SENHA, usuarioRepository.findByEmail(EMAIL).get().getSenha()));
    }

    @Test
    void redefineSenhaComOTokenDoEmail() throws Exception {
        String token = authService.gerarToken(usuario);
        usuario.setToken(token);
        usuarioRepository.save(usuario);
        mvc.perform(post("/api/auth/redefinir-senha").contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + token + "\",\"novaSenha\":\"senha-nova-123\"}"))
                .andExpect(status().isOk());
        assertTrue(passwordEncoder.matches("senha-nova-123", usuarioRepository.findByEmail(EMAIL).get().getSenha()));
        assertEquals(1, usuarioRepository.count());
    }
}
