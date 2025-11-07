package com.example.job_board.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.validator.constraints.URL;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên công ty là bắt buộc")
    @Size(max = 100, message = "Tên công ty không được vượt quá 100 ký tự")
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Địa chỉ là bắt buộc")
    @Column(nullable = false)
    private String address;

    @URL(message = "Website phải là URL hợp lệ")
    private String website;

    @NotBlank(message = "Email là bắt buộc")
    @Email(message = "Email phải hợp lệ")
    @Column(nullable = false, unique = true)
    private String email;

    // One-to-Many với JobPosting
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JobPosting> jobPostings = new ArrayList<>();
}
