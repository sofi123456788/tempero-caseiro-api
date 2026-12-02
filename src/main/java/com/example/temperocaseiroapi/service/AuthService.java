
package com.example.temperocaseiroapi.service;

import com.example.temperocaseiroapi.dto.CadastroRequest;
import com.example.temperocaseiroapi.dto.LoginRequest;
import com.example.temperocaseiroapi.dto.LoginResponse;
import com.example.temperocaseiroapi.dto.ExcluirContaRequest;
import com.example.temperocaseiroapi.dto.RecEmailRequest;
import com.example.temperocaseiroapi.dto.ValidarCodigoRequest;
import com.example.temperocaseiroapi.dto.RedefinirSenhaRequest;
import com.example.temperocaseiroapi.dto.DenunciasRequest;

import com.example.temperocaseiroapi.model.Usuario;
import com.example.temperocaseiroapi.model.CredencialEmail;
import com.example.temperocaseiroapi.model.CodigosRecuperacao;
import com.example.temperocaseiroapi.model.Denuncias;

import com.example.temperocaseiroapi.repository.UsuarioRepository;
import com.example.temperocaseiroapi.repository.CredencialEmailRepository;
import com.example.temperocaseiroapi.repository.CodigosRecuperacaoRepository;
import com.example.temperocaseiroapi.repository.DenunciasRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.Optional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final CredencialEmailRepository credencialEmailRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final CodigosRecuperacaoRepository codigosRecuperacaoRepository;
    private final EmailService emailService;
    private final DenunciasRepository denunciasRepository;
    private final JwtService jwtService;

    // CONSTRUTOR - INJEÇÃO DE DEPENDÊNCIAS

    public AuthService(
            UsuarioRepository usuarioRepository,
            CredencialEmailRepository credencialEmailRepository,
            CodigosRecuperacaoRepository codigosRecuperacaoRepository,
            EmailService emailService,
            DenunciasRepository denunciasRepository,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.credencialEmailRepository = credencialEmailRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.codigosRecuperacaoRepository = codigosRecuperacaoRepository;
        this.emailService = emailService;
        this.denunciasRepository = denunciasRepository;
        this.jwtService = jwtService;
    }

    // =============================================
    // CADASTRO DE USUÁRIO
    // =============================================

    public String cadastrarUsuario(CadastroRequest request) {

        if (usuarioRepository.existsByEmail(request.getEmail())) {
            return "E-mail já cadastrado";
        }

        Usuario usuario = new Usuario(
                request.getNomeCompleto(),
                request.getEmail(),
                request.getGenero()
        );

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        String senhaCriptografada =
                passwordEncoder.encode(request.getSenha());

        CredencialEmail credencialEmail = new CredencialEmail(
                usuarioSalvo,
                senhaCriptografada
        );

        credencialEmailRepository.save(credencialEmail);

        return "Cadastro realizado com sucesso";
    }

    // =============================================
    // LOGIN DO USUÁRIO
    // =============================================

    public String loginUsuario(LoginRequest request) {

        Optional<Usuario> usuarioOptional =
                usuarioRepository.findByEmail(request.getEmailLogin());

        if (usuarioOptional.isEmpty()) {
            return "E-mail não cadastrado";
        }

        Usuario usuario = usuarioOptional.get();

        Optional<CredencialEmail> credencialOptional =
                credencialEmailRepository.findByUsuario(usuario);

        if (credencialOptional.isEmpty()) {
            return "Credencial não encontrada";
        }

        CredencialEmail credencialEmail = credencialOptional.get();

        boolean senhaCorreta = passwordEncoder.matches(
                request.getSenhaLogin(),
                credencialEmail.getSenhaHash()
        );

        if (!senhaCorreta) {
            return "Senha incorreta";
        }

        if ("excluido".equalsIgnoreCase(usuario.getStatusConta())) {
            return "Conta desativada";
        }

        return "Login realizado com sucesso";
    }

    // =============================================
    // LOGIN COM GERAÇÃO DO TOKEN JWT
    // =============================================

    public LoginResponse loginComToken(LoginRequest request) {

        // Verifica o e-mail e a senha
        String resultado = loginUsuario(request);

        // Impede a geração de token para login inválido
        if (!"Login realizado com sucesso".equals(resultado)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciais inválidas"
            );
        }

        // Recupera o usuário autenticado
        Usuario usuario = usuarioRepository
                .findByEmail(request.getEmailLogin())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuário não encontrado"
                ));

        // Gera o token JWT
        String token = jwtService.gerarToken(usuario);

        // Retorna a mensagem e o token
        return new LoginResponse(
                "Login realizado com sucesso",
                token,
                usuario.getNomeCompleto(),
                usuario.getGenero()
        );
    }

    // =============================================
    // EXCLUSÃO DE CONTA
    // =============================================

    public String excluirUsuario(ExcluirContaRequest request) {

        Optional<Usuario> usuarioOptional =
                usuarioRepository.findByEmail(request.getEmailExcluir());

        if (usuarioOptional.isEmpty()) {
            return "E-mail não cadastrado";
        }

        Usuario usuario = usuarioOptional.get();

        usuario.setStatusConta("excluido");
        usuario.setExcluidoEm(LocalDateTime.now());

        usuarioRepository.save(usuario);

        return "Conta excluída com sucesso";
    }

    // =============================================
    // GERAR CÓDIGO DE RECUPERAÇÃO
    // =============================================

    public String gerarCodigo(RecEmailRequest request) {

        Optional<Usuario> usuarioOptional =
                usuarioRepository.findByEmail(request.getEmailRec());

        if (usuarioOptional.isEmpty()) {
            return "E-mail não cadastrado";
        }

        Usuario usuario = usuarioOptional.get();

        Optional<CodigosRecuperacao> codigoExistente =
                codigosRecuperacaoRepository
                        .findTopByUsuarioAndUsadoFalseOrderByCriadoEmDesc(usuario);

        if (codigoExistente.isPresent()) {

            CodigosRecuperacao ultimoCodigo = codigoExistente.get();

            LocalDateTime limiteReenvio =
                    ultimoCodigo.getCriadoEm().plusSeconds(60);

            if (LocalDateTime.now().isBefore(limiteReenvio)) {
                return "Aguarde 60 segundos para solicitar outro código";
            }
        }

        SecureRandom random = new SecureRandom();

        int numero = random.nextInt(1000000);

        String codigoGerado = String.format("%06d", numero);

        CodigosRecuperacao codigoRecuperacao =
                new CodigosRecuperacao();

        codigoRecuperacao.setUsuario(usuario);
        codigoRecuperacao.setCodigo(codigoGerado);

        codigosRecuperacaoRepository.save(codigoRecuperacao);

        emailService.enviarCodigoRecuperacao(
                usuario.getEmail(),
                codigoGerado
        );

        return "Código de recuperação enviado com sucesso";
    }

    // =============================================
    // VALIDAR CÓDIGO DE RECUPERAÇÃO
    // =============================================

    public String validarCodigo(ValidarCodigoRequest request) {

        Optional<Usuario> usuarioOptional =
                usuarioRepository.findByEmail(request.getEmailCod());

        if (usuarioOptional.isEmpty()) {
            return "E-mail não cadastrado";
        }

        Usuario usuario = usuarioOptional.get();

        Optional<CodigosRecuperacao> codigoOptional =
                codigosRecuperacaoRepository.findByUsuarioAndCodigo(
                        usuario,
                        request.getCodigo()
                );

        if (codigoOptional.isEmpty()) {
            return "Código inválido";
        }

        CodigosRecuperacao codigoRecuperacao = codigoOptional.get();

        if (codigoRecuperacao.isUsado()) {
            return "Código já utilizado";
        }

        if (LocalDateTime.now().isAfter(codigoRecuperacao.getExpiraEm())) {
            return "Código expirado";
        }

        return "Código validado";
    }

    // =============================================
    // REDEFINIR SENHA
    // =============================================

    public String criarNovaSenha(RedefinirSenhaRequest request) {

        Optional<Usuario> usuarioOptional =
                usuarioRepository.findByEmail(request.getEmailRed());

        if (usuarioOptional.isEmpty()) {
            return "E-mail não cadastrado";
        }

        Usuario usuario = usuarioOptional.get();

        Optional<CodigosRecuperacao> codigoOptional =
                codigosRecuperacaoRepository.findByUsuarioAndCodigo(
                        usuario,
                        request.getCodigoRed()
                );

        if (codigoOptional.isEmpty()) {
            return "Código inválido";
        }

        CodigosRecuperacao codigoRecuperacao = codigoOptional.get();

        if (codigoRecuperacao.isUsado()) {
            return "Código já utilizado";
        }

        if (LocalDateTime.now().isAfter(codigoRecuperacao.getExpiraEm())) {
            return "Código expirado";
        }

        Optional<CredencialEmail> credencialOptional =
                credencialEmailRepository.findByUsuario(usuario);

        if (credencialOptional.isEmpty()) {
            return "Credencial não encontrada";
        }

        CredencialEmail credencial = credencialOptional.get();

        String novaSenhaHash =
                passwordEncoder.encode(request.getNovaSenha());

        credencial.setSenhaHash(novaSenhaHash);

        credencialEmailRepository.save(credencial);

        codigoRecuperacao.setUsado(true);

        codigosRecuperacaoRepository.save(codigoRecuperacao);

        return "Senha redefinida com sucesso";
    }

    // =============================================
    // REGISTRAR DENÚNCIA
    // =============================================

    
