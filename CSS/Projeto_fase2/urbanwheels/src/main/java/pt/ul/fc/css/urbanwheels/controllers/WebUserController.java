package pt.ul.fc.css.urbanwheels.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.autoconfigure.web.ServerProperties.Reactive.Session;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.AdministradorDetalhesDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.CriarAdministradorDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.GetAdministradorDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO.ClienteDetalhesDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO.GetClienteDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.TodosUtilizadoresDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.UserLogin.LoginUserDTO;
import pt.ul.fc.css.urbanwheels.utils.SessionUtils;
import pt.ul.fc.css.urbanwheels.utils.LoggerUser;


@Controller
@RequestMapping("/web/users/")
public class WebUserController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String API_URL_USER = "http://localhost:8080/api/users";
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @GetMapping("/clientes/criar")
    public String mostrarFormularioCriarCliente(Model model) {
        return "criar-cliente";

    }
    @GetMapping("/login")
    public String mostrarLogin(HttpSession session) {
        LoggerUser user = SessionUtils.isLog(session);
        if(user != null) {
            return user.routeUser();
        }
        return "login";
    }

    @PostMapping("/clientes/criar")
    public String criarCliente(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String password2,
            @RequestParam String tipoSubscricao,
            Model model,
            RedirectAttributes redirectAttributes,
            HttpSession session
    ) {
        if(!password.equals(password2)) {
            model.addAttribute("msgError", "Passwords diferentes");
            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            model.addAttribute("tipoSubscricao", tipoSubscricao);
            return "criar-cliente";
        }
        ClienteDTO.CriarClienteDTO dto =
                new ClienteDTO.CriarClienteDTO(nome, email, password,
                        Enum.valueOf(pt.ul.fc.css.urbanwheels.entities.TipoSubscricao.class, tipoSubscricao));

        try {
            ClienteDTO.GetClienteDTO novoCliente = restTemplate.postForObject(
                API_URL_USER + "/addCliente", 
                dto, 
                ClienteDTO.GetClienteDTO.class
            );
            redirectAttributes.addFlashAttribute("msgSuccess", "Cliente criado com sucesso!");
            LoggerUser cliente = SessionUtils.createSession(session, "cliente", novoCliente);
            //session.setAttribute("cliente", novoCliente);
            System.out.println(cliente.getCliente().nome());
            return cliente.routeUser(); 

        } catch (HttpClientErrorException e) {
            String rawJson = e.getResponseBodyAsString();
            String mensagemTratada;

            try {
                JsonNode root = objectMapper.readTree(rawJson);
                if (root.has("message")) {
                    mensagemTratada = root.get("message").asText();
                } else {
                    mensagemTratada = "Erro desconhecido na API.";
                }
            } catch (Exception jsonException) {
                mensagemTratada = "Erro ao processar resposta: " + rawJson;
            }

            model.addAttribute("msgError", mensagemTratada);
            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            model.addAttribute("tipoSubscricao", tipoSubscricao);

            return "criar-cliente";
            
        } catch (Exception e) {
            model.addAttribute("msgError", "Erro de sistema: " + e.getMessage());
            return "criar-cliente";
        }
    }


  

    @GetMapping("/clientes")
    public String listarClientes(Model model) {
        try {
            TodosUtilizadoresDTO response = restTemplate.getForObject(API_URL_USER + "/todos", TodosUtilizadoresDTO.class);

            if (response != null) {
     
                model.addAttribute("listaClientes", response.clientes());
            }
        } catch (Exception e) {
            model.addAttribute("msgError", "Erro ao carregar clientes: " + e.getMessage());
        }
        return "listar-clientes";
    }

  @GetMapping("/administradores")
    public String listarAdministradores(Model model) {
        try {
            TodosUtilizadoresDTO response = restTemplate.getForObject(API_URL_USER + "/todos", TodosUtilizadoresDTO.class);
            
            if (response != null) {
                
                model.addAttribute("listaAdmins", response.administradores());
            }
        } catch (Exception e) {
            model.addAttribute("msgError", "Erro ao carregar administradores: " + e.getMessage());
        }
        return "listar-administradores";
    }

 @GetMapping("/clientes/detalhes/{id}")
