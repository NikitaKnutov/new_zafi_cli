package kg.addtech.brokersclient.form.requisites;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;
import java.util.Set;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BankRequisitesForm {


    //    Расчетный счет
    @NotNull
    @Size(max = 255)
    String currentAccount;

    //    Валюта
    @NotNull
    Set<CommonReference> currency;

    //    БИК
    @NotNull
    Long biq;
    //    Наименование банка
    @NotEmpty
    String bankName;

    //    Код SWIFT
    @NotEmpty
    String swiftCode;
    //    Адрес банка
    @NotEmpty
    String country;

    @NotEmpty
    String city;

    @NotEmpty
    String street;

    String postCode;

    @NotEmpty
    String building;

    @NotEmpty
    String office;

    //    Статус активности
    @NotNull
    Boolean status;

    //    Комментарий
    String comment;

    public BankRequisitesForm(BankRequisites entity) {
        if (Objects.nonNull(entity)) {
            this.currentAccount = entity.getCurrentAccount();
            this.currency = entity.getCurrency();
            this.biq = entity.getBiq();
            this.bankName = entity.getBankName();
            this.swiftCode = entity.getSwiftCode();
            this.country = entity.getCountry();
            this.city = entity.getCity();
            this.street = entity.getStreet();
            this.postCode = entity.getPostCode();
            this.building = entity.getBuilding();
            this.office = entity.getOffice();
            this.status = entity.getStatus();
            this.comment = entity.getComment();
        }
    }
}
