package com.example.temperocaseiroapi.controller;

import com.example.temperocaseiroapi.dto.CadastroRequest;
import com.example.temperocaseiroapi.dto.LoginRequest;
import com.example.temperocaseiroapi.dto.ExcluirContaRequest;
import com.example.temperocaseiroapi.dto.RecEmailRequest;
import com.example.temperocaseiroapi.service.AuthService;
import com.example.temperocaseiroapi.dto.ValidarCodigoRequest;
import com.example.temperocaseiroapi.dto.RedefinirSenhaRequest;
import com.example.temperocaseiroapi.dto.DenunciasRequest;
import com.example.temperocaseiroapi.dto.LoginResponse;
import com.example.temperocaseiroapi.dto.DenunciaCriadaResponse;
import com.example.temperocaseiroapi.service.AnexoDenunciaService;
import org.springframework.web.multipart.MultipartFile;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController // indica que a classe recebe requisções HTTP e returna respostas
@RequestMapping("/auth") // tudo dentro dessa classe começa com /auth
public class AuthController {

    private final AuthService authService;
    private final AnexoDenunciaService anexoDenunciaService;

    public AuthController(
        AuthService authService,
        AnexoDenunciaService anexoDenunciaService) {

        this.authService = authService;
        this.anexoDenunciaService = anexoDenunciaService;
    }

    @PostMapping("/cadastro") // cria a rota POST/auth/cadastro 
    public ResponseEntity<String> cadastrar(@RequestBody CadastroRequest request) { // recebe o JSON enviado para a API e transforma 
        // ... em um objeto do tipo CadastroRequest
        String resposta = authService.cadastrarUsuario(request); // passa os dados recebidos pro service que fará o real ação de cadastro 
        return ResponseEntity.ok(resposta);
    }
    
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

        LoginResponse resposta2 = authService.loginComToken(request);
        return ResponseEntity.ok(resposta2);
    }


    @PostMapping("/excluir")
    public ResponseEntity<String> excluir(@RequestBody ExcluirContaRequest request) {
        String resposta3 = authService.excluirUsuario(request);
        return ResponseEntity.ok(resposta3);
    }

    @PostMapping("/recuperar")
    public ResponseEntity<String> recuperar(@RequestBody RecEmailRequest request) {
        String resposta4 = authService.gerarCodigo(request);
        return ResponseEntity.ok(resposta4);
    }

    @PostMapping("/validar")
    public ResponseEntity<String> validar(@RequestBody ValidarCodigoRequest request) {
        String resposta5 = authService.validarCodigo(request);
        return ResponseEntity.ok(resposta5);
    }

    @PostMapping("/alterar") 
    public ResponseEntity<String> alterar(@RequestBody RedefinirSenhaRequest request) {
        String resposta6 = authService.criarNovaSenha(request);
        return ResponseEntity.ok(resposta6);
    }

    @PostMapping("/denuncia")
    public ResponseEntity<String> denuncia(@RequestBody DenunciasRequest request) {
        String resposta7 = authService.realizarDenuncia(request); 
        return ResponseEntity.ok(resposta7);

    }

    @PostMapping("/denuncia/criar")
    public ResponseEntity<DenunciaCriadaResponse> criarDenuncia(
        @RequestBody DenunciasRequest request) {

        Long id = authService.criarDenunciaComId(request);

        DenunciaCriadaResponse resposta = new DenunciaCriadaResponse(
                id,
                "Denúncia salva com sucesso"
            );

        return ResponseEntity.ok(resposta);
    }

    @PostMapping(
        value = "/denuncia/{id}/anexos",
        consumes = "multipart/form-data"
    )
    public ResponseEntity<String> enviarAnexo(
        @PathVariable Long id,
        @RequestParam("arquivo") MultipartFile arquivo) {

        Long anexoId = anexoDenunciaService.salvarAnexo(id, arquivo);

        return ResponseEntity.ok("Anexo salvo com sucesso. ID: " + anexoId
    );
   }
}