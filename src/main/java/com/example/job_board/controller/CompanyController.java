package com.example.job_board.controller;

import com.example.job_board.entity.Company;
import com.example.job_board.repository.CompanyRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/companies")
@RequiredArgsConstructor

public class CompanyController {
    private final CompanyRepository companyRepository;

    // === DANH SÁCH + PHÂN TRANG ===
    @GetMapping
    public String listCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Company> companyPage = companyRepository.findAll(pageable);

        model.addAttribute("companyPage", companyPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", companyPage.getTotalPages());
        model.addAttribute("totalItems", companyPage.getTotalElements());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");

        return "company";
    }

    // === FORM TẠO MỚI ===
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("company", new Company());
        model.addAttribute("active", "company");
        model.addAttribute("content", "company-form :: content"); // ← Quan trọng
        return "dashboard"; // ← Phải là dashboard
    }

    // === LƯU (TẠO HOẶC SỬA) ===
    @PostMapping("/save")
    public String saveCompany(
            @Valid @ModelAttribute("company") Company company,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("pageTitle", company.getId() == null ? "Tạo công ty mới" : "Chỉnh sửa công ty");
            return "company-form";
        }

        companyRepository.save(company);
        redirectAttributes.addFlashAttribute("message",
                company.getId() == null ? "Tạo công ty thành công!" : "Cập nhật thành công!");

        return "redirect:/company";
    }

    // === FORM CHỈNH SỬA ===
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy công ty ID: " + id));

        model.addAttribute("company", company);
        model.addAttribute("pageTitle", "Chỉnh sửa công ty (ID: " + id + ")");
        return "company-form";
    }

    // === XÓA ===
    @GetMapping("/delete/{id}")
    public String deleteCompany(@PathVariable Long id, RedirectAttributes ra) {
        if (!companyRepository.existsById(id)) {
            ra.addFlashAttribute("message", "Không tìm thấy công ty để xóa!");
        } else {
            companyRepository.deleteById(id);
            ra.addFlashAttribute("message", "Xóa công ty thành công!");
        }
        return "redirect:/company";
    }

    // === XEM CHI TIẾT ===
    @GetMapping("/{id}")
    public String viewCompany(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy công ty ID: " + id));

        model.addAttribute("company", company);
        return "company/detail";
    }
}
