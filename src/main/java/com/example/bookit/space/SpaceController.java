package com.example.bookit.space;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.bookit.common.ConflictException;
import com.example.bookit.space.SpaceDTOs.SpaceRequest;
import com.example.bookit.space.SpaceDTOs.SpaceResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/spaces")
public class SpaceController {
    private final SpaceService spaceService;

    public SpaceController(SpaceService spaceService) {
        this. spaceService = spaceService;
    }
    @GetMapping
    public List<SpaceResponse> search(@RequestParam(required = false) SpaceType type, @RequestParam(required = false) Integer minCapacity){
        return spaceService.search(type,minCapacity);
    }
    @GetMapping("/{id}")
    public SpaceResponse get(@PathVariable Long id){
        return spaceService.get(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('Admin')")
    public SpaceResponse create(@Valid @RequestBody SpaceRequest request) throws ConflictException{
        return spaceService.create(request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        spaceService.deactivate(id);
    }
}
