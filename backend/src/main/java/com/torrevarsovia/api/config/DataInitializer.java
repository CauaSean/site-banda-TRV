package com.torrevarsovia.api.config;

import com.torrevarsovia.api.domain.entity.Produto;
import com.torrevarsovia.api.domain.entity.Usuario;
import com.torrevarsovia.api.domain.entity.VariacaoEstoque;
import com.torrevarsovia.api.domain.enums.Role;
import com.torrevarsovia.api.repository.ProdutoRepository;
import com.torrevarsovia.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ProdutoRepository produtoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 1. Cria usuário Admin padrão se não existir
        if (!usuarioRepository.existsByEmail("admin@torrevarsovia.com")) {
            Usuario admin = new Usuario(
                    "admin@torrevarsovia.com",
                    passwordEncoder.encode("admin123"),
                    Role.ROLE_ADMIN
            );
            usuarioRepository.save(admin);
            log.info(">>> Usuário Admin inicial criado: admin@torrevarsovia.com / admin123");
        }

        // 2. Cria produtos iniciais da banda com estoque se a tabela estiver vazia
        if (produtoRepository.count() == 0) {
            Produto camiseta01 = new Produto(
                    "Camiseta Oficial 01 - Torre de Varsóvia",
                    "Camiseta em algodão penteado 100% com o icônico mastro de rádio de Konstantynów.",
                    new BigDecimal("79.90"),
                    null
            );

            camiseta01.adicionarVariacao(new VariacaoEstoque(camiseta01, "P", 10));
            camiseta01.adicionarVariacao(new VariacaoEstoque(camiseta01, "M", 15));
            camiseta01.adicionarVariacao(new VariacaoEstoque(camiseta01, "G", 12));
            camiseta01.adicionarVariacao(new VariacaoEstoque(camiseta01, "GG", 5));

            produtoRepository.save(camiseta01);
            log.info(">>> Produto inicial criado com sucesso: 'Camiseta Oficial 01 - Torre de Varsóvia' (P, M, G, GG)");
        }
    }
}
