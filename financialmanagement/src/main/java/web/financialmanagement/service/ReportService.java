package web.financialmanagement.service;

import net.sf.jasperreports.engine.JRParameter;
import org.springframework.stereotype.Service;
import web.financialmanagement.core.report.JaspersoftUtil;
import web.financialmanagement.dto.transaction.MonthOption;
import web.financialmanagement.model.User;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class ReportService {
    private static final String MONTHLY_REPORT = "/reports/MonthlyReport.jasper";

    private final JaspersoftUtil jaspersoftUtil;
    private final UserService userService;

    public ReportService(JaspersoftUtil jaspersoftUtil, UserService userService) {
        this.jaspersoftUtil = jaspersoftUtil;
        this.userService = userService;
    }

    public byte[] generateMonthlyReport(int month, int year) {
        User user = userService.findCurrentUser();

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("USER_ID", user.getId());
        parameters.put("MONTH", month);
        parameters.put("YEAR", year);
        parameters.put("PERIOD", MonthOption.nameOf(month) + " de " + year);
        parameters.put("USER_NAME", user.getEmail());
        parameters.put(JRParameter.REPORT_LOCALE, Locale.of("pt", "BR"));

        return jaspersoftUtil.gerarRelatorio(MONTHLY_REPORT, parameters);
    }
}
