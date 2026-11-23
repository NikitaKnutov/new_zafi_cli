package kg.addtech.brokersclient.enumerated;

import lombok.Getter;

@Getter
public enum ActionType {

    INPUT("Ввод", "/input/view?id="),
    CRYPTO_INPUT("Ввод - Крипто", "/crypto/input/view?id="),
    OUTPUT("Вывод", "/output/view?id="),
    CRYPTO_OUTPUT("Вывод - Крипто", "/crypto/output/view?id="),
    CONVERSION("Конвертация", "/conversion/view?id="),
    CRYPTO_CONVERSION("Конвертация - Крипто", "/conversion/view?id="),
    DISTILLATION_BANK("Перегонка", null),
    DISTILLATION_CRYPTO("Перегонка - Крипто", null);

    private final String title;
    private final String actionView;


    ActionType(String s, String actionView) {
        this.title = s;
        this.actionView = actionView;
    }
}
