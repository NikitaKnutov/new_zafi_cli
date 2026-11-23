package kg.addtech.brokersclient.component;

public interface Selectable {
    String getSelectorId();

    String getSelectorTitle();

    default String getClassName() {
        return "";
    }
}
