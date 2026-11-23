package kg.addtech.brokersclient.resource;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErppSuspectResource {

    private String inn;

    private String surname;

    private String name;

    private String patronymic;

    private String dateOfBirth;

    private Long organId;

    private String organTitle;

}
