package com.example.demo.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

@Entity
@Table(name = "addresses")
@Getter
@Setter
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Street address is required")
    @Length(min = 1, max = 200, message = "Street address must be between 1 and 200 characters")
    @Pattern(regexp = "^[a-zA-Z0-9\\s\\-.,#/]{1,200}$", message = "Street address contains invalid characters")
    @Column(nullable = false, length = 200)
    private String street;

    @NotBlank(message = "City is required")
    @Length(min = 1, max = 100, message = "City must be between 1 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s\\-']{1,100}$", message = "City can only contain letters, spaces, hyphens, and apostrophes")
    @Column(nullable = false, length = 100)
    private String city;

    @NotBlank(message = "State is required")
    @Pattern(regexp = "^[A-Z]{2}$", message = "State must be a 2-letter code (e.g., NY, CA)")
    @Column(nullable = false, length = 2)
    private String state;

    @NotBlank(message = "ZIP code is required")
    @Pattern(regexp = "^[0-9]{5}(-[0-9]{4})?$", message = "ZIP code must be in format 12345 or 12345-6789")
    @Column(nullable = false, length = 10)
    private String zip;
}
