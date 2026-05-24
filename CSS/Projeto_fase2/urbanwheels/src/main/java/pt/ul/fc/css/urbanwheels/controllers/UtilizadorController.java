package pt.ul.fc.css.urbanwheels.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.TodosUtilizadoresDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.UserLogin;
import pt.ul.fc.css.urbanwheels.exceptions.validators.MesValido;
import pt.ul.fc.css.urbanwheels.services.UtilizadorService;

/**
 * @author Gabriel 
 * @version 1.0
 * Controlador responsável pela gestão de utilizadores da aplicação UrbanWheels.
 *
 * <p>Este controlador expõe endpoints REST para operações relacionadas com
 * clientes e administradores, incluindo criação, consulta detalhada e obtenção
 * de estatísticas (como utilizadores com mais viagens ou mais manutenções num
 * determinado mês).</p>
 *
 * <p>A documentação completa e individual de cada endpoint é fornecida pelas
 * anotações OpenAPI/Swagger aplicadas aos métodos, incluindo descrição,
 * parâmetros, exemplos e códigos de resposta.</p>
 *
 * <p>A classe utiliza {@code @Validated} para ativar validações personalizadas,
 * como a anotação {@code @MesValido}, que valida parâmetros de rota antes da
 * execução dos métodos.</p>
 *
 * <p>Este controlador atua apenas como camada de entrada, delegando toda a
 * lógica de negócio ao {@link pt.ul.fc.css.urbanwheels.services.UtilizadorService}.</p>
 */




@RestController
@RequestMapping("/api/users")
@Validated
@Tag(name = "Utilizadores", description = "Gerenciamento de utilizadores")
public class UtilizadorController {

@Autowired    
private UtilizadorService utilizadorService;



@PostMapping("/addCliente")
@Operation(
    summary = "Adicionar um cliente",
    description = "Cria um novo cliente no sistema com nome, email, password e tipo de subscrição.",
    responses = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Cliente criado com sucesso"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Erro de validação ou dados incorretos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email já existe no sistema")
    }
) 
 public ResponseEntity<ClienteDTO.GetClienteDTO> criarCliente(@Valid @RequestBody ClienteDTO.CriarClienteDTO dto ) {
        ClienteDTO.GetClienteDTO user = utilizadorService.adduser(dto);
        return ResponseEntity.ok(user);
    }



@PostMapping("/addAdministrador")
@Operation(
    summary = "Adicionar um administrador",
    description = "Cria um novo administrador no sistema com nome, email, password",
    responses = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Cliente criado com sucesso"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Erro de validação ou dados incorretos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email já existe no sistema")
    }
)
 public ResponseEntity<AdministradorDTO.GetAdministradorDTO> criarAdministrador(@Valid @RequestBody AdministradorDTO.CriarAdministradorDTO dto ) {
        AdministradorDTO.GetAdministradorDTO adm = utilizadorService.adduser(dto);
        return ResponseEntity.ok(adm);
    }

@GetMapping("/detalhes/{id}")
@Operation(
    summary = "Obter detalhes de um utilizador",
    description = "Retorna um JASON com detalhes de um utilizador tanto clinet como administrador",

responses = {
@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "JSON com detalhes do cliente"),
@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "O id do cliente não existe")
}
)
public ResponseEntity<?> detalhes(@PathVariable Long id) {
    Object dto = utilizadorService.getDetalhes(id);
    return ResponseEntity.ok(dto);
}

@GetMapping("/todos")
@Operation(
    summary = "Obter todos os utilizadores",
    description = "Retorna duas listas: uma com todos os clientes e outra com todos os administradores.",

responses = {
@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Listas retornadas com sucesso")}
)

public ResponseEntity<TodosUtilizadoresDTO> obterTodos() {
    return ResponseEntity.ok(utilizadorService.getTodos());
}


@GetMapping("/mais-viagens/{mes}")
    @Operation(
        summary = "Obter clientes com mais viagens no mês",
        description = "Retorna os clientes que realizaram mais viagens em um determinado mês (1-12)",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Clientes retornados com sucesso"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Mês inválido (deve estar entre 1 e 12)")
        }
    )
    public ResponseEntity<?> clientesMaisViagens(
            @PathVariable @MesValido Integer mes
    ) {
        return ResponseEntity.ok(utilizadorService.clientesComMaisViagens(mes));
    }


@GetMapping("/mais-manotencoes/{mes}")
    @Operation(
        summary = "Obter administradores com mais manotencões no mês",
        description = "Retorna os administradores que realizaram mais manotencoes em um determinado mês (1-12)",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "administradores retornados com sucesso"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Mês inválido (deve estar entre 1 e 12)")
        }
    )
    public ResponseEntity<?> administradoresMaisManotencoes(
            @PathVariable @MesValido Integer mes
    ) {
        return ResponseEntity.ok(utilizadorService.AdminComMaisManotencoes(mes));
    }


    @PostMapping("/login")
    @Operation(
        summary = "Login de utilizador",
        description = "Autentica um utilizador através do email e password"
    )
public ResponseEntity<?> login(@Valid @RequestBody UserLogin.LoginUserDTO dto) {
    var resposta = utilizadorService.loginUser(dto);
    return ResponseEntity.ok(resposta);
}

}


