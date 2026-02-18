package org.example.rocketfrontendthymeleaf.controllers;

import jakarta.servlet.http.HttpSession;
import org.example.rocketfrontendthymeleaf.dto.CreateCompany;
import org.example.rocketfrontendthymeleaf.dto.CreateJob;
import org.example.rocketfrontendthymeleaf.dto.Job;
import org.example.rocketfrontendthymeleaf.dto.Token;
import org.example.rocketfrontendthymeleaf.services.company.CompanyService;
import org.example.rocketfrontendthymeleaf.services.company.CreateCompanyService;
import org.example.rocketfrontendthymeleaf.services.company.CreateJobService;
import org.example.rocketfrontendthymeleaf.services.company.ListAllJobsService;
import org.example.rocketfrontendthymeleaf.utils.FormatErrorMessages;
import org.example.rocketfrontendthymeleaf.utils.GetToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/company")
public class CompanyController {

    @Autowired
    private CreateCompanyService createCompanyService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private CreateJobService createJobService;

    @Autowired
    private ListAllJobsService listAllJobsService;

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("company", new CreateCompany());
        return "company/create";
    }

    @PostMapping("/create")
    public String save(Model model, CreateCompany createCompany) {

        try {
            this.createCompanyService.execute(createCompany);
            model.addAttribute("company", new CreateCompany());

        } catch (HttpClientErrorException e) {
            model.addAttribute("error_message", FormatErrorMessages.formatErrorMessage(e.getResponseBodyAsString()));
            model.addAttribute("company", createCompany);
        }

        return "redirect:/company/login";
    }

    @GetMapping("/login")
    public String login() { return "company/login"; }

    @PostMapping("/signIn")
    public String signIn(RedirectAttributes redirectAttributes, HttpSession session, String userName, String password) {

        try {
            Token token = this.companyService.execute(userName, password);

            List<SimpleGrantedAuthority> grants = token.getRoles().stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase())).toList();

            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(null, null, grants);

            auth.setDetails(token.getAccess_token());

            SecurityContextHolder.getContext().setAuthentication(auth);
            SecurityContext securityContext = SecurityContextHolder.getContext();
            session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);
            session.setAttribute("token", token);

            return "redirect:/company/jobs";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error_message", "Incorrect User and/or Password");
            return "redirect:/company/login";
        }

    }

    @GetMapping("/jobs")
    @PreAuthorize("hasRole('COMPANY')")
    public String jobs(Model model){

        model.addAttribute("jobs", new CreateJob());

        return "company/jobs";
    }

    @PostMapping("/jobs")
    @PreAuthorize("hasRole('COMPANY')")
    public String createJob(CreateJob createJob) {

        String result = this.createJobService.execute(createJob, GetToken.getToken());

        System.out.println(result);

        return "redirect:/company/list";
    }

    @GetMapping("/jobs/list")
    @PreAuthorize("hasRole('COMPANY')")
    public String list(Model model){

        List<Job> result = this.listAllJobsService.execute(GetToken.getToken());

        model.addAttribute("jobs", result);

        return "company/list";
    }

    @GetMapping("/jobs/logout")
    public String logout(HttpSession session){

        SecurityContextHolder.getContext().setAuthentication(null);
        SecurityContext securityContext = SecurityContextHolder.getContext();
        session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);
        session.setAttribute("token", null);

        return "redirect:/company/login";
    }
}
