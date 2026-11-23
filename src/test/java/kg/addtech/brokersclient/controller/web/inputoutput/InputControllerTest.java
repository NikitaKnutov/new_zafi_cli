package kg.addtech.brokersclient.controller.web.inputoutput;

import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.form.inputoutput.EditInputForm;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.inputoutput.InputService;
import kg.addtech.brokersclient.table.inputoutput.InputTableBuilder;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class InputControllerTest {

    private final InputService service = mock(InputService.class);
    private final InputController controller = new InputController(
            service,
            mock(InputTableBuilder.class),
            mock(HistoryService.class),
            mock(EmployeeService.class)
    );

    @Test
    void executePost_shouldSaveFormBeforeExecutingInput() throws Exception {
        Method method = InputController.class.getMethod("execute", EditInputForm.class, Input.class);
        PostMapping postMapping = method.getAnnotation(PostMapping.class);
        EditInputForm form = new EditInputForm();
        Input entity = new Input();
        when(service.edit(form, entity)).thenReturn(entity);

        ModelAndView modelAndView = (ModelAndView) method.invoke(controller, form, entity);

        assertThat(postMapping).isNotNull();
        assertThat(postMapping.value()).contains("/execute");
        assertThat(modelAndView.getView()).isInstanceOf(RedirectView.class);
        assertThat(((RedirectView) modelAndView.getView()).getUrl()).isEqualTo("/input/executed");
        InOrder inOrder = inOrder(service);
        inOrder.verify(service).edit(form, entity);
        inOrder.verify(service).execute(entity);
    }
}
