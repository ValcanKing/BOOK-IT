package com.example.bookit.space;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.example.bookit.space.SpaceDTOs.SpaceResponse;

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
}
