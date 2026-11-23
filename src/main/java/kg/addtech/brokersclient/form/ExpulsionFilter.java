package kg.addtech.brokersclient.form;

import kg.addtech.brokersclient.entity.Employee;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExpulsionFilter {


    @DateTimeFormat(pattern = "dd.MM.yyyy")
    LocalDate dateFrom;

    @DateTimeFormat(pattern = "dd.MM.yyyy")
    LocalDate dateTo;

    Employee employee;


}
