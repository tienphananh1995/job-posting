package com.example.job_board.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDate;

@Entity
@Table(name = "job_postings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class JobPosting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tiêu đề là bắt buộc")
    @Size(min = 5, message = "Tiêu đề phải có ít nhất 5 ký tự")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Mô tả công việc là bắt buộc")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @NotBlank(message = "Địa điểm làm việc là bắt buộc")
    @Column(nullable = false)
    private String location;

    private String salary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull(message = "Loại công việc là bắt buộc")
    private JobType jobType;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDate postedDate;

    // Many-to-One với Company
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    // Tự động gán ngày tạo
    @PrePersist
    protected void onCreate() {
        this.postedDate = LocalDate.now();
    }
}
