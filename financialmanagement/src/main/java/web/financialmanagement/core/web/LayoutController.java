package web.financialmanagement.core.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LayoutController {
    @GetMapping("/layout/header-atualizado")
    public String updatedHeader() {
        return "layout/fragments/header :: usuariologinlogout";
    }

    @GetMapping("/layout/menu-atualizado")
    public String updatedMenu() {
        return "layout/fragments/menu :: menu";
    }
}
