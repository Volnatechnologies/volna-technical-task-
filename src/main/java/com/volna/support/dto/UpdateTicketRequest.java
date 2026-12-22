package com.volna.support.dto;

import com.volna.support.entity.Priority;
import jakarta.validation.constraints.*;

public class UpdateTicketRequest {

@NotBlank(message = "Customer name is required")
@Size(max = 100, message = "Customer name cannot exceed 100 characters")
private String customerName;

@NotBlank(message = "Customer email is required")
@Email(message = "Please provide a valid email address")
@Size(max = 254, message = "Email cannot exceed 254 characters")
private String customerEmail;

@NotBlank(message = "Title is required")
@Size(min = 5, max = 120, message = "Title must be between 5 and 120 characters")
private String title;

@NotBlank(message = "Description is required")
@Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
private String description;

@NotNull(message = "Priority is required")
private Priority priority;

public String getCustomerName() {
    return customerName;
}

public void setCustomerName(String customerName) {
    this.customerName = customerName;
}

public String getCustomerEmail() {
    return customerEmail;
}

public void setCustomerEmail(String customerEmail) {
    this.customerEmail = customerEmail;
}

public String getTitle() {
    return title;
}

public void setTitle(String title) {
    this.title = title;
}

public String getDescription() {
    return description;
}

public void setDescription(String description) {
    this.description = description;
}

public Priority getPriority() {
    return priority;
}

public void setPriority(Priority priority) {
    this.priority = priority;
}

}