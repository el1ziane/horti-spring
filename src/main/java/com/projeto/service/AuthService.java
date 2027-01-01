package com.projeto.service;

import java.util.Date;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.projeto.model.Usuario;
import com.projeto.repository.UsuarioRepository;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
import jakarta.annotation.PostConstruct;

@Service
public class AuthService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Value("${app.jwt.secret}")
    private String secretKey;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.senha:}")
    private String adminSenha;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public String gerarToken(Usuario usuario) {
        Date dataExpiracao = new Date(System.currentTimeMillis() + 3600000);

        String token = Jwts.builder()
                .setSubject(usuario.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(dataExpiracao)
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
        // System.out.println("Token gerado: " + token);

        return token;
    }

    public boolean validarToken(String token) {
        // System.out.println("Token recebido para validação: " + token);
        try {
            Date expirationDate = Jwts.parser()
                    .setSigningKey(secretKey)
                    .parseClaimsJws(token)
                    .getBody()
                    .getExpiration();

            long remainingTime = expirationDate.getTime() - System.currentTimeMillis();
            long secondsRemaining = remainingTime / 1000;

            if (remainingTime > 0) {
                System.out.println("Token válido. Tempo restante até expirar: " + secondsRemaining + " segundos");
                return true;
            } else {
                System.out.println("Token expirado.");
            }
        } catch (SignatureException e) {
            System.out.println("Token inválido: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Erro ao validar token: " + e.getMessage());
        }
        return false;
    }

    public boolean isTokenExpired(String token) {
        try {
            Date expirationDate = Jwts.parser()
                    .setSigningKey(secretKey)
                    .parseClaimsJws(token)
                    .getBody()
                    .getExpiration();
            return expirationDate.before(new Date());
        } catch (Exception e) {
            System.out.println("Erro ao verificar a expiração do token: " + e.getMessage());
            return true;
        }
    }

    // Devolve o e-mail do dono do token, ou vazio se o token for falso ou estiver vencido.
    public Optional<String> emailDoToken(String token) {
        try {
            return Optional.ofNullable(Jwts.parser()
                    .setSigningKey(secretKey)
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    // Cria o primeiro usuário a partir de ADMIN_EMAIL e ADMIN_PASSWORD.
    // Sem essas variáveis, ou se já houver usuários no banco, não faz nada.
    @PostConstruct
    public void criarUsuarioPadrao() {
        if (adminEmail.isBlank() || adminSenha.isBlank() || usuarioRepository.count() > 0) {
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setEmail(adminEmail);
        usuario.setNome("Usuário Padrão");
        usuario.setSenha(passwordEncoder.encode(adminSenha));
        usuarioRepository.save(usuario);
        System.out.println("Primeiro usuário criado a partir das variáveis de ambiente.");
    }
}
