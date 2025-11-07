package com.example.job_board.controller;
import com.example.job_board.entity.Company;
import com.example.job_board.entity.JobPosting;
import com.example.job_board.entity.JobType;
import com.example.job_board.repository.CompanyRepository;
import com.example.job_board.repository.JobPostingRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/job-postings")
@RequiredArgsConstructor
public class JobPostingController {
    private final JobPostingRepository jobPostingRepository;
    private final CompanyRepository companyRepository;

    // === DANH SÁCH TIN TUYỂN DỤNG (phân trang + sắp xếp) ===
    @GetMapping
    public String listJobPostings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "postedDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            Model model) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<JobPosting> jobPage = jobPostingRepository.findAll(pageable);

        model.addAttribute("jobPage", jobPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", jobPage.getTotalPages());
        model.addAttribute("totalItems", jobPage.getTotalElements());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");

        return "jobPosting";
    }

    // === FORM TẠO MỚI ===
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        List<Company> companies = companyRepository.findAll();
        model.addAttribute("jobPosting", new JobPosting());
        model.addAttribute("companies", companies);
        model.addAttribute("jobTypes", JobType.values());
        model.addAttribute("pageTitle", "Đăng tin tuyển dụng mới");
        return "jobPosting-form";
    }

    // === LƯU (TẠO HOẶC SỬA) ===
    @PostMapping("/save")
    public String saveJobPosting(
            @Valid @ModelAttribute("jobPosting") JobPosting jobPosting,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            List<Company> companies = companyRepository.findAll();
            model.addAttribute("companies", companies);
            model.addAttribute("jobTypes", JobType.values());
            model.addAttribute("pageTitle", jobPosting.getId() == null ? "Đăng tin mới" : "Chỉnh sửa tin");
            return "jobPosting-form";
        }

        jobPostingRepository.save(jobPosting);
        redirectAttributes.addFlashAttribute("message",
                jobPosting.getId() == null ? "Đăng tin thành công!" : "Cập nhật tin thành công!");

        return "redirect:/jobPosting";
    }

    // === FORM CHỈNH SỬA ===
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        JobPosting jobPosting = jobPostingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tin tuyển dụng ID: " + id));

        List<Company> companies = companyRepository.findAll();
        model.addAttribute("jobPosting", jobPosting);
        model.addAttribute("companies", companies);
        model.addAttribute("jobTypes", JobType.values());
        model.addAttribute("pageTitle", "Chỉnh sửa tin tuyển dụng (ID: " + id + ")");
        return "jobPosting-form";
    }

    // === XÓA ===
    @GetMapping("/delete/{id}")
    public String deleteJobPosting(@PathVariable Long id, RedirectAttributes ra) {
        if (!jobPostingRepository.existsById(id)) {
            ra.addFlashAttribute("message", "Không tìm thấy tin để xóa!");
        } else {
            jobPostingRepository.deleteById(id);
            ra.addFlashAttribute("message", "Xóa tin tuyển dụng thành công!");
        }
        return "redirect:/jobPosting";
    }

    // === XEM CHI TIẾT ===
    @GetMapping("/{id}")
    public String viewJobPosting(@PathVariable Long id, Model model, RedirectAttributes ra) {
        JobPosting jobPosting = jobPostingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tin ID: " + id));

        model.addAttribute("jobPosting", jobPosting);
        return "jobposting/detail";
    }
}
