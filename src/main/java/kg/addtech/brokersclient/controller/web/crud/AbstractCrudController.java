package kg.addtech.brokersclient.controller.web.crud;

import kg.addtech.brokersclient.entity.base.BaseEntity;
import kg.addtech.brokersclient.service.crud.FormCrudService;

import jakarta.validation.constraints.NotNull;

public abstract class AbstractCrudController<F, E extends BaseEntity> implements CrudController {

    protected final FormCrudService<F, E> service;

    public AbstractCrudController(
            @NotNull FormCrudService<F, E> service
    ) {
        this.service = service;
    }

}
