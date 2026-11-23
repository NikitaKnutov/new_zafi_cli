package kg.addtech.brokersclient.controller.web.inputoutput;

import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.form.inputoutput.EditCryptoInputForm;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.inputoutput.CryptoInputService;
import kg.addtech.brokersclient.table.inputoutput.CryptoInputTableBuilder;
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

class CryptoInputControllerTest {

    private final CryptoInputService service = mock(CryptoInputService.class);
    private final CryptoInputController controller = new CryptoInputController(
            service,
            mock(CryptoInputTableBuilder.class),
            mock(HistoryService.class),
            mock(EmployeeService.class)
    );

    @Test
    void executePost_shouldSaveFormBeforeExecutingCryptoInput() throws Exception {
        Method method = CryptoInputController.class.getMethod("execute", EditCryptoInputForm.class, Input.class);
        PostMapping postMapping = method.getAnnotation(PostMapping.class);
        EditCryptoInputForm form = new EditCryptoInputForm();
        Input entity = new Input();
        when(service.edit(form, entity)).thenReturn(entity);

        ModelAndView modelAndView = (ModelAndView) method.invoke(controller, form, entity);

        assertThat(postMapping).isNotNull();
        assertThat(postMapping.value()).contains("/execute");
        assertThat(modelAndView.getView()).isInstanceOf(RedirectView.class);
        assertThat(((RedirectView) modelAndView.getView()).getUrl()).isEqualTo("/crypto/input/executed");
        InOrder inOrder = inOrder(service);
        inOrder.verify(service).edit(form, entity);
        inOrder.verify(service).execute(entity);
    }
}