public String detalhesCliente(@PathVariable Long id, Model model, HttpSession session) {
    
    Object adminSessao = session.getAttribute("admin");
    Object clienteSessao = session.getAttribute("cliente");
    
    if (adminSessao == null) {
        if (clienteSessao == null) {
            return "redirect:/web/users/login"; 
        }
        GetClienteDTO clienteLogado = (GetClienteDTO) clienteSessao;
        
        if (!clienteLogado.id().equals(id)) {
            model.addAttribute("msgError", "Acesso negado. Redirecionado para o seu perfil.");
            return "redirect:/web/users/clientes/detalhes/" + clienteLogado.id();
        }
    }

    try {
      
        String url = API_URL_USER + "/detalhes/" + id;
        ClienteDetalhesDTO cliente = restTemplate.getForObject(url, ClienteDetalhesDTO.class);
        model.addAttribute("cliente", cliente);

        boolean temViagemEmCurso = false;
        if (cliente.historico() != null) {
            temViagemEmCurso = cliente.historico().stream()
                    .anyMatch(v -> v.dataFim() == null);
        }
        model.addAttribute("temViagemEmCurso", temViagemEmCurso);
        
       
        String urlEstacoes = "http://localhost:8080/api/estacoes";
        EstacaoDto[] estacoes = restTemplate.getForObject(urlEstacoes, EstacaoDto[].class);
        model.addAttribute("estacoes", estacoes);
        
    } catch (Exception e) {
        model.addAttribute("msgError", "Erro ao carregar detalhes: " + e.getMessage());
    }
    
    return "detalhes-cliente";
}


    @PostMapping("/login")
    public String processarLogin(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model
    ) {

        
      
        LoginUserDTO loginDto = new LoginUserDTO(email, password);

        try {

            String responseJson = restTemplate.postForObject(API_URL_USER + "/login", loginDto, String.class);

            JsonNode root = objectMapper.readTree(responseJson);
            String tipoUsuario = "";
            
            if (root.has("tipo")) {
                tipoUsuario = root.get("tipo").asText(); 
            }

            if (tipoUsuario.equalsIgnoreCase("cliente")) {
                ClienteDTO.GetClienteDTO cliente = objectMapper.treeToValue(root, ClienteDTO.GetClienteDTO.class);
               return SessionUtils.createSession(session, "cliente", cliente).routeUser();
                //session.setAttribute("cliente", cliente);
                //return "redirect:/web/users/clientes/detalhes/" + cliente.id();

            } else if (tipoUsuario.equalsIgnoreCase("admin") || tipoUsuario.equalsIgnoreCase("administrador")) {
                GetAdministradorDTO admin = objectMapper.treeToValue(root, GetAdministradorDTO.class);
                return SessionUtils.createSession(session,"admin", admin).routeUser();
                // session.setAttribute("admin", admin);
                //return
                // .0 "redirect:/web/users/administradores/detalhes/" + admin.id();
            }
            model.addAttribute("msgError", "Tipo de utilizador desconhecido.");
            return "login";

        } catch (HttpClientErrorException e) {
            String rawJson = e.getResponseBodyAsString();
            
           try {
                JsonNode erroNode = objectMapper.readTree(rawJson);
                int statusCode = e.getStatusCode().value();

                if (statusCode == 400 && erroNode.has("messages")) {

                    JsonNode messages = erroNode.get("messages");
                    Map<String, String> errosMap = new HashMap<>();

                    if (messages.has("email")) errosMap.put("email", messages.get("email").asText());
                    if (messages.has("password")) errosMap.put("password", messages.get("password").asText());

                    model.addAttribute("erros", errosMap);
                } 
                
                else if (statusCode == 401) {
                    String msg = "";
                    if (erroNode.has("erro")) msg = erroNode.get("erro").asText();
                    else if (erroNode.has("error")) msg = erroNode.get("error").asText();
                    else if (erroNode.has("message")) msg = erroNode.get("message").asText();
                    else msg = "Email ou password inválidos.";

                    model.addAttribute("msgError", msg);
                }

                else {
                    model.addAttribute("msgError", "Erro no login: " + e.getStatusText());
                }

            } catch (Exception jsonEx) {
                model.addAttribute("msgError", "Erro ao processar resposta do servidor.");
            }
            model.addAttribute("email", email);
            return "login";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("msgError", "Erro de sistema: " + e.getMessage());
            return "login";
        }
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/administradores/detalhes/{id}")
public String detalhesAdmin(@PathVariable Long id, Model model, HttpSession session) {
    try {
        String url = API_URL_USER + "/detalhes/" + id;
        AdministradorDetalhesDTO admin = restTemplate.getForObject(url, AdministradorDetalhesDTO.class);
        LoggerUser user = SessionUtils.isLog(session);
        if(user == null) {
            model.addAttribute("adminLogadoId", null);
            return "redirect:/web/users/login";
        }
    
    if (user.isAdm()) {
        model.addAttribute("adminLogadoId", user.getAdin().id());
    } else {
        model.addAttribute("adminLogadoId", null);
        return user.routeUser();
    }
        
        model.addAttribute("admin", admin);

    } catch (Exception e) {
        model.addAttribute("msgError", "Erro ao carregar detalhes do administrador: " + e.getMessage());
    }
    
    return "detalhes-administrador";
}


@GetMapping("/administradores/criar")
    public String mostrarFormularioCriarAdmin(Model model, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/web/users/login";
        }
        return "criar-administrador";
    }

    @PostMapping("/administradores/criar")
    public String criarAdministrador(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String password2,
            Model model,
            RedirectAttributes redirectAttributes,
            HttpSession session
    ) {
        
        if (session.getAttribute("admin") == null) {
            return "redirect:/web/users/login";
        }

        if(!password.equals(password2)) {
            model.addAttribute("msgError", "Passwords estão diferentes");
            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            return "criar-administrador";
        }

        
        CriarAdministradorDTO dto = new CriarAdministradorDTO(nome, email, password);

        try {

            restTemplate.postForObject(
                API_URL_USER + "/addAdministrador", 
                dto, 
                GetAdministradorDTO.class
            );

            redirectAttributes.addFlashAttribute("msgSuccess", "Novo Administrador registado com sucesso!");
            return "redirect:/web/users/administradores";

        } catch (HttpClientErrorException e) {
            String rawJson = e.getResponseBodyAsString();
            String mensagemTratada;

            try {
                JsonNode root = objectMapper.readTree(rawJson);
               
                if (root.has("message")) {
                    mensagemTratada = root.get("message").asText();
                } else if (root.has("error")) {
                    mensagemTratada = root.get("error").asText();
                } else {
                    mensagemTratada = "Erro na API: " + e.getStatusCode();
                }
            } catch (Exception jsonException) {
                mensagemTratada = "Erro ao processar resposta: " + rawJson;
            }

            model.addAttribute("msgError", mensagemTratada);
            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            return "criar-administrador";

        } catch (Exception e) {
            model.addAttribute("msgError", "Erro de sistema: " + e.getMessage());
            return "criar-administrador";
        }
    }

}
