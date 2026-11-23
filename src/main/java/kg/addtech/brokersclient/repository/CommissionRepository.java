package kg.addtech.brokersclient.repository;

import kg.addtech.brokersclient.entity.Commission;
import kg.addtech.brokersclient.entity.projection.BrokerCommissionView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CommissionRepository extends JpaRepository<Commission, Long> {

    @Query(value =
            "SELECT br.bank_name AS bankName, " +
            "       NULLIF(TRIM(CONCAT(COALESCE(cr.address_crypto, ''), ' ', COALESCE(cr.comment, ''))), '') AS address, " +
            "       curr.title AS currencyTitle, " +
            "       ABS(SUM(CASE WHEN t.code = '1' THEN c.commission_sum ELSE 0 END) - " +
            "           SUM(CASE WHEN t.code = '2' THEN c.commission_sum ELSE 0 END)) AS amount " +
            "FROM commission c " +
            "JOIN output o ON o.id = c.output_id " +
            "JOIN ref_common_reference t ON t.id = c.type_id " +
            "JOIN ref_common_reference s ON s.id = o.status_id " +
            "JOIN ref_common_reference curr ON curr.id = o.currency_id " +
            "LEFT JOIN bank_requisites br ON br.id = o.broker_bank_requisites " +
            "LEFT JOIN crypto_requisites cr ON cr.id = o.broker_purse_requisites " +
            "WHERE s.code = 'EXECUTED' AND c.brokers_commission = true " +
            "GROUP BY br.id, br.bank_name, cr.id, cr.address_crypto, cr.comment, curr.id, curr.title",
            nativeQuery = true)
    List<BrokerCommissionView> findAllBrokerCommissions();
}
