package com.sig.app.controller;

import java.time.Instant;
import java.util.Set;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sig.app.model.Utilisateur;
import com.sig.app.repository.UtilisateurRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class FrontController {

    private static final String SESSION_USER_KEY = "appUser";
    private static final String SESSION_LOGIN_TIME_KEY = "appUserLoginTime";
    private static final Set<String> ALLOWED_TYPES = Set.of("hotel", "restaurant");

    private final UtilisateurRepository utilisateurRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public FrontController(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping("/")
    public String accueil(HttpSession session, Model model) {
        if (!isAuthenticated(session)) {
            return "redirect:/login";
        }
        model.addAttribute("currentUser", getCurrentUser(session));
        return "accueil";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        if (isAuthenticated(session)) {
            return "redirect:/";
        }
        return "login";
    }

	@GetMapping("/inscription")
	public String inscriptionPage(HttpSession session) {
		if (isAuthenticated(session)) {
			return "redirect:/";
		}
		return "inscription";
	}

    @PostMapping("/login")
	public String login(@RequestParam String username,
			@RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String cleanUsername = username == null ? "" : username.trim();
        String cleanPassword = password == null ? "" : password.trim();
        if (cleanUsername.isEmpty()) {
            redirectAttributes.addFlashAttribute("loginError", "Veuillez saisir un nom d'utilisateur.");
            return "redirect:/login";
        }
        if (cleanPassword.isEmpty()) {
            redirectAttributes.addFlashAttribute("loginError", "Veuillez saisir un mot de passe.");
            return "redirect:/login";
        }

        Utilisateur utilisateur = utilisateurRepository.findByUsername(cleanUsername).orElse(null);
        if (utilisateur == null) {
            redirectAttributes.addFlashAttribute("loginError", "Compte introuvable. Créez d'abord un compte sur la page d'inscription.");
            return "redirect:/login";
        }

		if (!passwordEncoder.matches(cleanPassword, utilisateur.getPasswordHash())) {
			redirectAttributes.addFlashAttribute("loginError", "Mot de passe incorrect.");
			return "redirect:/login";
		}

        session.setAttribute(SESSION_USER_KEY, utilisateur.getUsername());
        session.setAttribute(SESSION_LOGIN_TIME_KEY, Instant.now().toString());
        return "redirect:/";
    }

    @PostMapping("/inscription")
    public String inscription(@RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String cleanUsername = username == null ? "" : username.trim();
        String cleanPassword = password == null ? "" : password.trim();
        if (cleanUsername.isEmpty() || cleanPassword.isEmpty()) {
            redirectAttributes.addFlashAttribute("signupError", "Veuillez remplir le nom d'utilisateur et le mot de passe.");
            return "redirect:/inscription";
        }

        if (utilisateurRepository.findByUsername(cleanUsername).isPresent()) {
            redirectAttributes.addFlashAttribute("signupError", "Ce nom d'utilisateur existe déjà.");
            return "redirect:/inscription";
        }

        Utilisateur nouveau = new Utilisateur();
        nouveau.setUsername(cleanUsername);
        nouveau.setPasswordHash(passwordEncoder.encode(cleanPassword));
        utilisateurRepository.save(nouveau);

        session.setAttribute(SESSION_USER_KEY, cleanUsername);
        session.setAttribute(SESSION_LOGIN_TIME_KEY, Instant.now().toString());
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
    }

    @GetMapping("/recherche")
    public String recherche(@RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Double classement,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!isAuthenticated(session)) {
            return "redirect:/login";
        }

        if (latitude == null || longitude == null) {
            return redirectWithError("Veuillez repérer et valider votre position avant de lancer la recherche.", redirectAttributes);
        }

        if (type == null || classement == null) {
            return redirectWithError("Veuillez choisir un type et un classement valides.", redirectAttributes);
        }

		if (!ALLOWED_TYPES.contains(type)) {
            return redirectWithError("Type d'établissement invalide.", redirectAttributes);
		}

		if (classement < 2 || classement > 5) {
            return redirectWithError("Le classement doit être compris entre 2 et 5.", redirectAttributes);
		}

        model.addAttribute("currentUser", getCurrentUser(session));
        model.addAttribute("userLat", latitude);
        model.addAttribute("userLng", longitude);
        model.addAttribute("searchType", type);
        model.addAttribute("searchNote", classement);
        return "resultats";
    }

    private String redirectWithError(String message, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("searchError", message);
        return "redirect:/";
	}

    private boolean isAuthenticated(HttpSession session) {
        return session != null && session.getAttribute(SESSION_USER_KEY) != null;
    }

    private String getCurrentUser(HttpSession session) {
        Object user = session == null ? null : session.getAttribute(SESSION_USER_KEY);
        return user == null ? null : user.toString();
    }
}
