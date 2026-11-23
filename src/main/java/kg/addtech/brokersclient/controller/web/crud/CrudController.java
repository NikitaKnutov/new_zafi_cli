package kg.addtech.brokersclient.controller.web.crud;


import jakarta.validation.constraints.NotNull;

public interface CrudController {

    @NotNull
    String templates();

    @NotNull
    String url();

}
