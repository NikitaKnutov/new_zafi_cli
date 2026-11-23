package kg.addtech.brokersclient.controller.web;

import kg.addtech.brokersclient.controller.web.crud.CrudController;
import kg.addtech.brokersclient.entity.projection.BrokerCommissionView;
import kg.addtech.brokersclient.service.CommissionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/commissions")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CommissionsController implements CrudController {

    CommissionService commissionService;

    @GetMapping
    public ModelAndView get() {
        List<BrokerCommissionView> commissions = commissionService.getAllBrokerCommissions();
        return new ModelAndView(String.format("/commissions/%s", "index"))
                .addObject("commissions", commissions);
    }

    @Override
    public String templates() {
        return "/commissions";
    }

    @Override
    public String url() {
        return "/commissions";
    }
}