public Long criarDenunciaComId(DenunciasRequest request) {

    // Recupera a autenticação validada pelo Spring Security
    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    if (authentication == null ||
            !authentication.isAuthenticated()) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Usuário não autenticado"
        );
    }

    // O subject do JWT contém o e-mail do usuário
    String emailUsuario = authentication.getName();

    // Procura o usuário autenticado no banco de dados
    Usuario usuario = usuarioRepository
            .findByEmail(emailUsuario)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não encontrado"
            ));

    // Verifica se a conta está ativa
    if ("excluido".equalsIgnoreCase(usuario.getStatusConta())) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Conta desativada"
        );
    }

    // Verifica se os dados obrigatórios foram preenchidos
    if (request.getTipoViolencia() == null ||
            request.getTipoViolencia().isBlank() ||
            request.getRelatoViolencia() == null ||
            request.getRelatoViolencia().isBlank()) {

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Tipo de violência e relato são obrigatórios"
        );
    }

    // Cria a denúncia vinculada ao usuário autenticado
    Denuncias denuncia = new Denuncias();

    denuncia.setUsuario(usuario);
    denuncia.setTipoViolencia(request.getTipoViolencia());
    denuncia.setRelato(request.getRelatoViolencia());

    // Salva no PostgreSQL
    Denuncias denunciaSalva = denunciasRepository.save(denuncia);
    return denunciaSalva.getId();

    }

    public String realizarDenuncia(DenunciasRequest request) {

        criarDenunciaComId(request);

        return "Denúncia salva com sucesso";
    }

}
