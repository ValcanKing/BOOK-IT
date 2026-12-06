package com.example.bookit.space;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bookit.common.ConflictException;
import com.example.bookit.common.NotFoundException;
import com.example.bookit.space.SpaceDTOs.SpaceRequest;
import com.example.bookit.space.SpaceDTOs.SpaceResponse;

@Service
public class SpaceService {
    private final SpaceRepository spaces;

    public SpaceService(SpaceRepository spaceRepository) {
        spaces = spaceRepository;
    }
    @Transactional(readOnly = true)
    public List<SpaceResponse> search(SpaceType type, Integer minCapacity){
        int min = minCapacity == null ? 1 : minCapacity;
        List<Space> found = (type == null)
            ? spaces.findByActiveTrueAndCapacityGreaterThanEqualOrderByNameAsc(min)
            : spaces.findByActiveTrueAndTypeAndCapacityGreaterThanEqualOrderByNameAsc(type, min);
        return found.stream().map(SpaceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public SpaceResponse create(SpaceRequest request) throws ConflictException {
        if(spaces.existsByNameIgnoreCase(request.name().trim())) {
            throw new ConflictException("A space named " + request.name() + " already exists");
        }
        Space space = spaces.save(new Space(request.name(), request.type(), request.capacity(), request.location(), request.description()));
        return SpaceResponse.from(space);
    }
    @Transactional
    public SpaceResponse update(Long id, SpaceRequest request) {
        Space space = getActiveSpace(id);
        space.update(request.name().trim(), request.type(), request.capacity(), request.location(), request.description());
        return SpaceResponse.from(space);
    }
    @Transactional(readOnly = true)
    public Space getActiveSpace(Long id) {
        return spaces.findById(id).filter(Space :: isActive).orElseThrow(() -> new NotFoundException("Space " + id + " not found"));
    }

    @Transactional
    public void deactivate(Long id) {
        getActiveSpace(id).deactivate();
    }
    @Transactional(readOnly = true)
    public SpaceResponse get(Long id) {
        return SpaceResponse.from(getActiveSpace(id));
    }
}
