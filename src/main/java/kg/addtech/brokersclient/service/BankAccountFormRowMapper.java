package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.form.BankAccountForm;
import kg.addtech.brokersclient.util.MoneyValue;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Маппер для преобразования строк ResultSet в объекты {@link BankAccountForm}.
 * Используется для получения данных о банковских счетах из SQL-запросов.
 */
public class BankAccountFormRowMapper implements RowMapper<BankAccountForm> {

    /**
     * Преобразует строку результата SQL-запроса в форму банковского счёта.
     *
     * @param rs     результат запроса
     * @param rowNum номер строки
     * @return форма банковского счёта с валютой, суммой, доступной и заблокированной суммами
     * @throws SQLException если произошла ошибка при чтении данных
     */
    @Override
    public BankAccountForm mapRow(ResultSet rs, int rowNum) throws SQLException {
        BankAccountForm bankAccountForm = new BankAccountForm();
        bankAccountForm.setCurrency(new CommonReference().setCode(String.valueOf(rs.getLong("currency_id"))));

        bankAccountForm.setSum(MoneyValue.formatDisplay(rs.getBigDecimal("sum")));
        bankAccountForm.setAvailableSum(MoneyValue.formatDisplay(rs.getBigDecimal("availableSum")));
        bankAccountForm.setBlockedSum(MoneyValue.formatDisplay(rs.getBigDecimal("blockedSum")));
        return bankAccountForm;
    }
}
