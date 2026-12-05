package web.financialmanagement.controller;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import web.financialmanagement.core.web.notification.NotificacaoSweetAlert2;
import web.financialmanagement.core.web.notification.TipoNotificacaoSweetAlert2;
import web.financialmanagement.dto.user.UserCreateRequest;
import web.financialmanagement.model.UserRole;
import web.financialmanagement.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import web.financialmanagement.core.web.pagination.PageWrapper;
import web.financialmanagement.dto.user.UserSearchRequest;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;


@Controller
@RequestMapping("/users")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String search(
        UserSearchRequest request,
        Model model,
        @PageableDefault(size = 7)
        @SortDefault(sort = "name", direction = Sort.Direction.ASC)
        Pageable pageable,
        HttpServletRequest httpRequest,
        HtmxRequest htmxRequest
    ) {
        var page = userService.search(request, pageable);

        model.addAttribute("page", new PageWrapper<>(page, httpRequest));
        model.addAttribute("roles", UserRole.values());
        model.addAttribute("userSearchRequest", request);

        return htmxRequest.isHtmxRequest() 
        ? "users/list :: conteudo" : "users/list";
    }
    

    @GetMapping("/new")
    public String openCreateForm(UserCreateRequest request, Model model, HtmxRequest htmxRequest) {
        model.addAttribute("roles", UserRole.values());

        return htmxRequest.isHtmxRequest() ? "users/create :: formulario" : "users/create";
    }

    @PostMapping
    public String create(@Valid UserCreateRequest request,
                         BindingResult result,
                         Model model,
                         RedirectAttributes attributes,
                         HtmxRequest htmxRequest) {
        if (result.hasErrors()) {
            logger.info("Invalid user: {}", result.getFieldErrors());
            model.addAttribute("roles", UserRole.values());
            return htmxRequest.isHtmxRequest() ? "users/create :: formulario" : "users/create";
        }

        userService.save(request);
        attributes.addFlashAttribute("notificacaoSA2",
                new NotificacaoSweetAlert2("Usuário cadastrado com sucesso", TipoNotificacaoSweetAlert2.SUCCESS));

        return "redirect:htmx:location:/users/new";
    }

    @DeleteMapping("/{id}")
    public String deactivate(
            @PathVariable Long id,
            RedirectAttributes attributes) {

        boolean deactivated = userService.deactivate(id);

        if (deactivated) {
            attributes.addFlashAttribute(
                "notificacaoSA2",
                new NotificacaoSweetAlert2(
                    "Usuário desativado com sucesso",
                    TipoNotificacaoSweetAlert2.SUCCESS
                )
            );
        } else {
            attributes.addFlashAttribute(
                "notificacaoSA2",
                new NotificacaoSweetAlert2(
                    "Você não pode desativar sua própria conta",
                    TipoNotificacaoSweetAlert2.WARNING
                )
            );
        }

        return "redirect:htmx:location:/users";
    }

    @PutMapping("/{id}/activate")
    public String activate(
            @PathVariable Long id,
            RedirectAttributes attributes) {

        userService.activate(id);

        attributes.addFlashAttribute(
            "notificacaoSA2",
            new NotificacaoSweetAlert2(
                "Usuário reativado com sucesso",
                TipoNotificacaoSweetAlert2.SUCCESS
            )
        );

        return "redirect:htmx:location:/users";
    }
}
