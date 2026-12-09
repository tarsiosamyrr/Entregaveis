package com.curso.lojavirtual.config;

import com.curso.lojavirtual.model.Categoria;
import com.curso.lojavirtual.model.Perfil;
import com.curso.lojavirtual.model.Produto;
import com.curso.lojavirtual.model.Usuario;
import com.curso.lojavirtual.repository.CategoriaRepository;
import com.curso.lojavirtual.repository.ProdutoRepository;
import com.curso.lojavirtual.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(CategoriaRepository categoriaRepository, ProdutoRepository produtoRepository,
                      UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                      @Value("${app.admin.email:}") String adminEmail,
                      @Value("${app.admin.password:}") String adminPassword) {
        this.categoriaRepository = categoriaRepository;
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        criarAdminInicial();
        if (categoriaRepository.count() == 0) {
            popularCatalogo();
        }
    }

    private void criarAdminInicial() {
        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            log.warn("ADMIN_EMAIL/ADMIN_PASSWORD não definidos: nenhum administrador inicial foi criado.");
            return;
        }
        String email = adminEmail.trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        Usuario admin = new Usuario();
        admin.setNome("Administrador");
        admin.setEmail(email);
        admin.setIdade(30);
        admin.setSenha(passwordEncoder.encode(adminPassword));
        admin.setPerfil(Perfil.ADMIN);
        usuarioRepository.save(admin);
        log.info("Administrador inicial criado: {}", email);
    }

    private void popularCatalogo() {
        Categoria eletronicos = categoriaRepository.save(new Categoria("Eletrônicos", "eletronicos"));
        Categoria informatica = categoriaRepository.save(new Categoria("Informática", "informatica"));
        Categoria audio = categoriaRepository.save(new Categoria("Áudio", "audio"));
        Categoria vestuario = categoriaRepository.save(new Categoria("Vestuário", "vestuario"));
        Categoria acessorios = categoriaRepository.save(new Categoria("Acessórios", "acessorios"));

        List<Object[]> dados = List.of(
                new Object[]{"Smartphone Nova 128GB", "1899.00", 25, eletronicos, true},
                new Object[]{"Smartphone Nova 256GB", "2299.00", 12, eletronicos, true},
                new Object[]{"Smartphone Lite 64GB", "999.90", 40, eletronicos, true},
                new Object[]{"Tablet Pad 10", "1499.00", 8, eletronicos, true},
                new Object[]{"Smartwatch Fit", "699.90", 15, eletronicos, true},
                new Object[]{"TV 50 4K", "2799.00", 6, eletronicos, true},
                new Object[]{"Câmera de Segurança Wi-Fi", "249.90", 30, eletronicos, false},
                new Object[]{"Notebook Ultra 14", "4299.00", 5, informatica, true},
                new Object[]{"Notebook Gamer 16", "6999.00", 3, informatica, true},
                new Object[]{"Mouse Sem Fio", "89.90", 60, informatica, true},
                new Object[]{"Teclado Mecânico", "349.90", 20, informatica, true},
                new Object[]{"Monitor 27 IPS", "1299.00", 10, informatica, true},
                new Object[]{"SSD 1TB NVMe", "459.90", 35, informatica, true},
                new Object[]{"Webcam Full HD", "199.90", 0, informatica, true},
                new Object[]{"Fone Bluetooth", "349.90", 40, audio, true},
                new Object[]{"Fone com Fio", "59.90", 80, audio, true},
                new Object[]{"Caixa de Som Portátil", "279.90", 22, audio, true},
                new Object[]{"Soundbar 2.1", "899.00", 7, audio, true},
                new Object[]{"Microfone USB", "319.90", 14, audio, false},
                new Object[]{"Camiseta Básica Algodão", "59.90", 120, vestuario, true},
                new Object[]{"Moletom Canguru", "159.90", 30, vestuario, true},
                new Object[]{"Calça Jeans Slim", "189.90", 45, vestuario, true},
                new Object[]{"Jaqueta Corta-Vento", "229.90", 18, vestuario, true},
                new Object[]{"Boné Aba Curva", "79.90", 50, vestuario, true},
                new Object[]{"Capinha de Silicone", "39.90", 200, acessorios, true},
                new Object[]{"Carregador Turbo 25W", "79.90", 3, acessorios, true},
                new Object[]{"Cabo USB-C 2m", "49.90", 150, acessorios, true},
                new Object[]{"Película de Vidro", "29.90", 300, acessorios, true},
                new Object[]{"Suporte Veicular", "69.90", 25, acessorios, true},
                new Object[]{"Power Bank 10000mAh", "149.90", 33, acessorios, true}
        );

        for (Object[] d : dados) {
            Produto p = new Produto();
            p.setNome((String) d[0]);
            p.setDescricao("Produto de exemplo: " + d[0]);
            p.setPreco(new BigDecimal((String) d[1]));
            p.setEstoque((Integer) d[2]);
            p.setCategoria((Categoria) d[3]);
            p.setAtivo((Boolean) d[4]);
            produtoRepository.save(p);
        }
        log.info("Banco populado com {} categorias e {} produtos de exemplo.",
                categoriaRepository.count(), produtoRepository.count());
    }
}
