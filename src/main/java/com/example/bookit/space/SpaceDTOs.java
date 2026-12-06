package com.example.bookit.space;

import jakarta.validation.constraints.*;

public final class SpaceDTOs {
    private SpaceDTOs(){}

    public record SpaceRequest(@NotBlank @Size(max=120) String name,
                              @NotNull SpaceType type,
                              @PositiveOrZero @Max(1000) int capacity,
                              @Size(max=120) String location,
                               @Size(max=1200) String description){}

    public record SpaceResponse(Long id,String name, SpaceType type, int capacity, String location, String description){
        public static SpaceResponse from(Space space){
            return new SpaceResponse(space.getId(),space.getName(),space.getType(),space.getCapacity(),space.getLocation(),space.getDescription());
        }
    }
}
