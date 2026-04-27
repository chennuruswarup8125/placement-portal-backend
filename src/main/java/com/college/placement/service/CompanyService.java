package com.college.placement.service;

import com.college.placement.dto.CompanyRequest;
import com.college.placement.dto.CompanyResponse;
import com.college.placement.entity.Company;
import com.college.placement.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyResponse createCompany(CompanyRequest request) {
        if (companyRepository.findByName(request.getName()).isPresent()) {
            throw new IllegalArgumentException("Company with this name already exists");
        }
        Company company = new Company();
        company.setName(request.getName());
        company.setLocation(request.getLocation());
        company.setDescription(request.getDescription());
        return mapToResponse(companyRepository.save(company));
    }

    public List<CompanyResponse> getAllCompanies() {
        return companyRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public CompanyResponse updateCompany(Long id, CompanyRequest request) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        company.setName(request.getName());
        company.setLocation(request.getLocation());
        company.setDescription(request.getDescription());
        return mapToResponse(companyRepository.save(company));
    }

    public void deleteCompany(Long id) {
        try {
            companyRepository.deleteById(id);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Cannot delete company because it has active job postings. Please delete the jobs first.");
        }
    }

    private CompanyResponse mapToResponse(Company company) {
        return new CompanyResponse(
                company.getCompanyId(),
                company.getName(),
                company.getLocation(),
                company.getDescription()
        );
    }
}
