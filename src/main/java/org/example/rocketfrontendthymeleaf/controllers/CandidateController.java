package org.example.rocketfrontendthymeleaf.controllers;

import jakarta.servlet.http.HttpSession;
import org.example.rocketfrontendthymeleaf.dto.CreateCandidate;
import org.example.rocketfrontendthymeleaf.dto.Token;
import org.example.rocketfrontendthymeleaf.dto.UserProfile;
import org.example.rocketfrontendthymeleaf.services.candidate.*;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/candidate")
public class CandidateController {

    @Autowired
    private CandidateService candidateService;

    @Autowired
    private ProfileCandidateService profileCandidateService;

    @Autowired
    private FindJobService findJobService;

    @Autowired
    private ApplyToJobService applyToJobService;

    @Autowired
    private CreateCandidateService createCandidateService;

    @GetMapping("/login")
    public String login() {
        return "candidate/login";
    }

    @PostMapping("/signIn")
    public String signIn(RedirectAttributes redirectAttributes, HttpSession session, String userName, String password) {

        try {
            Token token = this.candidateService.execute(userName, password);

            System.out.println(token);

            List<SimpleGrantedAuthority> grants = token.getRoles().stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase())).toList();

            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(null, null, grants);
            auth.setDetails(token.getAccess_token());

            SecurityContextHolder.getContext().setAuthentication(auth);
            SecurityContext securityContext = SecurityContextHolder.getContext();
            session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);
            session.setAttribute("token", token);

            return "redirect:/candidate/profile";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error_message", "Incorrect User and/or Password");
            return "redirect:/candidate/login";
        }

    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String profile(Model model) {


        try {
            UserProfile result = this.profileCandidateService.execute(GetToken.getToken());

            model.addAttribute("user", result);

            return "candidate/profile";
        } catch (HttpClientErrorException e) {
            return "redirect:/candidate/login";
        }
    }

    @GetMapping("/jobs")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String jobs(String filter, Model model) {
        System.out.println(filter);

        try {
            if (filter != null) {
                var result = this.findJobService.execute(GetToken.getToken(), filter);

                model.addAttribute("jobs", result);
            }

        } catch (HttpClientErrorException e) {
            return "redirect:/candidate/login";
        }
        return "candidate/jobs";
    }

    @PostMapping("/jobs/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String applyToJob(@RequestParam("jobId") UUID jobId) {

        this.applyToJobService.execute(GetToken.getToken(), jobId);

        return "redirect:/candidate/jobs";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("candidate", new CreateCandidate());
        return "candidate/create";
    }

    @PostMapping("/create")
    public String save(CreateCandidate candidate, Model model) {
        try {
            this.createCandidateService.execute(candidate);

        } catch (HttpClientErrorException e) {
            model.addAttribute("error_message", FormatErrorMessages.formatErrorMessage(e.getResponseBodyAsString()));
        }

        model.addAttribute("candidate", candidate);
        return "candidate/create";
    }
}
