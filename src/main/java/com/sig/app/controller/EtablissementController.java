package com.sig.app.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.sig.app.model.Etablissement;
import com.sig.app.repository.EtablissementRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/etablissements")
public class EtablissementController {

	private final EtablissementRepository repo;

	public EtablissementController(EtablissementRepository repo) {
		this.repo = repo;
	}

	@GetMapping
	public List<Etablissement> getAll(@RequestParam(required = false) String type,
			@RequestParam(required = false) Double noteMin) {
		if (type != null && noteMin != null)
			return repo.findByTypeAndNoteGreaterThanEqual(type, noteMin);
		if (type != null)
			return repo.findByType(type);
		if (noteMin != null)
			return repo.findByNoteGreaterThanEqual(noteMin);
		return repo.findAll();
	}

	@GetMapping("/{id}")
	public Etablissement getById(@PathVariable @NonNull Long id) {
		return repo.findById(id).orElseThrow();
	}

	@GetMapping("/search")
	public List<Etablissement> search(@RequestParam String q) {
		return repo.searchByNom(q);
	}

	@GetMapping("/top")
	public List<Etablissement> getTop() {
		return repo.findTop20ByOrderByNoteDesc();
	}

	@GetMapping("/proximity")
	public List<Etablissement> getProximity(@RequestParam Double x, @RequestParam Double y,
			@RequestParam(defaultValue = "500") Double radius) {
		return repo.findByProximity(x, y, radius);
	}

	@GetMapping("/proximity/filtered")
	public List<Map<String, Object>> getFilteredProximity(@RequestParam Double x,
			@RequestParam Double y,
			@RequestParam(defaultValue = "500") Double radius,
			@RequestParam String type,
			@RequestParam Double noteMin) {
		List<Etablissement> candidates = repo.findByProximity(x, y, radius);
		List<Map<String, Object>> result = new ArrayList<>();

		for (Etablissement etab : candidates) {
			if (etab.getType() == null || etab.getNote() == null) {
				continue;
			}
			if (!type.equals(etab.getType()) || etab.getNote() < noteMin) {
				continue;
			}

			double distanceMetres = haversineMeters(y, x, etab.getY(), etab.getX());
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("id", etab.getId());
			row.put("nom", etab.getNom());
			row.put("type", etab.getType());
			row.put("note", etab.getNote());
			row.put("x", etab.getX());
			row.put("y", etab.getY());
			row.put("distance", Math.round(distanceMetres));
			result.add(row);
		}

		result.sort((a, b) -> Long.compare(((Number) a.get("distance")).longValue(), ((Number) b.get("distance")).longValue()));
		return result;
	}

	@GetMapping("/by-fokontany/{fokontanyId}")
	public List<Etablissement> getByFokontany(@PathVariable Long fokontanyId,
			@RequestParam(required = false) String type) {
		if (type != null)
			return repo.findByFokontanyIdAndType(fokontanyId, type);
		return repo.findByFokontanyId(fokontanyId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Etablissement create(@Valid @RequestBody @NonNull Etablissement e) {
		return repo.save(e);
	}

	@PutMapping("/{id}")
	public Etablissement update(@PathVariable @NonNull Long id, @Valid @RequestBody @NonNull Etablissement updated) {
		var existing = repo.findById(id).orElseThrow();
		existing.setNom(updated.getNom());
		existing.setType(updated.getType());
		existing.setNote(updated.getNote());
		existing.setX(updated.getX());
		existing.setY(updated.getY());
		return repo.save(existing);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable @NonNull Long id) {
		repo.deleteById(id);
	}

	private double haversineMeters(Double lat1, Double lon1, Double lat2, Double lon2) {
		double earthRadius = 6371000.0;
		double dLat = Math.toRadians(lat2 - lat1);
		double dLon = Math.toRadians(lon2 - lon1);
		double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
				+ Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
				* Math.sin(dLon / 2) * Math.sin(dLon / 2);
		double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
		return earthRadius * c;
	}
}
