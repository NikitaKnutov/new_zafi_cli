package kg.addtech.brokersclient.repository;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.entity.History;
import kg.addtech.brokersclient.entity.QHistory;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.enumerated.ConversionType;
import kg.addtech.brokersclient.enumerated.HistoryStatus;
import kg.addtech.brokersclient.form.BankAccountForm;
import kg.addtech.brokersclient.form.requisites.DetailsAccountForm;
import kg.addtech.brokersclient.form.requisites.HistoryForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.repository.query.Param;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public interface HistoryRepository extends JpaRepository<History, Long>,
        QuerydslPredicateExecutor<History>, QuerydslBinderCustomizer<QHistory> {

    @Override
    default void customize(@NotNull QuerydslBindings bindings, @NotNull QHistory root) {
    }


    History findByConversionAndAndConversionType(Conversion conversion, ConversionType conversionType);

    List<History> findByConversion(Conversion conversion);

    default List<History> findAllList(Predicate predicate) {
        List<History> histories = new ArrayList<>();
        for (History item : findAll(predicate)) {
            histories.add(item);
        }
        return histories;
    }

    default List<HistoryForm> findAllFromList(Predicate predicate) {
        List<HistoryForm> histories = new ArrayList<>();
        for (History item : findAll(predicate)) {
            histories.add(new HistoryForm(item));
        }
        return histories;
    }

    @Query("SELECT new kg.addtech.brokersclient.form.BankAccountForm(" +
            " h.currency, " +
            " SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) AS sum, " +
            " SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) + SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS availableSum, " +
            " SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS blockedSum) " +
            " FROM History h " +
            " WHERE h.client.id = :clientId AND (h.type = 'INPUT' OR h.type = 'OUTPUT' OR h.type = 'CONVERSION' OR h.type = 'DISTILLATION_BANK') " +
            " GROUP BY h.currency")
    List<BankAccountForm> getClientBankAccount(@Param("clientId") Long clientId);

    @Query("SELECT new kg.addtech.brokersclient.form.BankAccountForm(" +
            " h.currency, " +
            " SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) AS sum, " +
            " SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) + SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS availableSum, " +
            " SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS blockedSum) " +
            " FROM History h " +
            " WHERE h.client.id = :clientId AND (h.type = 'CRYPTO_INPUT' OR h.type = 'CRYPTO_OUTPUT' OR h.type = 'CRYPTO_CONVERSION' OR h.type = 'DISTILLATION_CRYPTO') " +
            " GROUP BY h.currency")
    List<BankAccountForm> getClientPurseAccount(@Param("clientId") Long clientId);

    @Query("SELECT " +
            "SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) + SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS availableSum " +
            "FROM History h " +
            "WHERE h.client.id = :clientId AND (h.type = 'INPUT' OR h.type = 'OUTPUT' OR h.type = 'CONVERSION' OR h.type = 'DISTILLATION_BANK') " +
            "and h.currency.id = :currencyId")
    BigDecimal getClientBankAvailableSum(@Param("clientId") Long clientId, @Param("currencyId") Long currencyId);


    @Query("SELECT " +
            "SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) + SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS availableSum " + // Removed the comma here
            "FROM History h " +
            "WHERE h.client.id = :clientId AND (h.type = 'CRYPTO_INPUT' OR h.type = 'CRYPTO_OUTPUT' OR h.type = 'CRYPTO_CONVERSION' OR h.type = 'DISTILLATION_CRYPTO') " +
            "and h.currency.id = :currencyId")
    BigDecimal getClientCryptoAvailableSum(@Param("clientId") Long clientId, @Param("currencyId") Long currencyId);

    @Query("SELECT " +
            "SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) + SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS availableSum " + // Removed the comma here
            "FROM History h " +
            "WHERE (h.type = 'CRYPTO_INPUT' OR h.type = 'CRYPTO_OUTPUT' OR h.type = 'CRYPTO_CONVERSION' OR h.type = 'DISTILLATION_CRYPTO') " +
            "and h.currency.id = :currencyId and h.brokerPurseRequisites.id = :requisites")
    BigDecimal getCryptoAvailableSum(@Param("currencyId") Long currencyId, @Param("requisites") Long requisites);

    @Query("SELECT " +
            "SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) + SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS availableSum " +
            "FROM History h " +
            "WHERE h.brokerBankRequisites.id = :requisites AND (h.type = 'INPUT' OR h.type = 'OUTPUT' OR h.type = 'CONVERSION' OR h.type = 'DISTILLATION_BANK') " +
            "and h.currency.id = :currencyId")
    BigDecimal getBankAvailableSum(@Param("currencyId") Long currencyId, @Param("requisites") Long requisites);

    @Query("SELECT new kg.addtech.brokersclient.form.BankAccountForm(" +
            "h.currency, " +
            "SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) AS sum, " +
            "SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) + SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS availableSum, " +
            "SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS blockedSum , " +
            "h.brokerBankRequisites.id) " +
            "FROM History h " +
            "WHERE (h.type = 'INPUT' OR h.type = 'OUTPUT' OR h.type = 'CONVERSION' OR h.type = 'DISTILLATION_BANK')" +
            " AND  h.brokerBankRequisites IN (:requisites) " +
            "GROUP BY h.currency, h.brokerBankRequisites.id")
    List<BankAccountForm> getBrokerBankAccount(@Param("requisites") List<BankRequisites> requisites);


    @Query("SELECT new kg.addtech.brokersclient.form.BankAccountForm(" +
            "h.currency, " +
            "SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) AS sum, " +
            "SUM(CASE WHEN h.status = 'EXECUTED' THEN h.sum ELSE 0 END) + SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS availableSum, " +
            "SUM(CASE WHEN h.status = 'BLOCKED' THEN h.sum ELSE 0 END) AS blockedSum, " +
            "h.brokerPurseRequisites.id) " +
            "FROM History h " +
            "WHERE (h.type = 'CRYPTO_INPUT' OR h.type = 'CRYPTO_OUTPUT' OR h.type = 'CRYPTO_CONVERSION' OR h.type = 'DISTILLATION_CRYPTO')" +
            " AND  h.brokerPurseRequisites IN (:requisites) " +
            "GROUP BY h.currency, h.brokerPurseRequisites.id")
    List<BankAccountForm> getBrokerPurseAccount(@Param("requisites") List<CryptoRequisites> requisites);


    @Query("select\n" +
            "new kg.addtech.brokersclient.form.requisites.DetailsAccountForm(sum(h.sum), h.client)\n" +
            "from History h\n" +
            "WHERE (h.type = 'INPUT' OR h.type = 'OUTPUT' OR h.type = 'CONVERSION' OR h.type = 'DISTILLATION_BANK') and\n" +
            "      h.status = 'EXECUTED'\n" +
            "  and h.currency = :currency\n" +
            "  and h.client.role.code <> 'ROLE_ADMIN'\n" +
            "  and h.brokerBankRequisites = :bankRequisites\n" +
            "group by h.client")
    List<DetailsAccountForm> getBankDetails(@Param("currency") CommonReference currency, @Param("bankRequisites") BankRequisites bankRequisites);

    @Query("select\n" +
            "new kg.addtech.brokersclient.form.requisites.DetailsAccountForm(sum(h.sum), h.client)\n" +
            "from History h\n" +
            "WHERE (h.type = 'CRYPTO_INPUT' OR h.type = 'CRYPTO_OUTPUT' OR h.type = 'CRYPTO_CONVERSION' OR h.type = 'DISTILLATION_CRYPTO') and\n" +
            "      h.status = 'EXECUTED'\n" +
            "  and h.currency = :currency\n" +
            "  and h.client.role.code <> 'ROLE_ADMIN'\n" +
            "  and h.brokerPurseRequisites = :purseRequisites\n" +
            "group by h.client")
    List<DetailsAccountForm> getCryptoDetails(@Param("currency") CommonReference currency, @Param("purseRequisites") CryptoRequisites cryptoRequisites);


    List<History> findByCurrencyIdAndBrokerBankRequisitesIdAndStatusOrderByIdDesc(Long currencyId, Long bankId, HistoryStatus status);

    List<History> findByCurrencyIdAndBrokerPurseRequisitesIdAndStatusOrderByIdDesc(Long currencyId, Long purseRequisitesId, HistoryStatus status);
}
