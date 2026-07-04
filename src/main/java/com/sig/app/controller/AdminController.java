package com.sig.app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {

	@GetMapping("/admin")
	public String dashboard(HttpSession session, Model model) {
		if (!isAdmin(session)) {
			return "redirect:/";
		}
		model.addAttribute("currentUser", session.getAttribute("appUser"));
		model.addAttribute("isAdmin", isAdmin(session));
		return "redirect:/admin/statistiques";
	}

	@GetMapping("/admin/statistiques")
	public String statistiques(HttpSession session, Model model) {
		if (!isAdmin(session)) {
			return "redirect:/";
		}
		model.addAttribute("currentUser", session.getAttribute("appUser"));
		model.addAttribute("isAdmin", isAdmin(session));
		return "admin/statistiques";
	}

	@GetMapping("/admin/gestion")
	public String gestion(HttpSession session, Model model) {
		if (!isAdmin(session)) {
			return "redirect:/";
		}
		model.addAttribute("currentUser", session.getAttribute("appUser"));
		model.addAttribute("isAdmin", true);
		return "admin/gestion";
	}

	private boolean isAdmin(HttpSession session) {
		Object user = session == null ? null : session.getAttribute("appUser");
		return user != null && "admin".equalsIgnoreCase(user.toString());
	}
}