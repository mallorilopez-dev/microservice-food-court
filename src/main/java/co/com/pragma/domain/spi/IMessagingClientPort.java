package co.com.pragma.domain.spi;

public interface IMessagingClientPort {
    void sendSms(String phoneNumber, String message);
}
