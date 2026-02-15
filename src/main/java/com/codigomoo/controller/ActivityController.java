package com.codigomoo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codigomoo.dto.ActivityCreateRequest;
import com.codigomoo.dto.ActivityResponse;
import com.codigomoo.dto.ActivityUpdateRequest;
import com.codigomoo.model.Activity;
import com.codigomoo.service.ActivityService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ActivityController {
	
	 private final ActivityService service;

	  public ActivityController(ActivityService service) {
	    this.service = service;
	  }

	  @PostMapping("/activities")
	  public ActivityResponse create(@Valid @RequestBody ActivityCreateRequest req) {
	    Activity a = service.create(req);
	    return ActivityResponse.from(a);
	  }

	  @GetMapping("/months/{year}/{month}/activities")
	  public List<ActivityResponse> list(@PathVariable Integer year, @PathVariable Integer month) {
	    return service.listByMonth(year, month).stream().map(ActivityResponse::from).toList();
	  }

	  @PutMapping("/activities/{id}")
	  public ActivityResponse update(@PathVariable Long id, @Valid @RequestBody ActivityUpdateRequest req) {
	    Activity a = service.update(id, req);
	    return ActivityResponse.from(a);
	  }

	  @DeleteMapping("/activities/{id}")
	  public void delete(@PathVariable Long id) {
	    service.delete(id);
	  }
}
