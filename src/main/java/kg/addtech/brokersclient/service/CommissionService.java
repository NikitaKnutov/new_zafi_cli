package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.entity.Commission;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.form.CommissionForm;
import kg.addtech.brokersclient.repository.CommissionRepository;
import kg.addtech.brokersclient.entity.projection.BrokerCommissionView;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Сервис для управления комиссиями.
 * Обеспечивает создание комиссий для выводов и получение списка комиссий брокера.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CommissionService {

    CommissionRepository commissionRepository;

    /**
     * Создаёт комиссии для указанного вывода средств.
     *
     * @param output          вывод средств, к которому привязываются комиссии
     * @param commissionForms список форм с данными о комиссиях
     */
    public void create(Output output, List<CommissionForm> commissionForms) {
        List<Commission> commissions = commissionForms.stream()
                .filter(x -> Objects.nonNull(x.getType()) && Objects.nonNull(x.getPercent()))
                .map(x -> Commission.builder()
                        .type(x.getType())
                        .percent(x.getPercent())
                        .commissionSum(x.getCommissionSumAmount())
                        .comment(x.getComment())
                        .brokersCommission(x.getBrokersCommission())
                        .output(output)
                        .actionType(output.getType())
                        .currency(output.getCurrency())
                        .build())
                .collect(Collectors.toList());
        commissionRepository.saveAll(commissions);
    }

    /**
     * Возвращает список всех комиссий брокера.
     *
     * @return список проекций комиссий брокера
     */
    @Transactional(readOnly = true)
    public List<BrokerCommissionView> getAllBrokerCommissions() {
        return commissionRepository.findAllBrokerCommissions();
    }
}
