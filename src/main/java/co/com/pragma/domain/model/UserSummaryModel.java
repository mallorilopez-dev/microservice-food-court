package co.com.pragma.domain.model;

public class UserSummaryModel {

    private Long id;
    private String phone;
    private String role;
    private Long restaurantId;
    private String email;

    public UserSummaryModel() {
    }

    public UserSummaryModel(Long id, String phoneNumber, String role, Long restaurantId, String email) {
        this.id = id;
        this.phone = phoneNumber;
        this.role = role;
        this.restaurantId = restaurantId;
        this.email = email;
    }

    public Long getId() {return id;}

    public void setId(Long id) {this.id = id;}

    public String getPhone() {return phone;}

    public void setPhone(String phone) {this.phone = phone;}

    public String getRole() {return role;}

    public void setRole(String role) {this.role = role;}

    public Long getRestaurantId() {return restaurantId;}

    public void setRestaurantId(Long restaurantId) {this.restaurantId = restaurantId;}

    public String getEmail() {return email;}

    public void setEmail(String email) {this.email = email;}
}
